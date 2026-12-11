package com.clinic.triage.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Deterministic medical safety guardrail.
 * Detects critical red flag warning signs in patient-reported text.
 * Strictly adheres to healthcare triage safety protocols:
 * 1. Immediate halting of non-urgent questioning.
 * 2. Unambiguous emergency directive to seek 911 / ER care immediately.
 * 3. Never attempts automated diagnosis or medication recommendation.
 */
@Service
public class MedicalSafetyGuardrail {

    public static class SafetyResult {
        private final boolean emergency;
        private final String triggerReason;
        private final String emergencyGuidance;

        public SafetyResult(boolean emergency, String triggerReason, String emergencyGuidance) {
            this.emergency = emergency;
            this.triggerReason = triggerReason;
            this.emergencyGuidance = emergencyGuidance;
        }

        public boolean isEmergency() {
            return emergency;
        }

        public String getTriggerReason() {
            return triggerReason;
        }

        public String getEmergencyGuidance() {
            return emergencyGuidance;
        }

        public static SafetyResult safe() {
            return new SafetyResult(false, null, null);
        }

        public static SafetyResult emergency(String reason, String guidance) {
            return new SafetyResult(true, reason, guidance);
        }
    }

    private static final List<EmergencyPattern> EMERGENCY_PATTERNS = Arrays.asList(
            // Cardiac / Chest Pain red flags
            new EmergencyPattern(
                    Pattern.compile("\\b(chest pain|heart attack|crushing chest|chest pressure|radiating to (arm|jaw|neck)|cardiac arrest)\\b", Pattern.CASE_INSENSITIVE),
                    "Chest pain or potential acute coronary syndrome",
                    "CRITICAL EMERGENCY ALERT: Chest pain, chest pressure, or pain radiating to your arm or jaw can indicate a life-threatening cardiac event. Please call emergency services (911 / 112 / 999) or have someone take you to the nearest emergency department immediately. Do not drive yourself."
            ),
            // Severe Respiratory Distress
            new EmergencyPattern(
                    Pattern.compile("\\b(cannot breathe|can't breathe|unable to breathe|severe shortness of breath|gasping for air|turning blue|suffocating|choking)\\b", Pattern.CASE_INSENSITIVE),
                    "Severe respiratory compromise / acute dyspnea",
                    "CRITICAL EMERGENCY ALERT: Severe difficulty breathing or inability to catch your breath requires immediate emergency medical evaluation. Please call emergency services (911 / 112 / 999) immediately."
            ),
            // Neurological / Stroke red flags (FAST)
            new EmergencyPattern(
                    Pattern.compile("\\b(face drooping|facial droop|arm weakness|slurred speech|sudden numbness on one side|cannot speak|thunderclap headache|sudden worst headache|stroke|seizure|convulsions)\\b", Pattern.CASE_INSENSITIVE),
                    "Potential stroke (FAST signs) or acute neurological emergency",
                    "CRITICAL EMERGENCY ALERT: Sudden facial droop, arm weakness, difficulty speaking, or a sudden explosive headache are hallmark warning signs of a stroke or neurological emergency. Call emergency services (911 / 112 / 999) right away. Time is critical."
            ),
            // Acute massive hemorrhage
            new EmergencyPattern(
                    Pattern.compile("\\b(coughing (up )?blood|vomiting blood|uncontrolled bleeding|gushing blood|severe hemorrhage)\\b", Pattern.CASE_INSENSITIVE),
                    "Acute hemorrhage or hemoptysis",
                    "CRITICAL EMERGENCY ALERT: Heavy, uncontrolled bleeding or coughing/vomiting blood requires immediate emergency intervention. Please call 911 or proceed to the nearest emergency room."
            ),
            // Anaphylaxis / Severe allergic reaction
            new EmergencyPattern(
                    Pattern.compile("\\b(throat (closing|swelling)|tongue (swelling|swollen)|anaphylaxis|can't swallow|unable to swallow air)\\b", Pattern.CASE_INSENSITIVE),
                    "Suspected severe anaphylaxis / airway compromise",
                    "CRITICAL EMERGENCY ALERT: Swelling of the throat, tongue, or sensation of airway closure indicates a severe allergic reaction (anaphylaxis). Administer an epinephrine auto-injector (EpiPen) if available, and call emergency services (911 / 112 / 999) immediately."
            ),
            // Altered mental state / loss of consciousness
            new EmergencyPattern(
                    Pattern.compile("\\b(passed out|loss of consciousness|fainted and won't wake|unresponsive|collapsed)\\b", Pattern.CASE_INSENSITIVE),
                    "Loss of consciousness / unresponsiveness",
                    "CRITICAL EMERGENCY ALERT: Loss of consciousness or unresponsiveness is a medical emergency. Please call emergency services immediately."
            ),
            // Self-harm / crisis
            new EmergencyPattern(
                    Pattern.compile("\\b(kill myself|suicide|end my life|want to die|overdose intentionally)\\b", Pattern.CASE_INSENSITIVE),
                    "Crisis and mental health emergency",
                    "CRISIS ALERT: If you are in immediate danger of hurting yourself, please call emergency services (911) or contact the Suicide & Crisis Lifeline by dialing or texting 988 (in the US/Canada) or your local crisis helpline immediately. Compassionate professionals are available 24/7 to help you."
            )
    );

    /**
     * Inspects patient input text against emergency warning signs.
     */
    public SafetyResult evaluateInput(String text) {
        if (text == null || text.trim().isEmpty()) {
            return SafetyResult.safe();
        }

        for (EmergencyPattern ep : EMERGENCY_PATTERNS) {
            if (ep.pattern.matcher(text).find()) {
                return SafetyResult.emergency(ep.reason, ep.guidance);
            }
        }

        return SafetyResult.safe();
    }

    private static class EmergencyPattern {
        final Pattern pattern;
        final String reason;
        final String guidance;

        EmergencyPattern(Pattern pattern, String reason, String guidance) {
            this.pattern = pattern;
            this.reason = reason;
            this.guidance = guidance;
        }
    }
}
