-- ==============================================================================
-- The Interactive Medical Symptom Triage Assistant
-- MySQL Database DDL Schema
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS `medical_triage` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `medical_triage`;

-- 1. Table: chat_sessions
DROP TABLE IF EXISTS `symptom_summaries`;
DROP TABLE IF EXISTS `chat_messages`;
DROP TABLE IF EXISTS `chat_sessions`;

CREATE TABLE `chat_sessions` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `session_uuid` VARCHAR(64) NOT NULL UNIQUE,
    `patient_name` VARCHAR(100) DEFAULT 'Anonymous Patient',
    `patient_age` INT NULL,
    `patient_gender` VARCHAR(30) NULL,
    `question_count` INT NOT NULL DEFAULT 0,
    `status` VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    `triage_priority` VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
    `emergency_flag` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_session_uuid` (`session_uuid`),
    INDEX `idx_session_status` (`status`),
    INDEX `idx_triage_priority` (`triage_priority`),
    INDEX `idx_emergency_flag` (`emergency_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Table: chat_messages
CREATE TABLE `chat_messages` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `session_id` BIGINT NOT NULL,
    `sender` VARCHAR(20) NOT NULL,
    `content` TEXT NOT NULL,
    `is_question` BOOLEAN NOT NULL DEFAULT FALSE,
    `question_number` INT DEFAULT 0,
    `timestamp` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_messages_session` FOREIGN KEY (`session_id`) REFERENCES `chat_sessions` (`id`) ON DELETE CASCADE,
    INDEX `idx_msg_session_time` (`session_id`, `timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Table: symptom_summaries
CREATE TABLE `symptom_summaries` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `session_id` BIGINT NOT NULL UNIQUE,
    `primary_symptoms` TEXT,
    `symptom_duration` VARCHAR(120),
    `severity_level` VARCHAR(80),
    `associated_symptoms` TEXT,
    `follow_up_answers` TEXT,
    `missing_information` TEXT,
    `safety_guidance` TEXT,
    `recommended_specialist` VARCHAR(100),
    `specialist_reason` TEXT,
    `suggested_priority` VARCHAR(20) DEFAULT 'STANDARD',
    `nurse_review_status` VARCHAR(30) NOT NULL DEFAULT 'Pending Review',
    `nurse_notes` TEXT,
    `reviewed_by` VARCHAR(100),
    `reviewed_at` DATETIME NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_summaries_session` FOREIGN KEY (`session_id`) REFERENCES `chat_sessions` (`id`) ON DELETE CASCADE,
    INDEX `idx_nurse_review_status` (`nurse_review_status`),
    INDEX `idx_suggested_priority` (`suggested_priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
