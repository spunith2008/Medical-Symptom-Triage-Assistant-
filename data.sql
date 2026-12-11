-- ==============================================================================
-- Sample Clinical Seed Data for MySQL (Including Specialist Referrals)
-- ==============================================================================

USE `medical_triage`;

-- 1. Insert Session 1: Sarah Jenkins (Respiratory -> Pulmonologist / GP)
INSERT INTO `chat_sessions` (`id`, `session_uuid`, `patient_name`, `patient_age`, `patient_gender`, `question_count`, `status`, `triage_priority`, `emergency_flag`, `created_at`, `updated_at`)
VALUES (1, 'SES-20261127-DEMO1', 'Sarah Jenkins', 34, 'Female', 3, 'QUESTIONS_COMPLETE', 'STANDARD', 0, NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR);

INSERT INTO `chat_messages` (`session_id`, `sender`, `content`, `is_question`, `question_number`, `timestamp`)
VALUES 
(1, 'AI', 'Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. How can we help you today?', 0, 0, NOW() - INTERVAL 120 MINUTE),
(1, 'PATIENT', 'Persistent dry cough and mild sore throat', 0, 0, NOW() - INTERVAL 118 MINUTE),
(1, 'AI', 'Thank you for letting us know. How long have you been experiencing these symptoms?', 1, 1, NOW() - INTERVAL 116 MINUTE),
(1, 'PATIENT', 'Started about 5 days ago.', 0, 0, NOW() - INTERVAL 114 MINUTE),
(1, 'AI', 'On a scale of 1 to 10, how severe is your discomfort?', 1, 2, NOW() - INTERVAL 112 MINUTE),
(1, 'PATIENT', 'Around 4 out of 10, mostly dry and irritating at night.', 0, 0, NOW() - INTERVAL 110 MINUTE),
(1, 'AI', 'Have you noticed any other symptoms like fever or nausea?', 1, 3, NOW() - INTERVAL 108 MINUTE),
(1, 'PATIENT', 'Slight low grade fever and feeling worn out.', 0, 0, NOW() - INTERVAL 106 MINUTE);

INSERT INTO `symptom_summaries` (`session_id`, `primary_symptoms`, `symptom_duration`, `severity_level`, `associated_symptoms`, `follow_up_answers`, `missing_information`, `safety_guidance`, `recommended_specialist`, `specialist_reason`, `suggested_priority`, `nurse_review_status`, `nurse_notes`, `reviewed_by`, `reviewed_at`, `created_at`)
VALUES 
(1, 'Persistent dry cough and mild sore throat', '5 days', '4/10 - Mild to Moderate', 'Low-grade fever (99.8 F), fatigue', 'Duration: 5 days. Severity: 4/10. Associated: Mild fever and fatigue.', 'No home COVID-19 or flu antigen test taken yet.', 'Standard rest and fluid intake. Seek urgent care if difficulty breathing develops.', 'General Physician / Pulmonologist', 'Primary care and lung examination for persistent pharyngitis and cough.', 'STANDARD', 'Pending Review', NULL, NULL, NULL, NOW() - INTERVAL 2 HOUR);


-- 2. Insert Session 2: Robert Chen (Back Pain -> Orthopedic Specialist)
INSERT INTO `chat_sessions` (`id`, `session_uuid`, `patient_name`, `patient_age`, `patient_gender`, `question_count`, `status`, `triage_priority`, `emergency_flag`, `created_at`, `updated_at`)
VALUES (2, 'SES-20261127-DEMO2', 'Robert Chen', 48, 'Male', 3, 'REVIEWED', 'URGENT', 0, NOW() - INTERVAL 4 HOUR, NOW() - INTERVAL 45 MINUTE);

