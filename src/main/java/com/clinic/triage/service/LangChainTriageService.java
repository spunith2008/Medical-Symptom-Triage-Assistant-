package com.clinic.triage.service;

import com.clinic.triage.config.LangChainConfig;
import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.TriagePriority;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service managing LangChain4j LLM interactions, ChatMemory integration,
 * clarifying question generation, and structured symptom summary extraction.
 */
@Service
public class LangChainTriageService {

    private static final Logger log = LoggerFactory.getLogger(LangChainTriageService.class);

    private final ChatLanguageModel chatLanguageModel;
    private final LangChainConfig langChainConfig;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_INSTRUCTION =
            "You are the Medical Symptom Triage Assistant for HopeCare Health Clinic.\n" +
            "Your sole purpose is to interact with patients before their appointment and collect symptom information for the attending triage nurse.\n\n" +
            "STRICT CLINICAL SAFETY RULES:\n" +
            "1. You are NOT a doctor. You MUST NEVER diagnose medical conditions (e.g., do not say 'You have bronchitis', 'This sounds like migraine', etc.).\n" +
            "2. You MUST NEVER prescribe or recommend medications, home remedies, or medical treatments.\n" +
            "3. If any life-threatening red flags appear (severe chest pain, stroke signs, difficulty breathing, severe bleeding), instruct the patient to seek emergency care (911) immediately.\n" +
            "4. Your tone must be empathetic, calm, professional, and concise.\n" +
            "5. Ask at most ONE relevant, focused clarifying question per response.\n" +
            "6. Ask only about information that has NOT already been provided by the patient (e.g., duration, severity on a 1-10 scale, triggers, or associated symptoms).\n" +
            "7. Never repeat a question the patient has already answered.\n" +
            "8. Keep each response concise (2-3 sentences max).";

    public LangChainTriageService(ChatLanguageModel chatLanguageModel,
                                  LangChainConfig langChainConfig,
                                  ObjectMapper objectMapper) {
        this.chatLanguageModel = chatLanguageModel;
        this.langChainConfig = langChainConfig;
        this.objectMapper = objectMapper;
    }

    /**
     * Generates a clarifying follow-up question or response using LangChain4j ChatMemory.
     *
     * @param sessionUuid     The unique session ID
     * @param patientMessage  The latest message sent by the patient
     * @param questionNumber  The current question index (1, 2, or 3)
     * @return AI response string containing empathetic acknowledgment and one clarifying question
     */
    public String generateClarifyingQuestion(String sessionUuid, String patientMessage, int questionNumber) {
        ChatMemory memory = langChainConfig.getOrCreateMemory(sessionUuid);

        // Ensure SystemMessage is present at the start of memory
        if (memory.messages().isEmpty()) {
            memory.add(SystemMessage.from(SYSTEM_INSTRUCTION));
        }

        // Add the patient's message to conversation memory
        memory.add(UserMessage.from(patientMessage));

        if (langChainConfig.hasLiveApiKey() && chatLanguageModel != null) {
            try {
                // Prepare context messages including system instructions and conversation memory
                List<dev.langchain4j.data.message.ChatMessage> promptMessages = new ArrayList<>(memory.messages());

                // Add steering instruction for the specific turn count
                String turnGuidance = String.format(
                        "\n[Turn Directive: This is follow-up question #%d of 3. " +
                        "Acknowledge the patient's previous response empathetically. " +
                        "Ask exactly ONE specific clarifying question about an unaddressed clinical detail " +
                        "(such as symptom duration, severity on a 1-10 scale, or any associated symptoms like fever or nausea). " +
                        "Do NOT diagnose or suggest medications.]",
                        questionNumber
                );
                promptMessages.add(SystemMessage.from(turnGuidance));

                log.info("[LangChain4j] Sending conversation with {} messages to LLM for session {}",
                        promptMessages.size(), sessionUuid);

                String aiResponse = chatLanguageModel.generate(promptMessages).content().text();
                aiResponse = sanitizeAiResponse(aiResponse);

                // Save AI response to memory
                memory.add(AiMessage.from(aiResponse));
                return aiResponse;

            } catch (Exception e) {
                log.error("[LangChain4j] LLM API call error for session {}: {}", sessionUuid, e.getMessage());
                // Fall back to intelligent clinical heuristic response
            }
        }

        // Clinical heuristic fallback (used if API key is not configured or offline)
        String fallbackResponse = generateHeuristicClarifyingQuestion(memory, patientMessage, questionNumber);
        memory.add(AiMessage.from(fallbackResponse));
        return fallbackResponse;
    }

