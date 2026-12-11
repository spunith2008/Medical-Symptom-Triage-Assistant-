package com.clinic.triage.model.dto;

public class NurseDashboardStats {

    private long totalSessions;
    private long pendingReviews;
    private long completedReviews;
    private long emergencyCount;

    public NurseDashboardStats() {
    }

    public NurseDashboardStats(long totalSessions, long pendingReviews, long completedReviews, long emergencyCount) {
        this.totalSessions = totalSessions;
        this.pendingReviews = pendingReviews;
        this.completedReviews = completedReviews;
        this.emergencyCount = emergencyCount;
    }

    public long getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(long totalSessions) {
        this.totalSessions = totalSessions;
    }

    public long getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(long pendingReviews) {
        this.pendingReviews = pendingReviews;
    }

    public long getCompletedReviews() {
        return completedReviews;
    }

    public void setCompletedReviews(long completedReviews) {
        this.completedReviews = completedReviews;
    }

    public long getEmergencyCount() {
        return emergencyCount;
    }

    public void setEmergencyCount(long emergencyCount) {
        this.emergencyCount = emergencyCount;
    }
}
