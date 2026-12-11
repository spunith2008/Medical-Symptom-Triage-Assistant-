package com.clinic.triage.model.dto;

import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SessionResponse {

    private Long id;
    private String sessionUuid;
    private String patientName;
    private Integer patientAge;
    private String patientGender;
    private int questionCount;
    private SessionStatus status;
    private TriagePriority triagePriority;
    private boolean emergencyFlag;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MessageDto> messages = new ArrayList<>();
    private SummaryResponse summary;

    public SessionResponse() {
    }

    public static SessionResponse fromEntity(ChatSession session, boolean includeMessages) {
        if (session == null) {
            return null;
        }
        SessionResponse dto = new SessionResponse();
        dto.setId(session.getId());
        dto.setSessionUuid(session.getSessionUuid());
        dto.setPatientName(session.getPatientName());
        dto.setPatientAge(session.getPatientAge());
        dto.setPatientGender(session.getPatientGender());
        dto.setQuestionCount(session.getQuestionCount());
        dto.setStatus(session.getStatus());
        dto.setTriagePriority(session.getTriagePriority());
        dto.setEmergencyFlag(session.isEmergencyFlag());
        dto.setCreatedAt(session.getCreatedAt());
        dto.setUpdatedAt(session.getUpdatedAt());

        if (includeMessages && session.getMessages() != null) {
            dto.setMessages(session.getMessages().stream()
                    .map(MessageDto::fromEntity)
                    .collect(Collectors.toList()));
        }

        if (session.getSummary() != null) {
            dto.setSummary(SummaryResponse.fromEntity(session.getSummary()));
        }

        return dto;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSessionUuid() {
        return sessionUuid;
    }

    public void setSessionUuid(String sessionUuid) {
        this.sessionUuid = sessionUuid;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getPatientAge() {
        return patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public String getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(String patientGender) {
        this.patientGender = patientGender;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public TriagePriority getTriagePriority() {
        return triagePriority;
    }

    public void setTriagePriority(TriagePriority triagePriority) {
        this.triagePriority = triagePriority;
    }

    public boolean isEmergencyFlag() {
        return emergencyFlag;
    }

    public void setEmergencyFlag(boolean emergencyFlag) {
        this.emergencyFlag = emergencyFlag;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<MessageDto> getMessages() {
        return messages;
    }

    public void setMessages(List<MessageDto> messages) {
        this.messages = messages;
    }

    public SummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(SummaryResponse summary) {
        this.summary = summary;
    }
}
