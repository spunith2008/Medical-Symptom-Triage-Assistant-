package com.clinic.triage.model.enums;

/**
 * Suggested triage priority classification for clinic nurses.
 * Note: Purely informational to assist nursing staff; not an automated diagnosis.
 */
public enum TriagePriority {
    NON_URGENT("Non-Urgent", "Routine clinic check or mild intermittent symptom"),
    STANDARD("Standard", "Requires medical evaluation within standard clinic queue"),
    URGENT("Urgent", "Moderate to severe symptoms requiring prompt nursing attention"),
    EMERGENCY("Emergency", "Life-threatening red flags detected - immediate ER transfer");

    private final String displayName;
    private final String description;

    TriagePriority(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