INSERT INTO `chat_messages` (`session_id`, `sender`, `content`, `is_question`, `question_number`, `timestamp`)
VALUES 
(2, 'AI', 'Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. How can we help you today?', 0, 0, NOW() - INTERVAL 240 MINUTE),
(2, 'PATIENT', 'Sharp lower back pain radiating down right thigh', 0, 0, NOW() - INTERVAL 238 MINUTE),
(2, 'AI', 'When did this back pain begin?', 1, 1, NOW() - INTERVAL 235 MINUTE),
(2, 'PATIENT', 'Two days ago after lifting heavy boxes in the garage.', 0, 0, NOW() - INTERVAL 230 MINUTE),
(2, 'AI', 'On a scale of 1 to 10, how would you rate this pain?', 1, 2, NOW() - INTERVAL 225 MINUTE),
(2, 'PATIENT', '7 out of 10. It shoots down my leg when I try to bend or sit.', 0, 0, NOW() - INTERVAL 220 MINUTE),
(2, 'AI', 'Have you noticed any numbness, tingling, or bowel/bladder changes?', 1, 3, NOW() - INTERVAL 215 MINUTE),
(2, 'PATIENT', 'Some tingling along my outer right calf, no bowel or bladder issues.', 0, 0, NOW() - INTERVAL 210 MINUTE);

INSERT INTO `symptom_summaries` (`session_id`, `primary_symptoms`, `symptom_duration`, `severity_level`, `associated_symptoms`, `follow_up_answers`, `missing_information`, `safety_guidance`, `recommended_specialist`, `specialist_reason`, `suggested_priority`, `nurse_review_status`, `nurse_notes`, `reviewed_by`, `reviewed_at`, `created_at`)
VALUES 
(2, 'Sharp lower back pain radiating down right thigh', '2 days after lifting heavy garage boxes', '7/10 - Severe with movement', 'Mild numbness and tingling along outer right calf', 'Onset: 2 days ago lifting. Severity: 7/10. Radicular pain down right leg. Denies saddle anesthesia.', 'Straight leg raise test and reflexes required during doctor exam.', 'Advised to avoid bending or lifting. Instructed to notify clinic immediately if saddle numbness occurs.', 'Orthopedic Specialist (Spine Care)', 'Specialized evaluation for lumbar disc radiculopathy and spinal nerve compression.', 'URGENT', 'Reviewed', 'Evaluated by Nurse Triage. Scheduled for expedited exam with Dr. Rodriguez. Possible L5-S1 radiculopathy. Ice applied in clinic.', 'Nurse Miller, RN', NOW() - INTERVAL 45 MINUTE, NOW() - INTERVAL 4 HOUR);


-- 3. Insert Session 3: Priya Sharma (Hair Fall -> Dermatologist)
INSERT INTO `chat_sessions` (`id`, `session_uuid`, `patient_name`, `patient_age`, `patient_gender`, `question_count`, `status`, `triage_priority`, `emergency_flag`, `created_at`, `updated_at`)
VALUES (3, 'SES-20261127-DEMO4', 'Priya Sharma', 27, 'Female', 3, 'QUESTIONS_COMPLETE', 'NON_URGENT', 0, NOW() - INTERVAL 3 HOUR, NOW() - INTERVAL 3 HOUR);

INSERT INTO `chat_messages` (`session_id`, `sender`, `content`, `is_question`, `question_number`, `timestamp`)
VALUES 
(3, 'AI', 'Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. How can we help you today?', 0, 0, NOW() - INTERVAL 180 MINUTE),
(3, 'PATIENT', 'Excessive hair fall, widening partition line, and itchy flaking scalp', 0, 0, NOW() - INTERVAL 178 MINUTE),
(3, 'AI', 'Thank you for explaining. Approximately how long have you been experiencing this hair fall and scalp itching?', 1, 1, NOW() - INTERVAL 175 MINUTE),
(3, 'PATIENT', 'For about 3 months now, clumps in the shower drain.', 0, 0, NOW() - INTERVAL 170 MINUTE),
(3, 'AI', 'On a scale of 1 to 10, how distressing or severe is the condition?', 1, 2, NOW() - INTERVAL 165 MINUTE),
(3, 'PATIENT', 'Around 6 out of 10. Noticeable thinning and itchy scalp.', 0, 0, NOW() - INTERVAL 160 MINUTE),
(3, 'AI', 'Have you noticed any other symptoms like fatigue, brittle nails, or recent illness?', 1, 3, NOW() - INTERVAL 155 MINUTE),
(3, 'PATIENT', 'Some white dandruff flakes and mild tiredness, nails are okay.', 0, 0, NOW() - INTERVAL 150 MINUTE);

