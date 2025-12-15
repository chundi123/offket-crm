-- ============================================================================
-- Offket CRM Production Database Schema - MySQL 8+
-- ============================================================================
-- This script creates a complete production-ready database schema
-- with proper primary keys, foreign keys, indexes, and constraints
-- ============================================================================

SET FOREIGN_KEY_CHECKS = 0;
SET SQL_MODE = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ============================================================================
-- CORE USER & PERMISSION TABLES
-- ============================================================================

-- Table: roles
CREATE TABLE IF NOT EXISTS `roles` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `is_system` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_roles_name` (`name`),
    INDEX `idx_roles_created_by` (`created_by`),
    INDEX `idx_roles_system` (`is_system`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: permissions
CREATE TABLE IF NOT EXISTS `permissions` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `resource` VARCHAR(100) NOT NULL,
    `action` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permissions_name` (`name`),
    UNIQUE KEY `uk_permissions_resource_action` (`resource`, `action`),
    INDEX `idx_permissions_resource` (`resource`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: role_permissions
CREATE TABLE IF NOT EXISTS `role_permissions` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `role_id` BIGINT UNSIGNED NOT NULL,
    `permission_id` BIGINT UNSIGNED NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    CONSTRAINT `fk_role_permissions_role` FOREIGN KEY (`role_id`) 
        REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_role_permissions_permission` FOREIGN KEY (`permission_id`) 
        REFERENCES `permissions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_role_permissions_role` (`role_id`),
    INDEX `idx_role_permissions_permission` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: users
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(100) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(100),
    `last_name` VARCHAR(100),
    `phone` VARCHAR(20),
    `avatar_url` VARCHAR(500),
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `email_verified` BOOLEAN NOT NULL DEFAULT FALSE,
    `last_login_at` TIMESTAMP NULL,
    `password_changed_at` TIMESTAMP NULL,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `language_id` BIGINT UNSIGNED,
    `timezone` VARCHAR(50) DEFAULT 'UTC',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_username` (`username`),
    UNIQUE KEY `uk_users_email` (`email`),
    INDEX `idx_users_org` (`organization_id`),
    INDEX `idx_users_team` (`team_id`),
    INDEX `idx_users_language` (`language_id`),
    INDEX `idx_users_active` (`active`),
    INDEX `idx_users_email_verified` (`email_verified`),
    INDEX `idx_users_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: user_roles
CREATE TABLE IF NOT EXISTS `user_roles` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `role_id` BIGINT UNSIGNED NOT NULL,
    `assigned_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `assigned_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) 
        REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_user_roles_user` (`user_id`),
    INDEX `idx_user_roles_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- LEAD MANAGEMENT TABLES
-- ============================================================================

-- Table: lead_sources
CREATE TABLE IF NOT EXISTS `lead_sources` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `sort_order` INT DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lead_sources_code` (`code`),
    UNIQUE KEY `uk_lead_sources_name` (`name`),
    INDEX `idx_lead_sources_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: lead_status
CREATE TABLE IF NOT EXISTS `lead_status` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `color` VARCHAR(7),
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `sort_order` INT DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lead_status_code` (`code`),
    UNIQUE KEY `uk_lead_status_name` (`name`),
    INDEX `idx_lead_status_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: leads
CREATE TABLE IF NOT EXISTS `leads` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(100),
    `last_name` VARCHAR(100),
    `email` VARCHAR(255),
    `phone` VARCHAR(20),
    `company` VARCHAR(255),
    `job_title` VARCHAR(100),
    `website` VARCHAR(500),
    `industry` VARCHAR(100),
    `source_id` BIGINT UNSIGNED,
    `status_id` BIGINT UNSIGNED,
    `amount_estimate` DECIMAL(19,2),
    `currency` VARCHAR(3) DEFAULT 'USD',
    `description` TEXT,
    `notes` TEXT,
    `assigned_to_id` BIGINT UNSIGNED,
    `contact_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `converted_at` TIMESTAMP NULL,
    `converted_to_deal_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_leads_source` FOREIGN KEY (`source_id`) 
        REFERENCES `lead_sources` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_leads_status` FOREIGN KEY (`status_id`) 
        REFERENCES `lead_status` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_leads_assigned_to` FOREIGN KEY (`assigned_to_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_leads_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_leads_source` (`source_id`),
    INDEX `idx_leads_status` (`status_id`),
    INDEX `idx_leads_assigned_to` (`assigned_to_id`),
    INDEX `idx_leads_contact` (`contact_id`),
    INDEX `idx_leads_org` (`organization_id`),
    INDEX `idx_leads_team` (`team_id`),
    INDEX `idx_leads_email` (`email`),
    INDEX `idx_leads_phone` (`phone`),
    INDEX `idx_leads_created_by` (`created_by`),
    INDEX `idx_leads_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- CONTACT MANAGEMENT TABLES
-- ============================================================================

-- Table: contacts
CREATE TABLE IF NOT EXISTS `contacts` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(100),
    `last_name` VARCHAR(100),
    `email` VARCHAR(255),
    `phone` VARCHAR(20),
    `mobile` VARCHAR(20),
    `address` TEXT,
    `city` VARCHAR(100),
    `state` VARCHAR(100),
    `postal_code` VARCHAR(20),
    `country` VARCHAR(100),
    `company` VARCHAR(255),
    `job_title` VARCHAR(100),
    `website` VARCHAR(500),
    `industry` VARCHAR(100),
    `notes` TEXT,
    `status` ENUM('ACTIVE', 'INACTIVE', 'ARCHIVED') DEFAULT 'ACTIVE',
    `owner_id` BIGINT UNSIGNED,
    `lead_id` BIGINT UNSIGNED,
    `deal_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contacts_email` (`email`),
    CONSTRAINT `fk_contacts_owner` FOREIGN KEY (`owner_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_contacts_lead` FOREIGN KEY (`lead_id`) 
        REFERENCES `leads` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_contacts_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_contacts_owner` (`owner_id`),
    INDEX `idx_contacts_lead` (`lead_id`),
    INDEX `idx_contacts_deal` (`deal_id`),
    INDEX `idx_contacts_org` (`organization_id`),
    INDEX `idx_contacts_team` (`team_id`),
    INDEX `idx_contacts_email` (`email`),
    INDEX `idx_contacts_phone` (`phone`),
    INDEX `idx_contacts_status` (`status`),
    INDEX `idx_contacts_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DEAL MANAGEMENT TABLES
-- ============================================================================

-- Table: deal_stages
CREATE TABLE IF NOT EXISTS `deal_stages` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `probability` DECIMAL(5,2) DEFAULT 0.00,
    `color` VARCHAR(7),
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `sort_order` INT DEFAULT 0,
    `is_closed_won` BOOLEAN DEFAULT FALSE,
    `is_closed_lost` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_deal_stages_code` (`code`),
    UNIQUE KEY `uk_deal_stages_name` (`name`),
    INDEX `idx_deal_stages_active` (`is_active`),
    INDEX `idx_deal_stages_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: deals
CREATE TABLE IF NOT EXISTS `deals` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `amount` DECIMAL(19,2),
    `currency` VARCHAR(3) DEFAULT 'USD',
    `stage_id` BIGINT UNSIGNED,
    `pipeline_stage_id` BIGINT UNSIGNED,
    `probability` DECIMAL(5,2),
    `expected_close_date` DATE,
    `actual_close_date` DATE,
    `description` TEXT,
    `notes` TEXT,
    `owner_id` BIGINT UNSIGNED NOT NULL,
    `lead_id` BIGINT UNSIGNED,
    `contact_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `visibility` ENUM('PRIVATE', 'TEAM', 'PUBLIC') DEFAULT 'PRIVATE',
    `shared_with` JSON,
    `won_at` TIMESTAMP NULL,
    `lost_at` TIMESTAMP NULL,
    `lost_reason` TEXT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_deals_stage` FOREIGN KEY (`stage_id`) 
        REFERENCES `deal_stages` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_deals_owner` FOREIGN KEY (`owner_id`) 
        REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_deals_lead` FOREIGN KEY (`lead_id`) 
        REFERENCES `leads` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_deals_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_deals_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_deals_stage` (`stage_id`),
    INDEX `idx_deals_owner` (`owner_id`),
    INDEX `idx_deals_lead` (`lead_id`),
    INDEX `idx_deals_contact` (`contact_id`),
    INDEX `idx_deals_org` (`organization_id`),
    INDEX `idx_deals_team` (`team_id`),
    INDEX `idx_deals_created_by` (`created_by`),
    INDEX `idx_deals_expected_close` (`expected_close_date`),
    INDEX `idx_deals_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TICKET MANAGEMENT TABLES
-- ============================================================================

-- Table: ticket_status
CREATE TABLE IF NOT EXISTS `ticket_status` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `color` VARCHAR(7),
    `is_closed` BOOLEAN NOT NULL DEFAULT FALSE,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `sort_order` INT DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket_status_code` (`code`),
    UNIQUE KEY `uk_ticket_status_name` (`name`),
    INDEX `idx_ticket_status_active` (`is_active`),
    INDEX `idx_ticket_status_closed` (`is_closed`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: ticket_priority
CREATE TABLE IF NOT EXISTS `ticket_priority` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `color` VARCHAR(7),
    `level` INT NOT NULL DEFAULT 0,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `sort_order` INT DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket_priority_code` (`code`),
    UNIQUE KEY `uk_ticket_priority_name` (`name`),
    INDEX `idx_ticket_priority_active` (`is_active`),
    INDEX `idx_ticket_priority_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: tickets
CREATE TABLE IF NOT EXISTS `tickets` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ticket_number` VARCHAR(50) NOT NULL,
    `subject` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `status_id` BIGINT UNSIGNED,
    `priority_id` BIGINT UNSIGNED,
    `customer_id` BIGINT UNSIGNED,
    `contact_id` BIGINT UNSIGNED,
    `assigned_to_id` BIGINT UNSIGNED NOT NULL,
    `queue_id` BIGINT UNSIGNED,
    `due_date` TIMESTAMP NULL,
    `sla_deadline` TIMESTAMP NULL,
    `sla_state` ENUM('ACTIVE', 'BREACHED', 'RESOLVED') DEFAULT 'ACTIVE',
    `first_response_at` TIMESTAMP NULL,
    `resolved_at` TIMESTAMP NULL,
    `closed_at` TIMESTAMP NULL,
    `deal_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `visibility` ENUM('PRIVATE', 'TEAM', 'PUBLIC') DEFAULT 'PRIVATE',
    `shared_with` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tickets_number` (`ticket_number`),
    CONSTRAINT `fk_tickets_status` FOREIGN KEY (`status_id`) 
        REFERENCES `ticket_status` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_priority` FOREIGN KEY (`priority_id`) 
        REFERENCES `ticket_priority` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_customer` FOREIGN KEY (`customer_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_assigned_to` FOREIGN KEY (`assigned_to_id`) 
        REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_deal` FOREIGN KEY (`deal_id`) 
        REFERENCES `deals` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tickets_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_tickets_status` (`status_id`),
    INDEX `idx_tickets_priority` (`priority_id`),
    INDEX `idx_tickets_customer` (`customer_id`),
    INDEX `idx_tickets_assigned_to` (`assigned_to_id`),
    INDEX `idx_tickets_org` (`organization_id`),
    INDEX `idx_tickets_team` (`team_id`),
    INDEX `idx_tickets_deal` (`deal_id`),
    INDEX `idx_tickets_due_date` (`due_date`),
    INDEX `idx_tickets_sla_deadline` (`sla_deadline`),
    INDEX `idx_tickets_created_by` (`created_by`),
    INDEX `idx_tickets_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TASK MANAGEMENT TABLES
-- ============================================================================

-- Table: tasks
CREATE TABLE IF NOT EXISTS `tasks` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `status` ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    `priority` ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM',
    `due_date` TIMESTAMP NULL,
    `completed_at` TIMESTAMP NULL,
    `assigned_to_id` BIGINT UNSIGNED NOT NULL,
    `owner_id` BIGINT UNSIGNED,
    `related_entity_type` ENUM('LEAD', 'DEAL', 'CONTACT', 'TICKET', 'TASK') NULL,
    `related_entity_id` BIGINT UNSIGNED NULL,
    `organization_id` BIGINT UNSIGNED,
    `team_id` BIGINT UNSIGNED,
    `visibility` ENUM('PRIVATE', 'TEAM', 'PUBLIC') DEFAULT 'PRIVATE',
    `shared_with` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_tasks_assigned_to` FOREIGN KEY (`assigned_to_id`) 
        REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_tasks_owner` FOREIGN KEY (`owner_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_tasks_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_tasks_assigned_to` (`assigned_to_id`),
    INDEX `idx_tasks_owner` (`owner_id`),
    INDEX `idx_tasks_status` (`status`),
    INDEX `idx_tasks_priority` (`priority`),
    INDEX `idx_tasks_due_date` (`due_date`),
    INDEX `idx_tasks_related_entity` (`related_entity_type`, `related_entity_id`),
    INDEX `idx_tasks_org` (`organization_id`),
    INDEX `idx_tasks_team` (`team_id`),
    INDEX `idx_tasks_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NOTIFICATION TABLES
-- ============================================================================

-- Table: notifications
CREATE TABLE IF NOT EXISTS `notifications` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `message` TEXT NOT NULL,
    `type` ENUM('INFO', 'SUCCESS', 'WARNING', 'ERROR', 'SYSTEM') DEFAULT 'INFO',
    `status` ENUM('UNREAD', 'READ', 'ARCHIVED') DEFAULT 'UNREAD',
    `reference_type` VARCHAR(50),
    `reference_id` BIGINT UNSIGNED,
    `created_for_id` BIGINT UNSIGNED,
    `read_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `created_by` BIGINT UNSIGNED,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_notifications_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_notifications_created_for` FOREIGN KEY (`created_for_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_notifications_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_notifications_user` (`user_id`),
    INDEX `idx_notifications_status` (`status`),
    INDEX `idx_notifications_type` (`type`),
    INDEX `idx_notifications_reference` (`reference_type`, `reference_id`),
    INDEX `idx_notifications_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- REPORTING TABLES
-- ============================================================================

-- Table: reports
CREATE TABLE IF NOT EXISTS `reports` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `type` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `filters` JSON,
    `config` JSON,
    `generated_by` BIGINT UNSIGNED,
    `generated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `file_path` VARCHAR(500),
    `file_size` BIGINT UNSIGNED,
    `status` ENUM('PENDING', 'GENERATING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_reports_generated_by` FOREIGN KEY (`generated_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_reports_type` (`type`),
    INDEX `idx_reports_generated_by` (`generated_by`),
    INDEX `idx_reports_status` (`status`),
    INDEX `idx_reports_generated_at` (`generated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- ACTIVITY & TIMELINE TABLES
-- ============================================================================

-- Table: activity_timeline
CREATE TABLE IF NOT EXISTS `activity_timeline` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `entity_type` ENUM('LEAD', 'DEAL', 'CONTACT', 'TICKET', 'TASK', 'USER') NOT NULL,
    `entity_id` BIGINT UNSIGNED NOT NULL,
    `action` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `old_value` TEXT,
    `new_value` TEXT,
    `user_id` BIGINT UNSIGNED,
    `ip_address` VARCHAR(45),
    `user_agent` TEXT,
    `metadata` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_activity_timeline_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_activity_entity` (`entity_type`, `entity_id`),
    INDEX `idx_activity_user` (`user_id`),
    INDEX `idx_activity_action` (`action`),
    INDEX `idx_activity_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- AUDIT LOG TABLES
-- ============================================================================

-- Table: audit_logs
CREATE TABLE IF NOT EXISTS `audit_logs` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED,
    `username` VARCHAR(100),
    `action` VARCHAR(100) NOT NULL,
    `entity_type` VARCHAR(100) NOT NULL,
    `entity_id` BIGINT UNSIGNED,
    `old_value` TEXT,
    `new_value` TEXT,
    `ip_address` VARCHAR(45),
    `user_agent` TEXT,
    `session_id` VARCHAR(255),
    `timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_audit_logs_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_audit_user` (`user_id`),
    INDEX `idx_audit_entity` (`entity_type`, `entity_id`),
    INDEX `idx_audit_action` (`action`),
    INDEX `idx_audit_timestamp` (`timestamp`),
    INDEX `idx_audit_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- AI & PREDICTIONS TABLES
-- ============================================================================

-- Table: ai_predictions
CREATE TABLE IF NOT EXISTS `ai_predictions` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `entity_type` ENUM('LEAD', 'DEAL', 'TICKET') NOT NULL,
    `entity_id` BIGINT UNSIGNED NOT NULL,
    `prediction_type` VARCHAR(100) NOT NULL,
    `prediction_value` DECIMAL(10,4),
    `confidence_score` DECIMAL(5,2),
    `model_version` VARCHAR(50),
    `input_features` JSON,
    `prediction_details` JSON,
    `status` ENUM('ACTIVE', 'ARCHIVED', 'INVALID') DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ai_predictions_entity` (`entity_type`, `entity_id`, `prediction_type`),
    INDEX `idx_ai_predictions_entity` (`entity_type`, `entity_id`),
    INDEX `idx_ai_predictions_type` (`prediction_type`),
    INDEX `idx_ai_predictions_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- PAYMENT & SUBSCRIPTION TABLES
-- ============================================================================

-- Table: subscriptions
CREATE TABLE IF NOT EXISTS `subscriptions` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `plan_name` VARCHAR(100) NOT NULL,
    `plan_code` VARCHAR(50) NOT NULL,
    `status` ENUM('ACTIVE', 'CANCELLED', 'EXPIRED', 'TRIAL', 'SUSPENDED') NOT NULL,
    `billing_cycle` ENUM('MONTHLY', 'QUARTERLY', 'YEARLY') NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `currency` VARCHAR(3) DEFAULT 'USD',
    `start_date` DATE NOT NULL,
    `end_date` DATE,
    `trial_end_date` DATE,
    `cancelled_at` TIMESTAMP NULL,
    `cancel_reason` TEXT,
    `features` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_subscriptions_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_subscriptions_user` (`user_id`),
    INDEX `idx_subscriptions_org` (`organization_id`),
    INDEX `idx_subscriptions_status` (`status`),
    INDEX `idx_subscriptions_end_date` (`end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: invoices
CREATE TABLE IF NOT EXISTS `invoices` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `invoice_number` VARCHAR(100) NOT NULL,
    `subscription_id` BIGINT UNSIGNED,
    `user_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `amount` DECIMAL(10,2) NOT NULL,
    `tax` DECIMAL(10,2) DEFAULT 0.00,
    `discount` DECIMAL(10,2) DEFAULT 0.00,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `currency` VARCHAR(3) DEFAULT 'USD',
    `status` ENUM('DRAFT', 'PENDING', 'PAID', 'OVERDUE', 'CANCELLED', 'REFUNDED') DEFAULT 'PENDING',
    `due_date` DATE NOT NULL,
    `paid_at` TIMESTAMP NULL,
    `payment_method` VARCHAR(50),
    `billing_address` JSON,
    `line_items` JSON,
    `notes` TEXT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invoices_number` (`invoice_number`),
    CONSTRAINT `fk_invoices_subscription` FOREIGN KEY (`subscription_id`) 
        REFERENCES `subscriptions` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_invoices_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_invoices_subscription` (`subscription_id`),
    INDEX `idx_invoices_user` (`user_id`),
    INDEX `idx_invoices_org` (`organization_id`),
    INDEX `idx_invoices_status` (`status`),
    INDEX `idx_invoices_due_date` (`due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: payments
CREATE TABLE IF NOT EXISTS `payments` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `invoice_id` BIGINT UNSIGNED,
    `payment_number` VARCHAR(100) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `currency` VARCHAR(3) DEFAULT 'USD',
    `payment_method` ENUM('CREDIT_CARD', 'DEBIT_CARD', 'BANK_TRANSFER', 'PAYPAL', 'STRIPE', 'OTHER') NOT NULL,
    `status` ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'REFUNDED', 'CANCELLED') DEFAULT 'PENDING',
    `transaction_id` VARCHAR(255),
    `gateway_response` JSON,
    `paid_at` TIMESTAMP NULL,
    `refunded_at` TIMESTAMP NULL,
    `refund_amount` DECIMAL(10,2) DEFAULT 0.00,
    `refund_reason` TEXT,
    `user_id` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `metadata` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payments_number` (`payment_number`),
    UNIQUE KEY `uk_payments_transaction` (`transaction_id`),
    CONSTRAINT `fk_payments_invoice` FOREIGN KEY (`invoice_id`) 
        REFERENCES `invoices` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_payments_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_payments_invoice` (`invoice_id`),
    INDEX `idx_payments_user` (`user_id`),
    INDEX `idx_payments_org` (`organization_id`),
    INDEX `idx_payments_status` (`status`),
    INDEX `idx_payments_transaction` (`transaction_id`),
    INDEX `idx_payments_paid_at` (`paid_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- MARKETING & CAMPAIGN TABLES
-- ============================================================================

-- Table: email_campaigns
CREATE TABLE IF NOT EXISTS `email_campaigns` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `subject` VARCHAR(255) NOT NULL,
    `template` TEXT,
    `status` ENUM('DRAFT', 'SCHEDULED', 'SENDING', 'SENT', 'CANCELLED') DEFAULT 'DRAFT',
    `send_to_type` ENUM('ALL', 'SEGMENT', 'LEADS', 'CONTACTS', 'CUSTOM') NOT NULL,
    `recipient_filters` JSON,
    `scheduled_at` TIMESTAMP NULL,
    `sent_at` TIMESTAMP NULL,
    `total_recipients` INT UNSIGNED DEFAULT 0,
    `sent_count` INT UNSIGNED DEFAULT 0,
    `delivered_count` INT UNSIGNED DEFAULT 0,
    `opened_count` INT UNSIGNED DEFAULT 0,
    `clicked_count` INT UNSIGNED DEFAULT 0,
    `bounced_count` INT UNSIGNED DEFAULT 0,
    `created_by` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_email_campaigns_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_email_campaigns_status` (`status`),
    INDEX `idx_email_campaigns_created_by` (`created_by`),
    INDEX `idx_email_campaigns_scheduled` (`scheduled_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: sms_campaigns
CREATE TABLE IF NOT EXISTS `sms_campaigns` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `message` TEXT NOT NULL,
    `status` ENUM('DRAFT', 'SCHEDULED', 'SENDING', 'SENT', 'CANCELLED') DEFAULT 'DRAFT',
    `send_to_type` ENUM('ALL', 'SEGMENT', 'LEADS', 'CONTACTS', 'CUSTOM') NOT NULL,
    `recipient_filters` JSON,
    `scheduled_at` TIMESTAMP NULL,
    `sent_at` TIMESTAMP NULL,
    `total_recipients` INT UNSIGNED DEFAULT 0,
    `sent_count` INT UNSIGNED DEFAULT 0,
    `delivered_count` INT UNSIGNED DEFAULT 0,
    `failed_count` INT UNSIGNED DEFAULT 0,
    `created_by` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_sms_campaigns_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_sms_campaigns_status` (`status`),
    INDEX `idx_sms_campaigns_created_by` (`created_by`),
    INDEX `idx_sms_campaigns_scheduled` (`scheduled_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- WHATSAPP INTEGRATION TABLES
-- ============================================================================

-- Table: whatsapp_accounts
CREATE TABLE IF NOT EXISTS `whatsapp_accounts` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `business_account_id` VARCHAR(255) NOT NULL,
    `phone_number_id` VARCHAR(255) NOT NULL,
    `phone_number` VARCHAR(20) NOT NULL,
    `display_phone_number` VARCHAR(20),
    `verified_name` VARCHAR(255),
    `quality_rating` ENUM('GREEN', 'YELLOW', 'RED') DEFAULT 'GREEN',
    `is_business_initiated_conversation_enabled` BOOLEAN DEFAULT TRUE,
    `is_customer_initiated_conversation_enabled` BOOLEAN DEFAULT TRUE,
    `is_referral_conversion_enabled` BOOLEAN DEFAULT TRUE,
    `status` ENUM('ACTIVE', 'INACTIVE', 'DISABLED') DEFAULT 'ACTIVE',
    `access_token` TEXT NOT NULL,
    `webhook_verify_token` VARCHAR(255),
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_whatsapp_accounts_business_id` (`business_account_id`),
    INDEX `idx_whatsapp_accounts_phone_number` (`phone_number`),
    INDEX `idx_whatsapp_accounts_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_templates
CREATE TABLE IF NOT EXISTS `whatsapp_templates` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `account_id` BIGINT UNSIGNED NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `category` ENUM('AUTHENTICATION', 'MARKETING', 'UTILITY') NOT NULL,
    `language` VARCHAR(10) DEFAULT 'en_US',
    `status` ENUM('APPROVED', 'PENDING', 'REJECTED', 'PAUSED', 'DISABLED') DEFAULT 'PENDING',
    `components` JSON,
    `rejected_reason` TEXT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_whatsapp_templates_account` FOREIGN KEY (`account_id`) 
        REFERENCES `whatsapp_accounts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_whatsapp_templates_account_name` (`account_id`, `name`),
    INDEX `idx_whatsapp_templates_status` (`status`),
    INDEX `idx_whatsapp_templates_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_chat_sessions
CREATE TABLE IF NOT EXISTS `whatsapp_chat_sessions` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `account_id` BIGINT UNSIGNED NOT NULL,
    `wa_id` VARCHAR(255) NOT NULL,
    `wa_phone` VARCHAR(20) NOT NULL,
    `profile_name` VARCHAR(255),
    `entity_type` ENUM('LEAD', 'CONTACT', 'DEAL', 'TICKET') NOT NULL,
    `entity_id` BIGINT UNSIGNED NOT NULL,
    `last_message_at` TIMESTAMP NULL,
    `unread_count` INT UNSIGNED DEFAULT 0,
    `is_archived` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_whatsapp_chat_sessions_account` FOREIGN KEY (`account_id`) 
        REFERENCES `whatsapp_accounts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE KEY `uk_whatsapp_chat_sessions_phone_entity` (`wa_phone`, `entity_type`, `entity_id`),
    INDEX `idx_whatsapp_chat_sessions_account_wa_id` (`account_id`, `wa_id`),
    INDEX `idx_whatsapp_chat_sessions_entity` (`entity_type`, `entity_id`),
    INDEX `idx_whatsapp_chat_sessions_last_message` (`last_message_at`),
    INDEX `idx_whatsapp_chat_sessions_unread` (`unread_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_messages
CREATE TABLE IF NOT EXISTS `whatsapp_messages` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `chat_session_id` BIGINT UNSIGNED NOT NULL,
    `message_id` VARCHAR(255),
    `from_phone_number` VARCHAR(20) NOT NULL,
    `to_phone_number` VARCHAR(20) NOT NULL,
    `from_me` BOOLEAN NOT NULL DEFAULT FALSE,
    `message_type` ENUM('text', 'image', 'document', 'audio', 'video', 'location', 'contacts', 'template', 'button', 'list', 'unknown') NOT NULL,
    `content` TEXT,
    `media_url` TEXT,
    `status` ENUM('pending', 'sent', 'delivered', 'read', 'failed', 'deleted') NOT NULL DEFAULT 'pending',
    `timestamp` VARCHAR(255),
    `retry_count` INT UNSIGNED DEFAULT 0,
    `category` ENUM('sales', 'support', 'payment', 'general') DEFAULT 'general',
    `sentiment` ENUM('positive', 'neutral', 'negative') DEFAULT 'neutral',
    `lead_score` DECIMAL(5,2) DEFAULT NULL,
    `summary` TEXT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_whatsapp_messages_chat_session` FOREIGN KEY (`chat_session_id`) 
        REFERENCES `whatsapp_chat_sessions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_whatsapp_messages_chat_session` (`chat_session_id`),
    INDEX `idx_whatsapp_messages_message_id` (`message_id`),
    INDEX `idx_whatsapp_messages_from_me` (`from_me`),
    INDEX `idx_whatsapp_messages_status` (`status`),
    INDEX `idx_whatsapp_messages_type` (`message_type`),
    INDEX `idx_whatsapp_messages_category` (`category`),
    INDEX `idx_whatsapp_messages_timestamp` (`timestamp`),
    INDEX `idx_whatsapp_messages_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_webhooks
CREATE TABLE IF NOT EXISTS `whatsapp_webhooks` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `payload` LONGTEXT NOT NULL,
    `received_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_whatsapp_webhooks_received_at` (`received_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- COMMUNICATION TABLES
-- ============================================================================

-- Table: chatbot_messages
CREATE TABLE IF NOT EXISTS `chatbot_messages` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `session_id` VARCHAR(255) NOT NULL,
    `user_id` BIGINT UNSIGNED,
    `contact_id` BIGINT UNSIGNED,
    `message_type` ENUM('USER', 'BOT', 'SYSTEM') NOT NULL,
    `message` TEXT NOT NULL,
    `intent` VARCHAR(100),
    `confidence` DECIMAL(5,2),
    `entities` JSON,
    `response_time_ms` INT,
    `satisfaction_rating` INT,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_chatbot_messages_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_chatbot_messages_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_chatbot_messages_session` (`session_id`),
    INDEX `idx_chatbot_messages_user` (`user_id`),
    INDEX `idx_chatbot_messages_contact` (`contact_id`),
    INDEX `idx_chatbot_messages_type` (`message_type`),
    INDEX `idx_chatbot_messages_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: voice_calls
CREATE TABLE IF NOT EXISTS `voice_calls` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `call_id` VARCHAR(255) NOT NULL,
    `from_number` VARCHAR(20) NOT NULL,
    `to_number` VARCHAR(20) NOT NULL,
    `direction` ENUM('INBOUND', 'OUTBOUND') NOT NULL,
    `status` ENUM('RINGING', 'IN_PROGRESS', 'COMPLETED', 'FAILED', 'BUSY', 'NO_ANSWER', 'CANCELLED') NOT NULL,
    `duration_seconds` INT UNSIGNED,
    `recording_url` VARCHAR(500),
    `transcription` TEXT,
    `contact_id` BIGINT UNSIGNED,
    `user_id` BIGINT UNSIGNED,
    `related_entity_type` ENUM('LEAD', 'DEAL', 'TICKET', 'CONTACT') NULL,
    `related_entity_id` BIGINT UNSIGNED NULL,
    `started_at` TIMESTAMP NULL,
    `ended_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_voice_calls_call_id` (`call_id`),
    CONSTRAINT `fk_voice_calls_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_voice_calls_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_voice_calls_contact` (`contact_id`),
    INDEX `idx_voice_calls_user` (`user_id`),
    INDEX `idx_voice_calls_status` (`status`),
    INDEX `idx_voice_calls_direction` (`direction`),
    INDEX `idx_voice_calls_related` (`related_entity_type`, `related_entity_id`),
    INDEX `idx_voice_calls_started` (`started_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- CUSTOMER PORTAL TABLES
-- ============================================================================

-- Table: customer_portal_users
CREATE TABLE IF NOT EXISTS `customer_portal_users` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `contact_id` BIGINT UNSIGNED NOT NULL,
    `username` VARCHAR(100) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `email_verified` BOOLEAN NOT NULL DEFAULT FALSE,
    `last_login_at` TIMESTAMP NULL,
    `preferences` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_portal_users_username` (`username`),
    UNIQUE KEY `uk_portal_users_email` (`email`),
    CONSTRAINT `fk_portal_users_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX `idx_portal_users_contact` (`contact_id`),
    INDEX `idx_portal_users_active` (`active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- CONFIGURATION TABLES
-- ============================================================================

-- Table: languages
CREATE TABLE IF NOT EXISTS `languages` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `code` VARCHAR(10) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `native_name` VARCHAR(100),
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `is_default` BOOLEAN NOT NULL DEFAULT FALSE,
    `sort_order` INT DEFAULT 0,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_languages_code` (`code`),
    UNIQUE KEY `uk_languages_name` (`name`),
    INDEX `idx_languages_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- WORKFLOW & AUTOMATION TABLES
-- ============================================================================

-- Table: workflow_rules
CREATE TABLE IF NOT EXISTS `workflow_rules` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `entity_type` ENUM('LEAD', 'DEAL', 'CONTACT', 'TICKET', 'TASK') NOT NULL,
    `trigger_conditions` JSON NOT NULL,
    `actions` JSON NOT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `priority` INT DEFAULT 0,
    `created_by` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_workflow_rules_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_workflow_rules_entity` (`entity_type`),
    INDEX `idx_workflow_rules_active` (`is_active`),
    INDEX `idx_workflow_rules_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: custom_forms
CREATE TABLE IF NOT EXISTS `custom_forms` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `form_type` ENUM('LEAD', 'CONTACT', 'SURVEY', 'SUPPORT') NOT NULL,
    `fields` JSON NOT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `is_public` BOOLEAN NOT NULL DEFAULT FALSE,
    `submission_url` VARCHAR(500),
    `thank_you_message` TEXT,
    `created_by` BIGINT UNSIGNED,
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_custom_forms_created_by` FOREIGN KEY (`created_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_custom_forms_type` (`form_type`),
    INDEX `idx_custom_forms_active` (`is_active`),
    INDEX `idx_custom_forms_public` (`is_public`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TIME TRACKING TABLES
-- ============================================================================

-- Table: time_tracking
CREATE TABLE IF NOT EXISTS `time_tracking` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `entity_type` ENUM('LEAD', 'DEAL', 'CONTACT', 'TICKET', 'TASK', 'PROJECT') NOT NULL,
    `entity_id` BIGINT UNSIGNED NOT NULL,
    `description` TEXT,
    `start_time` TIMESTAMP NOT NULL,
    `end_time` TIMESTAMP NULL,
    `duration_minutes` INT UNSIGNED,
    `is_billable` BOOLEAN DEFAULT FALSE,
    `billing_rate` DECIMAL(10,2),
    `organization_id` BIGINT UNSIGNED,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_time_tracking_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX `idx_time_tracking_user` (`user_id`),
    INDEX `idx_time_tracking_entity` (`entity_type`, `entity_id`),
    INDEX `idx_time_tracking_start` (`start_time`),
    INDEX `idx_time_tracking_billable` (`is_billable`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- SECURITY & FRAUD TABLES
-- ============================================================================

-- Table: fraud_logs
CREATE TABLE IF NOT EXISTS `fraud_logs` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED,
    `ip_address` VARCHAR(45) NOT NULL,
    `action` VARCHAR(100) NOT NULL,
    `risk_score` DECIMAL(5,2),
    `risk_level` ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'LOW',
    `detection_rules` JSON,
    `details` TEXT,
    `status` ENUM('DETECTED', 'REVIEWED', 'FALSE_POSITIVE', 'CONFIRMED') DEFAULT 'DETECTED',
    `reviewed_by` BIGINT UNSIGNED,
    `reviewed_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_fraud_logs_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_fraud_logs_reviewed_by` FOREIGN KEY (`reviewed_by`) 
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_fraud_logs_user` (`user_id`),
    INDEX `idx_fraud_logs_ip` (`ip_address`),
    INDEX `idx_fraud_logs_risk` (`risk_level`),
    INDEX `idx_fraud_logs_status` (`status`),
    INDEX `idx_fraud_logs_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- ANALYTICS & ATTRIBUTION TABLES
-- ============================================================================

-- Table: revenue_attribution
CREATE TABLE IF NOT EXISTS `revenue_attribution` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `deal_id` BIGINT UNSIGNED,
    `contact_id` BIGINT UNSIGNED,
    `campaign_id` BIGINT UNSIGNED,
    `campaign_type` ENUM('EMAIL', 'SMS', 'WHATSAPP', 'AD', 'SEO', 'REFERRAL', 'OTHER') NULL,
    `attribution_model` ENUM('FIRST_TOUCH', 'LAST_TOUCH', 'LINEAR', 'TIME_DECAY', 'POSITION_BASED') NOT NULL,
    `attribution_percentage` DECIMAL(5,2) NOT NULL,
    `revenue_amount` DECIMAL(19,2),
    `touchpoint_date` TIMESTAMP NOT NULL,
    `metadata` JSON,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_revenue_attribution_deal` FOREIGN KEY (`deal_id`) 
        REFERENCES `deals` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_revenue_attribution_contact` FOREIGN KEY (`contact_id`) 
        REFERENCES `contacts` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_revenue_attribution_deal` (`deal_id`),
    INDEX `idx_revenue_attribution_contact` (`contact_id`),
    INDEX `idx_revenue_attribution_campaign` (`campaign_id`, `campaign_type`),
    INDEX `idx_revenue_attribution_model` (`attribution_model`),
    INDEX `idx_revenue_attribution_touchpoint` (`touchpoint_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- PLUGIN & MARKETPLACE TABLES
-- ============================================================================

-- Table: plugins
CREATE TABLE IF NOT EXISTS `plugins` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `code` VARCHAR(100) NOT NULL,
    `version` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `author` VARCHAR(255),
    `plugin_type` ENUM('INTEGRATION', 'AUTOMATION', 'ANALYTICS', 'COMMUNICATION', 'OTHER') NOT NULL,
    `configuration` JSON,
    `is_active` BOOLEAN NOT NULL DEFAULT FALSE,
    `is_installed` BOOLEAN NOT NULL DEFAULT FALSE,
    `install_path` VARCHAR(500),
    `license_key` VARCHAR(255),
    `expires_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plugins_code_version` (`code`, `version`),
    INDEX `idx_plugins_active` (`is_active`),
    INDEX `idx_plugins_installed` (`is_installed`),
    INDEX `idx_plugins_type` (`plugin_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: marketplace_apps
CREATE TABLE IF NOT EXISTS `marketplace_apps` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `code` VARCHAR(100) NOT NULL,
    `version` VARCHAR(50) NOT NULL,
    `description` TEXT,
    `author` VARCHAR(255),
    `category` VARCHAR(100),
    `price` DECIMAL(10,2) DEFAULT 0.00,
    `currency` VARCHAR(3) DEFAULT 'USD',
    `pricing_model` ENUM('FREE', 'ONE_TIME', 'MONTHLY', 'YEARLY', 'USAGE_BASED') DEFAULT 'FREE',
    `rating` DECIMAL(3,2),
    `review_count` INT UNSIGNED DEFAULT 0,
    `download_count` INT UNSIGNED DEFAULT 0,
    `is_featured` BOOLEAN DEFAULT FALSE,
    `is_verified` BOOLEAN DEFAULT FALSE,
    `screenshots` JSON,
    `documentation_url` VARCHAR(500),
    `support_url` VARCHAR(500),
    `status` ENUM('DRAFT', 'PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED') DEFAULT 'PENDING',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_marketplace_apps_code` (`code`),
    INDEX `idx_marketplace_apps_category` (`category`),
    INDEX `idx_marketplace_apps_status` (`status`),
    INDEX `idx_marketplace_apps_featured` (`is_featured`),
    INDEX `idx_marketplace_apps_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- ADDITIONAL FOREIGN KEY CONSTRAINTS
-- ============================================================================

-- Add foreign key constraint for contacts.deal_id (deals table must exist first)
ALTER TABLE `contacts` 
ADD CONSTRAINT `fk_contacts_deal` 
FOREIGN KEY (`deal_id`) REFERENCES `deals` (`id`) 
ON DELETE SET NULL ON UPDATE CASCADE;

-- ============================================================================
-- SET FOREIGN KEY CHECKS BACK
-- ============================================================================

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- END OF DDL SCRIPT
-- ============================================================================

