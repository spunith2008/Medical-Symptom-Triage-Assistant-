package com.clinic.triage;

import com.clinic.triage.service.MedicalSafetyGuardrail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicalSafetyGuardrailTest {

    private MedicalSafetyGuardrail guardrail;

    @BeforeEach
    void setUp() {
        guardrail = new MedicalSafetyGuardrail();
    }

    @Test
    @DisplayName("Should detect emergency for severe chest pain radiating to arm")
    void testChestPainEmergency() {
        String input = "I am having severe crushing chest pain radiating to my left arm.";
        MedicalSafetyGuardrail.SafetyResult result = guardrail.evaluateInput(input);

        assertTrue(result.isEmergency(), "Chest pain radiating to arm must trigger emergency");
        assertNotNull(result.getEmergencyGuidance());
        assertTrue(result.getEmergencyGuidance().contains("911"));
    }

    @Test
    @DisplayName("Should detect emergency for stroke symptoms (facial droop, slurred speech)")
    void testStrokeSymptomsEmergency() {
        String input = "My grandmother has sudden face drooping and slurred speech.";
        MedicalSafetyGuardrail.SafetyResult result = guardrail.evaluateInput(input);

        assertTrue(result.isEmergency(), "Stroke FAST warning signs must trigger emergency");
    }

    @Test
    @DisplayName("Should detect emergency for acute respiratory distress")
    void testSevereShortnessOfBreathEmergency() {
        String input = "I cannot breathe and I am gasping for air.";
        MedicalSafetyGuardrail.SafetyResult result = guardrail.evaluateInput(input);

        assertTrue(result.isEmergency(), "Severe dyspnea must trigger emergency");
    }

    @Test
    @DisplayName("Should pass safe for routine non-emergency symptoms")
    void testRoutineSymptomsPass() {
        String input = "I have a sore throat, dry cough, and mild runny nose for 3 days.";
        MedicalSafetyGuardrail.SafetyResult result = guardrail.evaluateInput(input);

        assertFalse(result.isEmergency(), "Common cold symptoms should not trigger emergency alert");
        assertNull(result.getEmergencyGuidance());
    }

    @Test
    @DisplayName("Should handle null and empty input safely")
    void testNullAndEmptyInput() {
        assertFalse(guardrail.evaluateInput(null).isEmergency());
        assertFalse(guardrail.evaluateInput("").isEmergency());
        assertFalse(guardrail.evaluateInput("   ").isEmergency());
    }
}
