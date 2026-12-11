package com.clinic.triage.config;

import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.entity.SymptomSummary;
import com.clinic.triage.model.enums.SenderType;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;
import com.clinic.triage.repository.ChatMessageRepository;
import com.clinic.triage.repository.ChatSessionRepository;
import com.clinic.triage.repository.SymptomSummaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * Initializes realistic sample clinical records on startup if database is empty.
 * Ensures the college project demonstration shows a rich nurse dashboard immediately.
 */
@Configuration
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final SymptomSummaryRepository summaryRepository;

    public DataInitializer(ChatSessionRepository sessionRepository,
                           ChatMessageRepository messageRepository,
                           SymptomSummaryRepository summaryRepository) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.summaryRepository = summaryRepository;
    }

    @Override
    public void run(String... args) {
        try {
            if (sessionRepository.count() > 0) {
                log.info("[DataInitializer] Database already contains {} records. Skipping seed.", sessionRepository.count());
                return;
            }

            log.info("[DataInitializer] Seeding demonstration clinical triage sessions...");

            // 1. Session 1: Sarah Jenkins - Pending Review (Respiratory)
            createSession(
                    "SES-20261127-DEMO1",
                    "Sarah Jenkins", 34, "Female",
                    3, SessionStatus.QUESTIONS_COMPLETE, TriagePriority.STANDARD, false,
                    "Persistent dry cough and mild sore throat",
                    "5 days",
                    "4/10 - Mild to Moderate",
                    "Low-grade fever (99.8 F), fatigue",
                    "Q1: How long? A: Started 5 days ago.\nQ2: Severity? A: Around 4/10, bothersome at night.\nQ3: Other symptoms? A: Just slight warmth and feeling tired.",
                    "No home COVID or influenza antigen test performed yet.",
                    "Advised rest, hydration, and instructed to visit urgent care if breathing changes.",
                    "General Physician / Pulmonologist",
                    "Primary care and respiratory workup to evaluate lingering pharyngitis/bronchitis and check chest auscultation.",
                    "Pending Review", null, null, null,
                    LocalDateTime.now().minusHours(2)
            );

            // 2. Session 2: Robert Chen - Reviewed (Musculoskeletal)
            createSession(
                    "SES-20261127-DEMO2",
                    "Robert Chen", 48, "Male",
                    3, SessionStatus.REVIEWED, TriagePriority.URGENT, false,
                    "Sharp lower back pain radiating down right thigh",
                    "2 days after lifting heavy garage boxes",
                    "7/10 - Severe with movement",
                    "Mild numbness along outer right calf",
                    "Q1: When did it begin? A: Two days ago while moving furniture.\nQ2: Severity? A: 7 out of 10, worse when sitting or bending.\nQ3: Any weakness? A: Some tingling down the right leg, no bowel/bladder changes.",
                    "Deep tendon reflexes and straight leg raise test needed on clinical exam.",
                    "Instructed to avoid heavy lifting or prolonged sitting. Urged to report immediately if urinary incontinence develops.",
                    "Orthopedic Specialist (Spine Care)",
                    "Specialized musculoskeletal and spine evaluation for suspected L5-S1 lumbar disc radiculopathy.",
                    "Reviewed", "Evaluated by Nurse Triage. Scheduled for expedited exam with Dr. Rodriguez. Possible L5-S1 radiculopathy. Ice applied in clinic.",
                    "Nurse Miller, RN", LocalDateTime.now().minusMinutes(45),
                    LocalDateTime.now().minusHours(4)
            );

            // 3. Session 3: Priya Sharma - Hair Fall (Dermatologist Example)
            createSession(
                    "SES-20261127-DEMO4",
                    "Priya Sharma", 27, "Female",
                    3, SessionStatus.QUESTIONS_COMPLETE, TriagePriority.NON_URGENT, false,
                    "Excessive hair fall, widening partition line, and itchy flaking scalp",
                    "Past 3 months",
                    "6/10 - Distressing hair thinning",
                    "Scalp itching, dandruff flakes, mild seborrhea",
                    "Q1: How long? A: 3 months, noticed hair bunches in shower drain.\nQ2: Severity? A: 6/10, scalp feels tight and itchy.\nQ3: Associated? A: Lots of flaking and white dandruff on hairbrush.",
                    "Ferritin, thyroid TSH, and vitamin D levels recommended during consultation.",
                    "Advised gentle hair handling, avoiding harsh chemical treatments until clinical evaluation.",
                    "Dermatologist (Skin, Hair & Scalp Specialist)",
                    "Consult a Dermatologist for specialized trichoscopy, scalp microscopy, hormonal/nutritional deficiency screening, and medical hair restoration therapy.",
                    "Pending Review", null, null, null,
                    LocalDateTime.now().minusHours(3)
            );

            // 4. Session 4: Marcus Vance - Emergency Triggered
            createSession(
                    "SES-20261127-DEMO3",
                    "Marcus Vance", 62, "Male",
                    1, SessionStatus.EMERGENCY_TRIGGERED, TriagePriority.EMERGENCY, true,
                    "Crushing central chest tightness radiating to left jaw with cold sweats",
                    "Onset 30 minutes ago",
                    "9/10 - Extreme pressure",
                    "Diaphoresis, lightheadedness, nausea",
                    "Emergency protocol triggered on initial symptom statement.",
                    "ECG, Troponin I/T stat required. Patient transferred via EMS.",
                    "RED FLAG EMERGENCY: Life-threatening acute coronary syndrome suspected. 911 EMS dispatched immediately. Triage halted.",
                    "Emergency Department Physician / Cardiologist",
                    "Immediate emergency department resuscitation, 12-lead ECG, troponin biomarkers, and acute coronary intervention.",
                    "Reviewed", "CRITICAL: Patient diverted to Emergency Department via EMS Code STEMI protocol. Family notified.",
                    "Nurse Davis, BSN", LocalDateTime.now().minusMinutes(20),
                    LocalDateTime.now().minusHours(1)
            );

            log.info("[DataInitializer] Successfully seeded realistic clinical triage demonstration records.");

        } catch (Exception e) {
            log.warn("[DataInitializer] Sample data initialization deferred: {}", e.getMessage());
        }
    }

    private void createSession(
            String uuid, String patientName, Integer age, String gender,
            int questionCount, SessionStatus status, TriagePriority priority, boolean emergency,
            String primarySymptoms, String duration, String severity, String associated,
            String followUpAnswers, String missingInfo, String safetyGuidance,
            String recommendedSpecialist, String specialistReason,
            String reviewStatus, String nurseNotes, String reviewedBy, LocalDateTime reviewedAt,
            LocalDateTime createdAt
    ) {
        ChatSession session = new ChatSession();
        session.setSessionUuid(uuid);
        session.setPatientName(patientName);
        session.setPatientAge(age);
        session.setPatientGender(gender);
        session.setQuestionCount(questionCount);
        session.setStatus(status);
        session.setTriagePriority(priority);
        session.setEmergencyFlag(emergency);
        session.setCreatedAt(createdAt);
        session.setUpdatedAt(createdAt);

        ChatSession savedSession = sessionRepository.save(session);

        // Add sample messages
        ChatMessage m1 = new ChatMessage(SenderType.AI, "Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. How can we help you today?");
        m1.setSession(savedSession);
        m1.setTimestamp(createdAt.minusMinutes(10));
        messageRepository.save(m1);

        ChatMessage m2 = new ChatMessage(SenderType.PATIENT, primarySymptoms);
        m2.setSession(savedSession);
        m2.setTimestamp(createdAt.minusMinutes(8));
        messageRepository.save(m2);

        if (emergency) {
            ChatMessage m3 = new ChatMessage(SenderType.AI, "CRITICAL EMERGENCY ALERT: Chest pain radiating to your jaw is a potential life-threatening emergency. Automated intake stopped. Call 911 immediately.");
            m3.setSession(savedSession);
            m3.setTimestamp(createdAt.minusMinutes(7));
            messageRepository.save(m3);
        } else {
            ChatMessage m3 = new ChatMessage(SenderType.AI, "Thank you for explaining. How long have you been experiencing these symptoms?", true, 1);
            m3.setSession(savedSession);
            m3.setTimestamp(createdAt.minusMinutes(6));
            messageRepository.save(m3);

            ChatMessage m4 = new ChatMessage(SenderType.PATIENT, duration);
            m4.setSession(savedSession);
            m4.setTimestamp(createdAt.minusMinutes(5));
            messageRepository.save(m4);

            ChatMessage m5 = new ChatMessage(SenderType.AI, "On a scale of 1 to 10, how would you rate the severity?", true, 2);
            m5.setSession(savedSession);
            m5.setTimestamp(createdAt.minusMinutes(4));
            messageRepository.save(m5);

            ChatMessage m6 = new ChatMessage(SenderType.PATIENT, severity);
            m6.setSession(savedSession);
            m6.setTimestamp(createdAt.minusMinutes(3));
            messageRepository.save(m6);
        }

        // Summary
        SymptomSummary summary = new SymptomSummary();
        summary.setSession(savedSession);
        summary.setPrimarySymptoms(primarySymptoms);
        summary.setSymptomDuration(duration);
        summary.setSeverityLevel(severity);
        summary.setAssociatedSymptoms(associated);
        summary.setFollowUpAnswers(followUpAnswers);
        summary.setMissingInformation(missingInfo);
        summary.setSafetyGuidance(safetyGuidance);
        summary.setRecommendedSpecialist(recommendedSpecialist);
        summary.setSpecialistReason(specialistReason);
        summary.setSuggestedPriority(priority);
        summary.setNurseReviewStatus(reviewStatus);
        summary.setNurseNotes(nurseNotes);
        summary.setReviewedBy(reviewedBy);
        summary.setReviewedAt(reviewedAt);
        summary.setCreatedAt(createdAt);

        summaryRepository.save(summary);
    }
}
