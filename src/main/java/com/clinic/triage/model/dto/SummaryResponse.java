package com.clinic.triage.model.dto;

import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.TriagePriority;

import java.time.LocalDateTime;

public class SummaryResponse {

    private Long id;
    private String sessionUuid;
    private String primarySymptoms;
    private String symptomDuration;
    private String severityLevel;
    private String associatedSymptoms;
    private String followUpAnswers;
    private String missingInformation;
    private String safetyGuidance;
    private String recommendedSpecialist;
    private String specialistReason;
    private TriagePriority suggestedPriority;
    private String nurseReviewStatus;
    private String nurseNotes;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;

    public SummaryResponse() {
    }

    public static SummaryResponse fromEntity(SymptomSummary summary) {
        if (summary == null) {
            return null;
        }
        SummaryResponse dto = new SummaryResponse();
        dto.setId(summary.getId());
        if (summary.getSession() != null) {
            dto.setSessionUuid(summary.getSession().getSessionUuid());
        }
        dto.setPrimarySymptoms(summary.getPrimarySymptoms());
        dto.setSymptomDuration(summary.getSymptomDuration());
        dto.setSeverityLevel(summary.getSeverityLevel());
        dto.setAssociatedSymptoms(summary.getAssociatedSymptoms());
        dto.setFollowUpAnswers(summary.getFollowUpAnswers());
        dto.setMissingInformation(summary.getMissingInformation());
        dto.setSafetyGuidance(summary.getSafetyGuidance());
        dto.setRecommendedSpecialist(summary.getRecommendedSpecialist());
        dto.setSpecialistReason(summary.getSpecialistReason());
        dto.setSuggestedPriority(summary.getSuggestedPriority());
        dto.setNurseReviewStatus(summary.getNurseReviewStatus());
        dto.setNurseNotes(summary.getNurseNotes());
        dto.setReviewedBy(summary.getReviewedBy());
        dto.setReviewedAt(summary.getReviewedAt());
        dto.setCreatedAt(summary.getCreatedAt());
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

    public String getPrimarySymptoms() {
        return primarySymptoms;
    }

    public void setPrimarySymptoms(String primarySymptoms) {
        this.primarySymptoms = primarySymptoms;
    }

    public String getSymptomDuration() {
        return symptomDuration;
    }

    public void setSymptomDuration(String symptomDuration) {
        this.symptomDuration = symptomDuration;
    }

    public String getSeverityLevel() {
        return severityLevel;
    }

    public void setSeverityLevel(String severityLevel) {
        this.severityLevel = severityLevel;
    }

    public String getAssociatedSymptoms() {
        return associatedSymptoms;
    }

    public void setAssociatedSymptoms(String associatedSymptoms) {
        this.associatedSymptoms = associatedSymptoms;
    }

    public String getFollowUpAnswers() {
        return followUpAnswers;
    }

    public void setFollowUpAnswers(String followUpAnswers) {
        this.followUpAnswers = followUpAnswers;
    }

    public String getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(String missingInformation) {
        this.missingInformation = missingInformation;
    }

    public String getSafetyGuidance() {
        return safetyGuidance;
    }

    public void setSafetyGuidance(String safetyGuidance) {
        this.safetyGuidance = safetyGuidance;
    }

    public String getRecommendedSpecialist() {
        return recommendedSpecialist;
    }

    public void setRecommendedSpecialist(String recommendedSpecialist) {
        this.recommendedSpecialist = recommendedSpecialist;
    }

    public String getSpecialistReason() {
        return specialistReason;
    }

    public void setSpecialistReason(String specialistReason) {
        this.specialistReason = specialistReason;
    }

    public TriagePriority getSuggestedPriority() {
        return suggestedPriority;
    }

    public void setSuggestedPriority(TriagePriority suggestedPriority) {
        this.suggestedPriority = suggestedPriority;
    }

    public String getNurseReviewStatus() {
        return nurseReviewStatus;
    }

    public void setNurseReviewStatus(String nurseReviewStatus) {
        this.nurseReviewStatus = nurseReviewStatus;
    }

    public String getNurseNotes() {
        return nurseNotes;
    }

    public void setNurseNotes(String nurseNotes) {
        this.nurseNotes = nurseNotes;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
