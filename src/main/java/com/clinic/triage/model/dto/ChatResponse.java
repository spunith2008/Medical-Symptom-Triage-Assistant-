package com.clinic.triage.model.dto;

public class ChatResponse {

    private String sessionUuid;
    private String aiMessage;
    private int questionCount;
    private int maxQuestions = 3;
    private boolean isQuestion;
    private boolean intakeCompleted;
    private boolean emergencyDetected;
    private String emergencyNotice;
    private SummaryResponse summary;

    public ChatResponse() {
    }

    public ChatResponse(String sessionUuid, String aiMessage, int questionCount, boolean isQuestion) {
        this.sessionUuid = sessionUuid;
        this.aiMessage = aiMessage;
        this.questionCount = questionCount;
        this.isQuestion = isQuestion;
    }

    // Getters and Setters

    public String getSessionUuid() {
        return sessionUuid;
    }

    public void setSessionUuid(String sessionUuid) {
        this.sessionUuid = sessionUuid;
    }

    public String getAiMessage() {
        return aiMessage;
    }

    public void setAiMessage(String aiMessage) {
        this.aiMessage = aiMessage;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public int getMaxQuestions() {
        return maxQuestions;
    }

    public void setMaxQuestions(int maxQuestions) {
        this.maxQuestions = maxQuestions;
    }

    public boolean isQuestion() {
        return isQuestion;
    }

    public void setQuestion(boolean question) {
        isQuestion = question;
    }

    public boolean isIntakeCompleted() {
        return intakeCompleted;
    }

    public void setIntakeCompleted(boolean intakeCompleted) {
        this.intakeCompleted = intakeCompleted;
    }

    public boolean isEmergencyDetected() {
        return emergencyDetected;
    }

    public void setEmergencyDetected(boolean emergencyDetected) {
        this.emergencyDetected = emergencyDetected;
    }

    public String getEmergencyNotice() {
        return emergencyNotice;
    }

    public void setEmergencyNotice(String emergencyNotice) {
        this.emergencyNotice = emergencyNotice;
    }

    public SummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(SummaryResponse summary) {
        this.summary = summary;
    }
}
