package com.clinic.triage.service;

import com.clinic.triage.config.LangChainConfig;
import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.entity.ChatSession;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ChatSessionService {

    private static final Logger log = LoggerFactory.getLogger(ChatSessionService.class);

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final LangChainConfig langChainConfig;

    private static final String WELCOME_MESSAGE =
            "Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. " +
            "I'm here to gather information about your symptoms today so our nursing staff is well prepared for your visit.\n\n" +
            "Please note: I am an automated intake assistant, not a physician. I do not provide medical diagnoses or prescriptions. " +
            "If you are experiencing a life-threatening emergency, please call 911 or visit the nearest emergency room immediately.\n\n" +
            "How can we help you today? Please feel free to describe your symptoms naturally.";

    public ChatSessionService(ChatSessionRepository sessionRepository,
                              ChatMessageRepository messageRepository,
                              LangChainConfig langChainConfig) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.langChainConfig = langChainConfig;
    }

    /**
     * Initializes a fresh triage chat session with unique session UUID,
     * clean isolated ChatMemory, and a structured medical welcome message.
     */
    @Transactional
    public ChatSession startNewSession(String patientName, Integer age, String gender) {
        String sessionUuid = generateSessionUuid();

        ChatSession session = new ChatSession();
        session.setSessionUuid(sessionUuid);
        session.setPatientName(patientName != null && !patientName.trim().isEmpty() ? patientName.trim() : "Anonymous Patient");
        session.setPatientAge(age);
        session.setPatientGender(gender);
        session.setQuestionCount(0);
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setTriagePriority(TriagePriority.STANDARD);
        session.setEmergencyFlag(false);

        ChatSession savedSession = sessionRepository.save(session);

        // Store Welcome message
        ChatMessage welcomeMsg = new ChatMessage(SenderType.AI, WELCOME_MESSAGE);
        welcomeMsg.setQuestion(false);
        welcomeMsg.setQuestionNumber(0);
        welcomeMsg.setSession(savedSession);
        messageRepository.save(welcomeMsg);

        savedSession.addMessage(welcomeMsg);

        // Initialize session's isolated ChatMemory
        langChainConfig.clearMemory(sessionUuid);
        ChatMemory memory = langChainConfig.getOrCreateMemory(sessionUuid);
        memory.add(AiMessage.from(WELCOME_MESSAGE));

        log.info("[SessionService] Started new triage session: {} for patient: {}",
                sessionUuid, savedSession.getPatientName());

        return savedSession;
    }

    @Transactional(readOnly = true)
    public ChatSession getSessionByUuid(String sessionUuid) {
        return sessionRepository.findBySessionUuid(sessionUuid)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with ID: " + sessionUuid));
    }

    private String generateSessionUuid() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "SES-" + datePart + "-" + randomPart;
    }
}
