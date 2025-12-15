-- Create WhatsApp integration tables

USE crm_db;

-- Table: whatsapp_accounts
CREATE TABLE IF NOT EXISTS `whatsapp_accounts` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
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
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_business_account_id` (`business_account_id`),
  INDEX `idx_phone_number` (`phone_number`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_templates
CREATE TABLE IF NOT EXISTS `whatsapp_templates` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `account_id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `category` ENUM('AUTHENTICATION', 'MARKETING', 'UTILITY') NOT NULL,
  `language` VARCHAR(10) DEFAULT 'en_US',
  `status` ENUM('APPROVED', 'PENDING', 'REJECTED', 'PAUSED', 'DISABLED') DEFAULT 'PENDING',
  `components` JSON,
  `rejected_reason` TEXT,
  `example_payload` TEXT,
  `quality_score` VARCHAR(50),
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`account_id`) REFERENCES `whatsapp_accounts`(`id`) ON DELETE CASCADE,
  INDEX `idx_account_template` (`account_id`, `name`),
  INDEX `idx_status` (`status`),
  INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_chat_sessions
CREATE TABLE IF NOT EXISTS `whatsapp_chat_sessions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `account_id` BIGINT NOT NULL,
  `wa_id` VARCHAR(255) NOT NULL,
  `wa_phone` VARCHAR(20) NOT NULL,
  `profile_name` VARCHAR(255),
  `entity_type` ENUM('LEAD', 'CONTACT', 'DEAL', 'TICKET') NOT NULL,
  `entity_id` BIGINT NOT NULL,
  `last_message_at` TIMESTAMP NULL,
  `unread_count` INT DEFAULT 0,
  `is_archived` BOOLEAN DEFAULT FALSE,
  `is_blocked` BOOLEAN DEFAULT FALSE,
  `last_read_timestamp` VARCHAR(50),
  `version` BIGINT,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`account_id`) REFERENCES `whatsapp_accounts`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_wa_phone_entity` (`wa_phone`, `entity_type`, `entity_id`),
  INDEX `idx_account_wa_id` (`account_id`, `wa_id`),
  INDEX `idx_entity` (`entity_type`, `entity_id`),
  INDEX `idx_last_message` (`last_message_at`),
  INDEX `idx_unread` (`unread_count`),
  INDEX `idx_wa_phone` (`wa_phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_messages
CREATE TABLE IF NOT EXISTS `whatsapp_messages` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `chat_session_id` BIGINT NOT NULL,
  `message_id` VARCHAR(255) UNIQUE,
  `from_phone_number` VARCHAR(20) NOT NULL,
  `to_phone_number` VARCHAR(20) NOT NULL,
  `from_me` BOOLEAN NOT NULL DEFAULT FALSE,
  `message_type` ENUM('text', 'image', 'document', 'audio', 'video', 'location', 'contacts', 'template', 'button', 'list', 'unknown') NOT NULL,
  `content` TEXT,
  `media_url` TEXT,
  `media_id` VARCHAR(255),
  `caption` VARCHAR(1024),
  `status` ENUM('pending', 'sent', 'delivered', 'read', 'failed', 'deleted') NOT NULL DEFAULT 'pending',
  `timestamp` VARCHAR(255) NOT NULL,
  `retry_count` INT DEFAULT 0,
  `template_name` VARCHAR(255),
  `template_language` VARCHAR(10),
  `template_params` JSON,
  `category` ENUM('sales', 'support', 'payment', 'general') DEFAULT 'general',
  `sentiment` ENUM('positive', 'neutral', 'negative') DEFAULT 'neutral',
  `lead_score` DECIMAL(5,2) DEFAULT NULL,
  `summary` TEXT,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`chat_session_id`) REFERENCES `whatsapp_chat_sessions`(`id`) ON DELETE CASCADE,
  INDEX `idx_chat_session` (`chat_session_id`),
  INDEX `idx_message_id` (`message_id`),
  INDEX `idx_from_me` (`from_me`),
  INDEX `idx_status` (`status`),
  INDEX `idx_message_type` (`message_type`),
  INDEX `idx_category` (`category`),
  INDEX `idx_timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_webhooks
CREATE TABLE IF NOT EXISTS `whatsapp_webhooks` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `payload` LONGTEXT NOT NULL,
  `received_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_received_at` (`received_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_broadcasts
CREATE TABLE IF NOT EXISTS `whatsapp_broadcasts` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `account_id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `message_content` TEXT NOT NULL,
  `recipient_filters` JSON,
  `total_recipients` INT,
  `sent_count` INT DEFAULT 0,
  `delivered_count` INT DEFAULT 0,
  `read_count` INT DEFAULT 0,
  `failed_count` INT DEFAULT 0,
  `status` VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
  `scheduled_time` TIMESTAMP NULL,
  `completed_time` TIMESTAMP NULL,
  `created_by` BIGINT NOT NULL,
  `updated_by` BIGINT,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`account_id`) REFERENCES `whatsapp_accounts`(`id`) ON DELETE CASCADE,
  INDEX `idx_account` (`account_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_scheduled_time` (`scheduled_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: whatsapp_broadcast_recipients
CREATE TABLE IF NOT EXISTS `whatsapp_broadcast_recipients` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `broadcast_id` BIGINT NOT NULL,
  `recipient_wa_id` VARCHAR(255) NOT NULL,
  `recipient_phone` VARCHAR(20) NOT NULL,
  `recipient_name` VARCHAR(255),
  `entity_type` VARCHAR(50),
  `entity_id` BIGINT,
  `message_id` VARCHAR(255),
  `status` VARCHAR(50) NOT NULL DEFAULT 'PENDING',
  `failure_reason` TEXT,
  `sent_at` TIMESTAMP NULL,
  `delivered_at` TIMESTAMP NULL,
  `read_at` TIMESTAMP NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`broadcast_id`) REFERENCES `whatsapp_broadcasts`(`id`) ON DELETE CASCADE,
  INDEX `idx_broadcast` (`broadcast_id`),
  INDEX `idx_recipient` (`recipient_wa_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Additional indexes for performance optimization
CREATE INDEX IF NOT EXISTS `idx_whatsapp_messages_created_at` ON `whatsapp_messages` (`created_at`);
CREATE INDEX IF NOT EXISTS `idx_whatsapp_chat_sessions_wa_phone` ON `whatsapp_chat_sessions` (`wa_phone`);