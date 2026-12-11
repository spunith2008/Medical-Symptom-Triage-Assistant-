package com.clinic.triage.model.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatRequest {

    private String sessionUuid;

    @NotBlank(message = "Message content cannot be blank")
    private String message;

    private String patientName;
    private Integer patientAge;
    private String patientGender;

    public ChatRequest() {
    }

    public ChatRequest(String sessionUuid, String message) {
        this.sessionUuid = sessionUuid;
        this.message = message;
    }

    public String getSessionUuid() {
        return sessionUuid;
    }

    public void setSessionUuid(String sessionUuid) {
        this.sessionUuid = sessionUuid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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
}
