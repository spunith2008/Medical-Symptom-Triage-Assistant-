package com.clinic.triage.model.entity;

import com.clinic.triage.model.enums.TriagePriority;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing the structured clinical symptom intake summary
 * generated for the attending nurse and medical staff.
 */
@Entity
@Table(name = "symptom_summaries")
public class SymptomSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    @JsonBackReference
    private ChatSession session;

    @Column(name = "primary_symptoms", columnDefinition = "TEXT")
    private String primarySymptoms;

    @Column(name = "symptom_duration", length = 120)
    private String symptomDuration;

    @Column(name = "severity_level", length = 80)
    private String severityLevel;

    @Column(name = "associated_symptoms", columnDefinition = "TEXT")
    private String associatedSymptoms;

    @Column(name = "follow_up_answers", columnDefinition = "TEXT")
    private String followUpAnswers;

    @Column(name = "missing_information", columnDefinition = "TEXT")
    private String missingInformation;

    @Column(name = "safety_guidance", columnDefinition = "TEXT")
    private String safetyGuidance;

    @Column(name = "recommended_specialist", length = 100)
    private String recommendedSpecialist;

    @Column(name = "specialist_reason", columnDefinition = "TEXT")
    private String specialistReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "suggested_priority", length = 20)
    private TriagePriority suggestedPriority = TriagePriority.STANDARD;

    @Column(name = "nurse_review_status", nullable = false, length = 30)
    private String nurseReviewStatus = "Pending Review"; // "Pending Review" or "Reviewed"

    @Column(name = "nurse_notes", columnDefinition = "TEXT")
    private String nurseNotes;

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public SymptomSummary() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.nurseReviewStatus == null) {
            this.nurseReviewStatus = "Pending Review";
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ChatSession getSession() {
        return session;
    }

    public void setSession(ChatSession session) {
        this.session = session;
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