    /**
     * Generates the structured clinical summary from the conversation transcript.
     */
    public SymptomSummary extractStructuredSummary(String sessionUuid, List<ChatMessage> conversation) {
        StringBuilder transcript = new StringBuilder();
        for (ChatMessage msg : conversation) {
            transcript.append(msg.getSender().name())
                    .append(": ")
                    .append(msg.getContent())
                    .append("\n");
        }

        if (langChainConfig.hasLiveApiKey() && chatLanguageModel != null) {
            try {
                String extractionPrompt =
                        "You are an expert clinical triage documentation assistant.\n" +
                        "Review the following pre-visit symptom triage conversation between a patient and the triage assistant.\n\n" +
                        "CONVERSATION TRANSCRIPT:\n" + transcript.toString() + "\n\n" +
                        "Extract the information and respond ONLY with a valid JSON object matching this exact schema:\n" +
                        "{\n" +
                        "  \"primarySymptoms\": \"Concise description of the chief complaints\",\n" +
                        "  \"symptomDuration\": \"How long symptoms have been present (e.g., 3 days, 2 weeks, unsure)\",\n" +
                        "  \"severityLevel\": \"Patient-reported severity rating or description (e.g., 6/10 Moderate)\",\n" +
                        "  \"associatedSymptoms\": \"Secondary symptoms reported or explicitly denied\",\n" +
                        "  \"followUpAnswers\": \"Summary of answers given to clarifying questions\",\n" +
                        "  \"missingInformation\": \"Key clinical details not mentioned or left unanswered\",\n" +
                        "  \"safetyGuidance\": \"Safety advice or warning precautions communicated to the patient\",\n" +
                        "  \"recommendedSpecialist\": \"Medical specialty or type of doctor to consult (e.g. Dermatologist for hair fall/skin, Cardiologist for heart, Orthopedic Specialist for bone/back pain, ENT Specialist for ear/throat, Neurologist, Gastroenterologist, Pulmonologist, or General Physician)\",\n" +
                        "  \"specialistReason\": \"Brief clinical rationale explaining why this doctor should be consulted for these symptoms\",\n" +
                        "  \"suggestedPriority\": \"One of: NON_URGENT, STANDARD, URGENT, EMERGENCY\"\n" +
                        "}\n" +
                        "Do not include markdown code fences or other text outside the JSON.";

                String jsonResponse = chatLanguageModel.generate(extractionPrompt);
                jsonResponse = cleanJsonFences(jsonResponse);

                JsonNode root = objectMapper.readTree(jsonResponse);

                SymptomSummary summary = new SymptomSummary();
                summary.setPrimarySymptoms(getText(root, "primarySymptoms", "Reported symptoms"));
                summary.setSymptomDuration(getText(root, "symptomDuration", "Not specified"));
                summary.setSeverityLevel(getText(root, "severityLevel", "Not reported"));
                summary.setAssociatedSymptoms(getText(root, "associatedSymptoms", "None reported"));
                summary.setFollowUpAnswers(getText(root, "followUpAnswers", "Provided during triage chat"));
                summary.setMissingInformation(getText(root, "missingInformation", "None noted"));
                summary.setSafetyGuidance(getText(root, "safetyGuidance", "Standard pre-visit clinic instructions"));
                summary.setRecommendedSpecialist(getText(root, "recommendedSpecialist", "General Physician (Internal Medicine)"));
                summary.setSpecialistReason(getText(root, "specialistReason", "Consultation recommended based on reported symptoms."));

                String priorityStr = getText(root, "suggestedPriority", "STANDARD");
                try {
                    summary.setSuggestedPriority(TriagePriority.valueOf(priorityStr.toUpperCase()));
                } catch (Exception e) {
                    summary.setSuggestedPriority(TriagePriority.STANDARD);
                }

                return summary;

            } catch (Exception e) {
                log.error("[LangChain4j] Summary generation error for session {}: {}", sessionUuid, e.getMessage());
            }
        }

        // Fallback structured extraction from transcript
        return generateHeuristicSummary(conversation);
    }

