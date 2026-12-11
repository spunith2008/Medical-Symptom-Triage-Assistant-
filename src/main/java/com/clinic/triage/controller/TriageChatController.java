package com.clinic.triage.controller;

import com.clinic.triage.model.dto.ChatRequest;
import com.clinic.triage.model.dto.ChatResponse;
import com.clinic.triage.model.dto.SessionResponse;
import com.clinic.triage.model.dto.SummaryResponse;
import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.service.ChatSessionService;
import com.clinic.triage.service.SymptomSummaryService;
import com.clinic.triage.service.TriageChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class TriageChatController {

    private final ChatSessionService sessionService;
    private final TriageChatService triageChatService;
    private final SymptomSummaryService summaryService;

    public TriageChatController(ChatSessionService sessionService,
                                TriageChatService triageChatService,
                                SymptomSummaryService summaryService) {
        this.sessionService = sessionService;
        this.triageChatService = triageChatService;
        this.summaryService = summaryService;
    }

    /**
     * Starts a new patient triage session and returns initial state with welcome message.
     */
    @PostMapping("/session/start")
    public ResponseEntity<SessionResponse> startSession(
            @RequestParam(required = false, defaultValue = "Anonymous Patient") String patientName,
            @RequestParam(required = false) Integer age,
            @RequestParam(required = false) String gender) {
        ChatSession session = sessionService.startNewSession(patientName, age, gender);
        return ResponseEntity.ok(SessionResponse.fromEntity(session, true));
    }

    /**
     * Submits a patient message, processes conversation with LangChain4j ChatMemory,
     * checks medical safety guardrails, asks up to 3 clarifying questions,
     * and automatically triggers summary upon completion.
     */
    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = triageChatService.processPatientMessage(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves full session metadata, conversation messages, and symptom summary.
     */
    @GetMapping("/session/{sessionUuid}")
    public ResponseEntity<SessionResponse> getSession(@PathVariable String sessionUuid) {
        ChatSession session = sessionService.getSessionByUuid(sessionUuid);
        return ResponseEntity.ok(SessionResponse.fromEntity(session, true));
    }

    /**
     * Retrieves the generated structured symptom summary for a session.
     */
    @GetMapping("/session/{sessionUuid}/summary")
    public ResponseEntity<SummaryResponse> getSummary(@PathVariable String sessionUuid) {
        ChatSession session = sessionService.getSessionByUuid(sessionUuid);
        SymptomSummary summary = summaryService.getSummaryBySessionUuid(sessionUuid)
                .orElseGet(() -> summaryService.generateAndSaveSummary(session));
        return ResponseEntity.ok(SummaryResponse.fromEntity(summary));
    }

    /**
     * Allows patient to conclude intake early if they choose not to answer more questions.
     */
    @PostMapping("/session/{sessionUuid}/complete")
    public ResponseEntity<ChatResponse> completeIntakeEarly(@PathVariable String sessionUuid) {
        ChatResponse response = triageChatService.completeIntakeEarly(sessionUuid);
        return ResponseEntity.ok(response);
    }
}
