package com.clinic.triage.model.enums;

/**
 * Tracks the workflow lifecycle status of a patient triage session.
 */
public enum SessionStatus {
    IN_PROGRESS,          // Chat active, collecting symptoms and asking follow-ups
    QUESTIONS_COMPLETE,   // 3 clarifying questions answered or user finished intake; summary ready
    EMERGENCY_TRIGGERED,  // Red flag warning signs detected; routine chat halted
    REVIEWED              // Nurse has completed triage review and entered clinical notes
}