INSERT INTO `symptom_summaries` (`session_id`, `primary_symptoms`, `symptom_duration`, `severity_level`, `associated_symptoms`, `follow_up_answers`, `missing_information`, `safety_guidance`, `recommended_specialist`, `specialist_reason`, `suggested_priority`, `nurse_review_status`, `nurse_notes`, `reviewed_by`, `reviewed_at`, `created_at`)
VALUES 
(3, 'Excessive hair fall, widening partition line, and itchy flaking scalp', 'Past 3 months', '6/10 - Distressing hair thinning', 'Scalp itching, dandruff flakes, mild seborrhea', 'Duration: 3 months. Severity: 6/10. Associated: Scalp flaking and itching.', 'Ferritin, serum iron, thyroid TSH, and vitamin D levels recommended.', 'Avoid harsh heat styling or chemical treatments before dermatological exam.', 'Dermatologist (Skin, Hair & Scalp Specialist)', 'Consult a Dermatologist for specialized trichoscopy, scalp microscopy, hormonal/nutritional deficiency screening, and medical hair restoration therapy.', 'NON_URGENT', 'Pending Review', NULL, NULL, NULL, NOW() - INTERVAL 3 HOUR);


-- 4. Insert Session 4: Marcus Vance (Chest Pain -> Emergency / Cardiologist)
INSERT INTO `chat_sessions` (`id`, `session_uuid`, `patient_name`, `patient_age`, `patient_gender`, `question_count`, `status`, `triage_priority`, `emergency_flag`, `created_at`, `updated_at`)
VALUES (4, 'SES-20261127-DEMO3', 'Marcus Vance', 62, 'Male', 1, 'EMERGENCY_TRIGGERED', 'EMERGENCY', 1, NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 20 MINUTE);

INSERT INTO `chat_messages` (`session_id`, `sender`, `content`, `is_question`, `question_number`, `timestamp`)
VALUES 
(4, 'AI', 'Hello! I am the HopeCare Clinic Pre-Visit Intake Assistant. How can we help you today?', 0, 0, NOW() - INTERVAL 60 MINUTE),
(4, 'PATIENT', 'Crushing central chest tightness radiating to left jaw with cold sweats', 0, 0, NOW() - INTERVAL 58 MINUTE),
(4, 'AI', 'CRITICAL EMERGENCY ALERT: Chest pain radiating to your jaw is a potential life-threatening emergency. Automated intake stopped. Call 911 immediately.', 0, 0, NOW() - INTERVAL 57 MINUTE);

INSERT INTO `symptom_summaries` (`session_id`, `primary_symptoms`, `symptom_duration`, `severity_level`, `associated_symptoms`, `follow_up_answers`, `missing_information`, `safety_guidance`, `recommended_specialist`, `specialist_reason`, `suggested_priority`, `nurse_review_status`, `nurse_notes`, `reviewed_by`, `reviewed_at`, `created_at`)
VALUES 
(4, 'Crushing central chest tightness radiating to left jaw with cold sweats', 'Onset 30 minutes ago', '9/10 - Extreme pressure', 'Diaphoresis, lightheadedness, nausea', 'Emergency protocol triggered on initial symptom statement.', 'Stat 12-lead ECG and troponin markers needed. EMS dispatched.', 'RED FLAG EMERGENCY: Life-threatening acute coronary syndrome suspected. 911 EMS dispatched immediately. Routine intake halted.', 'Emergency Department Physician / Cardiologist', 'Immediate emergency department resuscitation, 12-lead ECG, troponin biomarkers, and acute coronary intervention.', 'EMERGENCY', 'Reviewed', 'CRITICAL: Patient diverted to Emergency Department via EMS Code STEMI protocol. Attending notified.', 'Nurse Davis, BSN', NOW() - INTERVAL 20 MINUTE, NOW() - INTERVAL 1 HOUR);
