-- Migration: Add automation_rules table
-- Description: Creates table for automation rules management

CREATE TABLE IF NOT EXISTS `automation_rules` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `entity_type` ENUM('LEAD', 'DEAL', 'CONTACT', 'TICKET', 'TASK', 'PAYMENT') NOT NULL,
    `trigger_type` ENUM(
        'ON_CREATE',
        'ON_UPDATE',
        'ON_STATUS_CHANGE',
        'ON_FIELD_CHANGE',
        'SCHEDULED',
        'ON_CONDITION_MET',
        'ON_SLA_BREACH',
        'ON_DEADLINE_APPROACHING'
    ) NOT NULL,
    `trigger_conditions` JSON NOT NULL,
    `actions` JSON NOT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `priority` INT DEFAULT 0,
    `created_by` BIGINT UNSIGNED,
    `execution_count` BIGINT UNSIGNED DEFAULT 0,
    `last_executed_at` TIMESTAMP NULL,
    `next_execution_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_automation_rules_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_automation_rules_entity` (`entity_type`),
    INDEX `idx_automation_rules_trigger` (`trigger_type`),
    INDEX `idx_automation_rules_active` (`is_active`),
    INDEX `idx_automation_rules_priority` (`priority`),
    INDEX `idx_automation_rules_next_execution` (`next_execution_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

