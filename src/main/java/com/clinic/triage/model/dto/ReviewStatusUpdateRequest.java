package com.clinic.triage.model.dto;

import jakarta.validation.constraints.NotBlank;

public class ReviewStatusUpdateRequest {

    @NotBlank(message = "Review status must not be blank")
    private String reviewStatus; // "Pending Review" or "Reviewed"

    private String nurseNotes;
    private String reviewedBy;

    public ReviewStatusUpdateRequest() {
    }

    public ReviewStatusUpdateRequest(String reviewStatus, String nurseNotes, String reviewedBy) {
        this.reviewStatus = reviewStatus;
        this.nurseNotes = nurseNotes;
        this.reviewedBy = reviewedBy;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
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
}
