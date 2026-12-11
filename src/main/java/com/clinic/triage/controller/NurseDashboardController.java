package com.clinic.triage.controller;

import com.clinic.triage.model.dto.NurseDashboardStats;
import com.clinic.triage.model.dto.ReviewStatusUpdateRequest;
import com.clinic.triage.model.dto.SessionResponse;
import com.clinic.triage.model.dto.SummaryResponse;
import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;
import com.clinic.triage.repository.ChatSessionRepository;
import com.clinic.triage.repository.SymptomSummaryRepository;
import com.clinic.triage.service.ChatSessionService;
import com.clinic.triage.service.SymptomSummaryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/nurse")
@CrossOrigin(origins = "*")
public class NurseDashboardController {

    private final ChatSessionRepository sessionRepository;
    private final SymptomSummaryRepository summaryRepository;
    private final ChatSessionService sessionService;
    private final SymptomSummaryService summaryService;

    public NurseDashboardController(ChatSessionRepository sessionRepository,
                                    SymptomSummaryRepository summaryRepository,
                                    ChatSessionService sessionService,
                                    SymptomSummaryService summaryService) {
        this.sessionRepository = sessionRepository;
        this.summaryRepository = summaryRepository;
        this.sessionService = sessionService;
        this.summaryService = summaryService;
    }

    /**
     * Lists patient triage sessions with optional filtering for the nurse dashboard.
     */
    @GetMapping("/sessions")
    public ResponseEntity<List<SessionResponse>> getSessions(
            @RequestParam(required = false) SessionStatus status,
            @RequestParam(required = false) TriagePriority priority,
            @RequestParam(required = false) String reviewStatus,
            @RequestParam(required = false) String keyword) {

        List<ChatSession> sessions = sessionRepository.filterSessions(
                status, priority,
                (reviewStatus != null && !reviewStatus.trim().isEmpty()) ? reviewStatus : null,
                (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null
        );

        List<SessionResponse> response = sessions.stream()
                .map(s -> SessionResponse.fromEntity(s, false))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * Fetches detailed session information including full conversation transcript
     * and structured symptom summary for clinical nurse review.
     */
    @GetMapping("/sessions/{sessionUuid}")
    public ResponseEntity<SessionResponse> getSessionDetails(@PathVariable String sessionUuid) {
        ChatSession session = sessionService.getSessionByUuid(sessionUuid);
        return ResponseEntity.ok(SessionResponse.fromEntity(session, true));
    }

    /**
     * Updates nurse triage review status (Pending Review -> Reviewed) and appends clinical observations.
     */
    @PutMapping("/sessions/{sessionUuid}/review")
    public ResponseEntity<SummaryResponse> updateReviewStatus(
            @PathVariable String sessionUuid,
            @Valid @RequestBody ReviewStatusUpdateRequest request) {
        SymptomSummary updatedSummary = summaryService.updateNurseReview(sessionUuid, request);
        return ResponseEntity.ok(SummaryResponse.fromEntity(updatedSummary));
    }

    /**
     * Provides aggregated statistics for the nurse dashboard counters.
     */
    @GetMapping("/stats")
    public ResponseEntity<NurseDashboardStats> getStats() {
        long total = sessionRepository.count();
        long pending = summaryRepository.countByNurseReviewStatus("Pending Review");
        long reviewed = summaryRepository.countByNurseReviewStatus("Reviewed");
        long emergency = sessionRepository.countByEmergencyFlagTrue();

        return ResponseEntity.ok(new NurseDashboardStats(total, pending, reviewed, emergency));
    }
}
