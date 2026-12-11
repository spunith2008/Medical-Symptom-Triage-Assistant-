package com.clinic.triage.service;

import com.clinic.triage.config.LangChainConfig;
import com.clinic.triage.model.dto.ChatRequest;
import com.clinic.triage.model.dto.ChatResponse;
import com.clinic.triage.model.dto.SummaryResponse;
import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.SenderType;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;
import com.clinic.triage.repository.ChatMessageRepository;
import com.clinic.triage.repository.ChatSessionRepository;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.memory.ChatMemory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates patient message processing, ChatMemory retention,
 * deterministic safety guardrails, 3-question limit enforcement,
 * and automated summary generation.
 */
@Service
public class TriageChatService {

    private static final Logger log = LoggerFactory.getLogger(TriageChatService.class);
    private static final int MAX_FOLLOW_UP_QUESTIONS = 3;

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final ChatSessionService sessionService;
    private final LangChainTriageService langChainTriageService;
    private final SymptomSummaryService summaryService;
    private final MedicalSafetyGuardrail safetyGuardrail;
    private final LangChainConfig langChainConfig;

    public TriageChatService(ChatSessionRepository sessionRepository,
                             ChatMessageRepository messageRepository,
                             ChatSessionService sessionService,
                             LangChainTriageService langChainTriageService,
                             SymptomSummaryService summaryService,
                             MedicalSafetyGuardrail safetyGuardrail,
                             LangChainConfig langChainConfig) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.sessionService = sessionService;
        this.langChainTriageService = langChainTriageService;
        this.summaryService = summaryService;
        this.safetyGuardrail = safetyGuardrail;
        this.langChainConfig = langChainConfig;
    }

    /**
     * Handles patient message intake turn-by-turn with ChatMemory and safety checks.
     */
    @Transactional
    public ChatResponse processPatientMessage(ChatRequest request) {
        String rawUuid = request.getSessionUuid();
        ChatSession session;

        // Auto-create session if not provided
        if (rawUuid == null || rawUuid.trim().isEmpty()) {
            session = sessionService.startNewSession(request.getPatientName(), request.getPatientAge(), request.getPatientGender());
        } else {
            final String lookupId = rawUuid.trim();
            session = sessionRepository.findBySessionUuid(lookupId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid session ID: " + lookupId));
        }

        String sessionUuid = session.getSessionUuid();

        // Update patient info if provided in request
        if (request.getPatientName() != null && !request.getPatientName().trim().isEmpty()) {
            session.setPatientName(request.getPatientName().trim());
        }
        if (request.getPatientAge() != null) {
            session.setPatientAge(request.getPatientAge());
        }
        if (request.getPatientGender() != null) {
            session.setPatientGender(request.getPatientGender());
        }

        String userText = request.getMessage().trim();

        // 1. If session was already marked emergency, reiterate emergency instruction
        if (session.isEmergencyFlag()) {
            ChatResponse response = new ChatResponse();
            response.setSessionUuid(sessionUuid);
            response.setAiMessage("CRITICAL NOTICE: Due to previous emergency warning signs, intake is suspended. Please contact emergency services (911) or proceed to the nearest emergency department without delay.");
            response.setEmergencyDetected(true);
            response.setIntakeCompleted(true);
            response.setQuestionCount(session.getQuestionCount());
            return response;
        }

        // 2. Perform Medical Safety Guardrail check on patient input
        MedicalSafetyGuardrail.SafetyResult safetyResult = safetyGuardrail.evaluateInput(userText);
        if (safetyResult.isEmergency()) {
            log.warn("[SAFETY GUARDRAIL TRIGGERED] Emergency detected in session {}: {}",
                    sessionUuid, safetyResult.getTriggerReason());

            // Save patient message
            ChatMessage patientMsg = new ChatMessage(SenderType.PATIENT, userText);
            patientMsg.setSession(session);
            messageRepository.save(patientMsg);
            session.addMessage(patientMsg);

            // Flag session as EMERGENCY
            session.setEmergencyFlag(true);
            session.setStatus(SessionStatus.EMERGENCY_TRIGGERED);
            session.setTriagePriority(TriagePriority.EMERGENCY);

            // Create Emergency AI response
            String emergencyResponseText = safetyResult.getEmergencyGuidance() +
                    "\n\n*Automated intake has been stopped immediately to prevent any delay in emergency care.*";

            ChatMessage aiMsg = new ChatMessage(SenderType.AI, emergencyResponseText);
            aiMsg.setQuestion(false);
            aiMsg.setSession(session);
            messageRepository.save(aiMsg);
            session.addMessage(aiMsg);

            // Sync with ChatMemory
            ChatMemory memory = langChainConfig.getOrCreateMemory(sessionUuid);
            memory.add(AiMessage.from(emergencyResponseText));

            // Generate emergency summary for nurse dashboard
            SymptomSummary summary = summaryService.generateAndSaveSummary(session);
            sessionRepository.save(session);

            ChatResponse response = new ChatResponse();
            response.setSessionUuid(sessionUuid);
            response.setAiMessage(emergencyResponseText);
            response.setEmergencyDetected(true);
            response.setEmergencyNotice(safetyResult.getTriggerReason());
            response.setIntakeCompleted(true);
            response.setQuestionCount(session.getQuestionCount());
            response.setSummary(SummaryResponse.fromEntity(summary));
            return response;
        }

        // 3. Save Patient message to MySQL database
        ChatMessage patientMsg = new ChatMessage(SenderType.PATIENT, userText);
        patientMsg.setSession(session);
        messageRepository.save(patientMsg);
        session.addMessage(patientMsg);

        // 4. Enforce question count limit (Maximum 3 follow-up questions)
        int currentCount = session.getQuestionCount();

        if (currentCount >= MAX_FOLLOW_UP_QUESTIONS || session.getStatus() == SessionStatus.QUESTIONS_COMPLETE) {
            // All 3 clarifying questions have already been answered
            session.setStatus(SessionStatus.QUESTIONS_COMPLETE);
            sessionRepository.save(session);

            SymptomSummary summary = summaryService.generateAndSaveSummary(session);

            String finalMessage = "Thank you for the additional information. Your pre-visit symptom information has been fully recorded and forwarded to our nursing team. Please take a seat in the waiting area, and a nurse will call you shortly.";

            ChatMessage aiMsg = new ChatMessage(SenderType.AI, finalMessage);
            aiMsg.setQuestion(false);
            aiMsg.setSession(session);
            messageRepository.save(aiMsg);
            session.addMessage(aiMsg);

            ChatResponse response = new ChatResponse();
            response.setSessionUuid(sessionUuid);
            response.setAiMessage(finalMessage);
            response.setQuestionCount(MAX_FOLLOW_UP_QUESTIONS);
            response.setMaxQuestions(MAX_FOLLOW_UP_QUESTIONS);
            response.setIntakeCompleted(true);
            response.setSummary(SummaryResponse.fromEntity(summary));
            return response;
        }

        // Increment question counter
        int nextQuestionNum = currentCount + 1;
        session.setQuestionCount(nextQuestionNum);

        // Generate clarifying question via LangChain4j ChatMemory
        String aiReply = langChainTriageService.generateClarifyingQuestion(sessionUuid, userText, nextQuestionNum);

        boolean isFinalQuestion = (nextQuestionNum >= MAX_FOLLOW_UP_QUESTIONS);
        if (isFinalQuestion) {
            session.setStatus(SessionStatus.QUESTIONS_COMPLETE);
            aiReply += "\n\n*(Note: This completes our pre-visit intake questions. We are now generating your structured summary for the clinic nurse.)*";
        }

        // Save AI message to database
        ChatMessage aiMsg = new ChatMessage(SenderType.AI, aiReply, true, nextQuestionNum);
        aiMsg.setSession(session);
        messageRepository.save(aiMsg);
        session.addMessage(aiMsg);

        sessionRepository.save(session);

        ChatResponse response = new ChatResponse();
        response.setSessionUuid(sessionUuid);
        response.setAiMessage(aiReply);
        response.setQuestionCount(nextQuestionNum);
        response.setMaxQuestions(MAX_FOLLOW_UP_QUESTIONS);
        response.setQuestion(true);
        response.setIntakeCompleted(isFinalQuestion);

        if (isFinalQuestion) {
            SymptomSummary summary = summaryService.generateAndSaveSummary(session);
            response.setSummary(SummaryResponse.fromEntity(summary));
        }

        return response;
    }

    /**
     * Allows a patient to manually conclude intake before 3 questions if they feel
     * they have provided sufficient information.
     */
    @Transactional
    public ChatResponse completeIntakeEarly(String sessionUuid) {
        ChatSession session = sessionRepository.findBySessionUuid(sessionUuid)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionUuid));

        session.setStatus(SessionStatus.QUESTIONS_COMPLETE);
        sessionRepository.save(session);

        SymptomSummary summary = summaryService.generateAndSaveSummary(session);

        String conclusion = "Thank you! We have concluded your symptom intake early as requested. Your structured summary is now ready for the clinic nurse.";
        ChatMessage aiMsg = new ChatMessage(SenderType.AI, conclusion);
        aiMsg.setQuestion(false);
        aiMsg.setSession(session);
        messageRepository.save(aiMsg);
        session.addMessage(aiMsg);

        ChatResponse response = new ChatResponse();
        response.setSessionUuid(sessionUuid);
        response.setAiMessage(conclusion);
        response.setQuestionCount(session.getQuestionCount());
        response.setIntakeCompleted(true);
        response.setSummary(SummaryResponse.fromEntity(summary));
        return response;
    }
}
