package com.clinic.triage.service;

import com.clinic.triage.model.dto.ReviewStatusUpdateRequest;
import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;
import com.clinic.triage.repository.ChatMessageRepository;
import com.clinic.triage.repository.ChatSessionRepository;
import com.clinic.triage.repository.SymptomSummaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SymptomSummaryService {

    private static final Logger log = LoggerFactory.getLogger(SymptomSummaryService.class);

    private final SymptomSummaryRepository summaryRepository;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final LangChainTriageService langChainTriageService;

    public SymptomSummaryService(SymptomSummaryRepository summaryRepository,
                                 ChatSessionRepository sessionRepository,
                                 ChatMessageRepository messageRepository,
                                 LangChainTriageService langChainTriageService) {
        this.summaryRepository = summaryRepository;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.langChainTriageService = langChainTriageService;
    }

    /**
     * Generates and persists the structured clinical summary for a session.
     */
    @Transactional
    public SymptomSummary generateAndSaveSummary(ChatSession session) {
        Optional<SymptomSummary> existing = summaryRepository.findBySessionId(session.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        List<ChatMessage> conversation = messageRepository.findBySessionIdOrderByTimestampAsc(session.getId());

        SymptomSummary summary = langChainTriageService.extractStructuredSummary(session.getSessionUuid(), conversation);
        summary.setSession(session);
        summary.setNurseReviewStatus("Pending Review");

        if (session.isEmergencyFlag()) {
            summary.setSuggestedPriority(TriagePriority.EMERGENCY);
            summary.setSafetyGuidance("RED FLAG WARNING SIGNS DETECTED: Emergency guidance provided to seek immediate emergency care.");
            summary.setRecommendedSpecialist("Emergency Department Physician / Trauma Specialist");
            summary.setSpecialistReason("Life-threatening red flags identified. Immediate emergency room evaluation, resuscitation, and diagnostic imaging required.");
        }

        SymptomSummary savedSummary = summaryRepository.save(summary);
        session.setSummary(savedSummary);
        if (!session.isEmergencyFlag() && session.getStatus() != SessionStatus.REVIEWED) {
            session.setStatus(SessionStatus.QUESTIONS_COMPLETE);
        }
        if (savedSummary.getSuggestedPriority() != null) {
            session.setTriagePriority(savedSummary.getSuggestedPriority());
        }
        sessionRepository.save(session);

        log.info("[SummaryService] Generated symptom summary for session: {}", session.getSessionUuid());
        return savedSummary;
    }

    @Transactional(readOnly = true)
    public Optional<SymptomSummary> getSummaryBySessionUuid(String sessionUuid) {
        return summaryRepository.findBySessionSessionUuid(sessionUuid);
    }

    /**
     * Nurse triage review workflow:
     * Updates review status, appends nurse notes, records reviewer identifier and timestamp.
     */
    @Transactional
    public SymptomSummary updateNurseReview(String sessionUuid, ReviewStatusUpdateRequest request) {
        ChatSession session = sessionRepository.findBySessionUuid(sessionUuid)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionUuid));

        SymptomSummary summary = summaryRepository.findBySessionSessionUuid(sessionUuid)
                .orElseGet(() -> generateAndSaveSummary(session));

        summary.setNurseReviewStatus(request.getReviewStatus() != null ? request.getReviewStatus() : "Reviewed");
        summary.setNurseNotes(request.getNurseNotes());
        summary.setReviewedBy(request.getReviewedBy() != null && !request.getReviewedBy().trim().isEmpty() ?
                request.getReviewedBy().trim() : "Triage Nurse");
        summary.setReviewedAt(LocalDateTime.now());

        if ("Reviewed".equalsIgnoreCase(summary.getNurseReviewStatus())) {
            session.setStatus(SessionStatus.REVIEWED);
            sessionRepository.save(session);
        }

        return summaryRepository.save(summary);
    }
}