    /**
     * Medical safety filter to ensure no unauthorized medical prescriptions or diagnoses leak.
     */
    private String sanitizeAiResponse(String response) {
        if (response == null) return "Thank you for sharing that information with us.";

        // Strip accidental diagnostic assertions if present
        String sanitized = response.replaceAll("(?i)\\b(you have|I diagnose you with|you are suffering from)\\b", "you may be experiencing symptoms consistent with");
        sanitized = sanitized.replaceAll("(?i)\\b(you should take|take (antibiotics|ibuprofen|paracetamol|aspirin|steroids))\\b", "discuss with your healthcare provider whether medications like");
        return sanitized.trim();
    }

    private String cleanJsonFences(String raw) {
        if (raw == null) return "{}";
        String cleaned = raw.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    private String getText(JsonNode node, String field, String defaultValue) {
        if (node.has(field) && !node.get(field).isNull()) {
            return node.get(field).asText();
        }
        return defaultValue;
    }

    /**
     * Intelligent clinical heuristic question generation.
     * Checks what essential information has not yet been collected.
     */
    private String generateHeuristicClarifyingQuestion(ChatMemory memory, String patientMessage, int questionNumber) {
        String fullChat = memory.messages().stream()
                .map(m -> m.type() + ": " + m.text())
                .reduce("", (a, b) -> a + " " + b).toLowerCase();

        boolean hasDuration = fullChat.contains("day") || fullChat.contains("week") || fullChat.contains("month") ||
                              fullChat.contains("hour") || fullChat.contains("yesterday") || fullChat.contains("started");

        boolean hasSeverity = fullChat.contains("/10") || fullChat.contains("scale") || fullChat.contains("severe") ||
                              fullChat.contains("mild") || fullChat.contains("moderate") || fullChat.contains("pain is");

        boolean hasAssociated = fullChat.contains("fever") || fullChat.contains("cough") || fullChat.contains("headache") ||
                                fullChat.contains("nausea") || fullChat.contains("dizzy") || fullChat.contains("also have");

        if (questionNumber == 1) {
            if (!hasDuration) {
                return "Thank you for letting us know. To help the nursing staff prepare, approximately how long have you been experiencing these symptoms?";
            } else if (!hasSeverity) {
                return "Thank you for providing those details. On a scale of 1 to 10 (where 1 is very mild and 10 is the most severe pain/discomfort imaginable), how would you rate your current symptom severity?";
            } else {
                return "Thank you for explaining that. Have you noticed any other associated symptoms, such as a fever, chills, dizziness, or nausea?";
            }
        } else if (questionNumber == 2) {
            if (!hasSeverity) {
                return "Understood. On a scale of 1 to 10, how severe would you rate your discomfort or symptoms right now?";
            } else if (!hasAssociated) {
                return "Thank you. Have you noticed any other symptoms accompanying this, such as body aches, fever, fatigue, or changes in appetite?";
            } else {
                return "I appreciate you clarifying. Have you noticed if anything specific makes the symptoms better or worse, or have they been staying about the same?";
            }
        } else {
            // Question 3
            if (!hasAssociated) {
                return "Got it. Lastly, are there any other medical conditions, allergies, or related symptoms you would like the nurse to know before your appointment?";
            } else {
                return "Thank you for those details. As our final clarifying question, have these symptoms been progressively getting worse, improving, or staying fairly steady?";
            }
        }
    }

    /**
     * Intelligent heuristic summary generator from transcript.
     */
    private SymptomSummary generateHeuristicSummary(List<ChatMessage> conversation) {
        SymptomSummary summary = new SymptomSummary();

        List<String> patientTexts = new ArrayList<>();
        List<String> aiQuestions = new ArrayList<>();

        for (ChatMessage msg : conversation) {
            if (msg.getSender() == com.clinic.triage.model.enums.SenderType.PATIENT) {
                patientTexts.add(msg.getContent());
            } else if (msg.getSender() == com.clinic.triage.model.enums.SenderType.AI && msg.isQuestion()) {
                aiQuestions.add(msg.getContent());
            }
        }

        String primary = !patientTexts.isEmpty() ? patientTexts.get(0) : "Unspecified symptoms";
        summary.setPrimarySymptoms(primary);

        String allPatientText = String.join(" ", patientTexts).toLowerCase();

        // Duration detection
        String duration = "Not explicitly stated";
        if (allPatientText.contains("day")) {
            duration = "Several days (reported by patient)";
        } else if (allPatientText.contains("week")) {
            duration = "1 or more weeks";
        } else if (allPatientText.contains("yesterday")) {
            duration = "Since yesterday";
        } else if (allPatientText.contains("hour")) {
            duration = "Recent onset (hours)";
        }
        summary.setSymptomDuration(duration);

        // Severity detection
        String severity = "Moderate (standard clinic intake)";
        if (allPatientText.contains("10/10") || allPatientText.contains("9/10") || allPatientText.contains("8/10") || allPatientText.contains("severe")) {
            severity = "Severe (Patient rated high severity)";
            summary.setSuggestedPriority(TriagePriority.URGENT);
        } else if (allPatientText.contains("mild") || allPatientText.contains("1/10") || allPatientText.contains("2/10") || allPatientText.contains("3/10")) {
            severity = "Mild (Patient rated low severity)";
            summary.setSuggestedPriority(TriagePriority.NON_URGENT);
        } else {
            summary.setSuggestedPriority(TriagePriority.STANDARD);
        }
        summary.setSeverityLevel(severity);

        // Associated symptoms
        List<String> associated = new ArrayList<>();
        if (allPatientText.contains("fever")) associated.add("Fever");
        if (allPatientText.contains("cough")) associated.add("Cough");
        if (allPatientText.contains("headache")) associated.add("Headache");
        if (allPatientText.contains("nausea")) associated.add("Nausea");
        if (allPatientText.contains("fatigue") || allPatientText.contains("tired")) associated.add("Fatigue");
        if (allPatientText.contains("throat")) associated.add("Sore throat");
        if (allPatientText.contains("body ache") || allPatientText.contains("chills")) associated.add("Chills/Body aches");

        summary.setAssociatedSymptoms(associated.isEmpty() ? "No prominent secondary symptoms mentioned" : String.join(", ", associated));

        // Follow up answers summary
        StringBuilder qaSummary = new StringBuilder();
        int max = Math.min(aiQuestions.size(), patientTexts.size() - 1);
        for (int i = 0; i < max; i++) {
            qaSummary.append("Q: ").append(aiQuestions.get(i)).append("\n")
                     .append("A: ").append(patientTexts.get(i + 1)).append("\n\n");
        }
        summary.setFollowUpAnswers(qaSummary.length() > 0 ? qaSummary.toString().trim() : "Patient provided intake responses.");

        summary.setMissingInformation("Patient vitals (temperature, BP, pulse) to be measured in clinic by nursing staff.");
        summary.setSafetyGuidance("Advised patient that assistant does not provide medical diagnoses or prescriptions. Instructed to visit ER if symptoms deteriorate.");

        // Determine recommended medical specialist to consult
        String recommendedDoctor = "General Physician (Internal Medicine)";
        String doctorReason = "Primary care clinical consultation to assess overall symptoms, order baseline labs, and coordinate targeted sub-specialty referral.";

        if (allPatientText.contains("hair") || allPatientText.contains("fall") || allPatientText.contains("bald") ||
            allPatientText.contains("scalp") || allPatientText.contains("dandruff") || allPatientText.contains("skin") ||
            allPatientText.contains("rash") || allPatientText.contains("acne") || allPatientText.contains("itching") ||
            allPatientText.contains("eczema")) {
            recommendedDoctor = "Dermatologist (Skin, Hair & Scalp Specialist)";
            doctorReason = "Consult a Dermatologist for specialized trichology evaluation of hair follicles, scalp health, hormonal/nutritional factors, and targeted hair loss therapy.";
        } else if (allPatientText.contains("chest") || allPatientText.contains("heart") || allPatientText.contains("palpitation") ||
                   allPatientText.contains("cardiac") || allPatientText.contains("blood pressure")) {
            recommendedDoctor = "Cardiologist (Cardiovascular Specialist)";
            doctorReason = "Consult a Cardiologist for 12-lead ECG, echocardiogram, and specialized cardiovascular clinical workup.";
        } else if (allPatientText.contains("back") || allPatientText.contains("spine") || allPatientText.contains("joint") ||
                   allPatientText.contains("bone") || allPatientText.contains("knee") || allPatientText.contains("fracture") ||
                   allPatientText.contains("sprain") || allPatientText.contains("shoulder")) {
            recommendedDoctor = "Orthopedic Specialist (Bone & Joint Care)";
            doctorReason = "Consult an Orthopedist or Spine Specialist for physical mobility assessment, joint imaging, and musculoskeletal rehabilitation.";
        } else if (allPatientText.contains("throat") || allPatientText.contains("ear") || allPatientText.contains("nose") ||
                   allPatientText.contains("sinus") || allPatientText.contains("hearing") || allPatientText.contains("tonsil")) {
            recommendedDoctor = "ENT Specialist (Otolaryngologist)";
            doctorReason = "Consult an ENT Specialist for specialized examination of the ear canals, nasal passages, and throat/pharynx.";
        } else if (allPatientText.contains("stomach") || allPatientText.contains("abdomen") || allPatientText.contains("diarrhea") ||
                   allPatientText.contains("constipation") || allPatientText.contains("acid") || allPatientText.contains("reflux") ||
                   allPatientText.contains("vomit") || allPatientText.contains("nausea")) {
            recommendedDoctor = "Gastroenterologist (Digestive Health)";
            doctorReason = "Consult a Gastroenterologist for evaluation of abdominal symptoms, digestion, and gastrointestinal tract diagnostics.";
        } else if (allPatientText.contains("cough") || allPatientText.contains("asthma") || allPatientText.contains("breath") ||
                   allPatientText.contains("lung") || allPatientText.contains("wheez")) {
            recommendedDoctor = "Pulmonologist (Respiratory Specialist)";
            doctorReason = "Consult a Pulmonologist for spirometry lung function testing and specialized respiratory management.";
        } else if (allPatientText.contains("headache") || allPatientText.contains("migraine") || allPatientText.contains("dizzy") ||
                   allPatientText.contains("numb") || allPatientText.contains("tingling") || allPatientText.contains("seizure")) {
            recommendedDoctor = "Neurologist (Brain & Nervous System)";
            doctorReason = "Consult a Neurologist for comprehensive neuro-motor examination and cranial/peripheral nerve evaluation.";
        } else if (allPatientText.contains("urine") || allPatientText.contains("urinary") || allPatientText.contains("kidney") ||
                   allPatientText.contains("bladder")) {
            recommendedDoctor = "Urologist / Nephrologist";
            doctorReason = "Consult a Urologist or Nephrologist for urinary tract urinalysis and renal function review.";
        } else if (allPatientText.contains("eye") || allPatientText.contains("vision") || allPatientText.contains("blur")) {
            recommendedDoctor = "Ophthalmologist (Eye Specialist)";
            doctorReason = "Consult an Ophthalmologist for fundoscopic eye examination, intraocular pressure testing, and visual acuity.";
        } else if (allPatientText.contains("tooth") || allPatientText.contains("teeth") || allPatientText.contains("gum")) {
            recommendedDoctor = "Dentist (Oral Health Specialist)";
            doctorReason = "Consult a Dental Practitioner for intraoral inspection, dental radiography, and tooth/gum treatment.";
        }

        summary.setRecommendedSpecialist(recommendedDoctor);
        summary.setSpecialistReason(doctorReason);

        return summary;
    }
}
