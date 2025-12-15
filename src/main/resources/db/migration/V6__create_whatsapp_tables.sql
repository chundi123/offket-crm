-- ENTERPRISE-GRADE: Idempotent migration - handles case where tables already exist
-- Create tables for WhatsApp integration

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS create_whatsapp_tables_if_not_exists()
BEGIN
    DECLARE accounts_exists INT DEFAULT 0;
    DECLARE templates_exists INT DEFAULT 0;
    DECLARE sessions_exists INT DEFAULT 0;
    DECLARE messages_exists INT DEFAULT 0;
    DECLARE webhooks_exists INT DEFAULT 0;
    DECLARE leads_has_whatsapp_col INT DEFAULT 0;
    DECLARE contacts_has_whatsapp_col INT DEFAULT 0;
    DECLARE deals_has_whatsapp_col INT DEFAULT 0;
    DECLARE tickets_has_whatsapp_col INT DEFAULT 0;
    
    -- Check if tables exist
    SELECT COUNT(*) INTO accounts_exists FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_accounts';
    SELECT COUNT(*) INTO templates_exists FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_templates';
    SELECT COUNT(*) INTO sessions_exists FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_chat_sessions';
    SELECT COUNT(*) INTO messages_exists FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_messages';
    SELECT COUNT(*) INTO webhooks_exists FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_webhooks';
    
    -- WhatsApp Accounts table
    IF accounts_exists = 0 THEN
        CREATE TABLE whatsapp_accounts (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            created_at DATETIME NOT NULL,
            updated_at DATETIME NOT NULL,
            created_by BIGINT,
            business_account_id VARCHAR(255) NOT NULL,
            phone_number_id VARCHAR(255) NOT NULL,
            phone_number VARCHAR(255) NOT NULL,
            display_phone_number VARCHAR(255),
            verified_name VARCHAR(255),
            quality_rating ENUM('GREEN', 'YELLOW', 'RED') DEFAULT 'GREEN',
            is_business_initiated_conversation_enabled BOOLEAN DEFAULT TRUE,
            is_customer_initiated_conversation_enabled BOOLEAN DEFAULT TRUE,
            is_referral_conversion_enabled BOOLEAN DEFAULT TRUE,
            status ENUM('ACTIVE', 'INACTIVE', 'DISABLED') DEFAULT 'ACTIVE',
            access_token TEXT NOT NULL,
            webhook_verify_token VARCHAR(255),
            INDEX idx_business_account_id (business_account_id),
            INDEX idx_phone_number_id (phone_number_id),
            INDEX idx_phone_number (phone_number),
            INDEX idx_status (status)
        );
    END IF;
    
    -- WhatsApp Templates table
    IF templates_exists = 0 THEN
        CREATE TABLE whatsapp_templates (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            created_at DATETIME NOT NULL,
            updated_at DATETIME NOT NULL,
            created_by BIGINT,
            account_id BIGINT NOT NULL,
            name VARCHAR(255) NOT NULL,
            category ENUM('AUTHENTICATION', 'MARKETING', 'UTILITY') NOT NULL,
            language VARCHAR(10) NOT NULL DEFAULT 'en_US',
            status ENUM('APPROVED', 'PENDING', 'REJECTED', 'PAUSED', 'DISABLED') DEFAULT 'PENDING',
            components JSON,
            rejected_reason VARCHAR(500),
            INDEX idx_account_template (account_id, name),
            INDEX idx_category (category),
            INDEX idx_status (status),
            FOREIGN KEY (account_id) REFERENCES whatsapp_accounts(id) ON DELETE CASCADE
        );
    END IF;
    
    -- WhatsApp Chat Sessions table
    IF sessions_exists = 0 THEN
        CREATE TABLE whatsapp_chat_sessions (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            created_at DATETIME NOT NULL,
            updated_at DATETIME NOT NULL,
            created_by BIGINT,
            account_id BIGINT NOT NULL,
            wa_id VARCHAR(255) NOT NULL,
            wa_phone VARCHAR(255) NOT NULL,
            profile_name VARCHAR(255),
            entity_type VARCHAR(50),
            entity_id BIGINT,
            last_message_at DATETIME,
            unread_count INT DEFAULT 0,
            is_archived BOOLEAN DEFAULT FALSE,
            INDEX idx_account_wa_id (account_id, wa_id),
            INDEX idx_entity (entity_type, entity_id),
            INDEX idx_last_message (last_message_at),
            FOREIGN KEY (account_id) REFERENCES whatsapp_accounts(id) ON DELETE CASCADE
        );
    END IF;
    
    -- WhatsApp Messages table
    IF messages_exists = 0 THEN
        CREATE TABLE whatsapp_messages (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            created_at DATETIME NOT NULL,
            updated_at DATETIME NOT NULL,
            created_by BIGINT,
            account_id BIGINT NOT NULL,
            session_id BIGINT NOT NULL,
            message_id VARCHAR(255),
            message_type ENUM('TEXT', 'IMAGE', 'DOCUMENT', 'AUDIO', 'VIDEO', 'LOCATION', 'CONTACTS', 'TEMPLATE', 'STICKER') NOT NULL,
            direction ENUM('INCOMING', 'OUTGOING') NOT NULL,
            status ENUM('SENT', 'DELIVERED', 'READ', 'FAILED', 'PENDING') DEFAULT 'PENDING',
            content TEXT,
            media_url VARCHAR(1000),
            media_mime_type VARCHAR(100),
            media_sha256 VARCHAR(255),
            media_encryption_key VARCHAR(500),
            media_filename VARCHAR(255),
            error_code VARCHAR(50),
            error_message TEXT,
            sent_at DATETIME,
            delivered_at DATETIME,
            read_at DATETIME,
            INDEX idx_session (session_id),
            INDEX idx_message_id (message_id),
            INDEX idx_direction (direction),
            INDEX idx_status (status),
            INDEX idx_sent_at (sent_at),
            FOREIGN KEY (account_id) REFERENCES whatsapp_accounts(id) ON DELETE CASCADE,
            FOREIGN KEY (session_id) REFERENCES whatsapp_chat_sessions(id) ON DELETE CASCADE
        );
    END IF;
    
    -- WhatsApp Webhooks table
    IF webhooks_exists = 0 THEN
        CREATE TABLE whatsapp_webhooks (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            created_at DATETIME NOT NULL,
            account_id BIGINT NOT NULL,
            event_type VARCHAR(100) NOT NULL,
            payload JSON NOT NULL,
            processed BOOLEAN DEFAULT FALSE,
            processed_at DATETIME,
            error_message TEXT,
            INDEX idx_account_event (account_id, event_type),
            INDEX idx_processed (processed),
            INDEX idx_created_at (created_at),
            FOREIGN KEY (account_id) REFERENCES whatsapp_accounts(id) ON DELETE CASCADE
        );
    END IF;
    
    -- Add columns to existing tables (idempotent)
    SELECT COUNT(*) INTO leads_has_whatsapp_col FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND column_name = 'whatsapp_session_id';
    IF leads_has_whatsapp_col = 0 THEN
        ALTER TABLE leads ADD COLUMN whatsapp_session_id BIGINT NULL;
        ALTER TABLE leads ADD INDEX idx_whatsapp_session (whatsapp_session_id);
        ALTER TABLE leads ADD CONSTRAINT fk_leads_whatsapp_session FOREIGN KEY (whatsapp_session_id) REFERENCES whatsapp_chat_sessions(id) ON DELETE SET NULL;
    END IF;
    
    SELECT COUNT(*) INTO contacts_has_whatsapp_col FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'contacts' AND column_name = 'whatsapp_session_id';
    IF contacts_has_whatsapp_col = 0 THEN
        ALTER TABLE contacts ADD COLUMN whatsapp_session_id BIGINT NULL;
        ALTER TABLE contacts ADD INDEX idx_whatsapp_session (whatsapp_session_id);
        ALTER TABLE contacts ADD CONSTRAINT fk_contacts_whatsapp_session FOREIGN KEY (whatsapp_session_id) REFERENCES whatsapp_chat_sessions(id) ON DELETE SET NULL;
    END IF;
    
    SELECT COUNT(*) INTO deals_has_whatsapp_col FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND column_name = 'whatsapp_session_id';
    IF deals_has_whatsapp_col = 0 THEN
        ALTER TABLE deals ADD COLUMN whatsapp_session_id BIGINT NULL;
        ALTER TABLE deals ADD INDEX idx_whatsapp_session (whatsapp_session_id);
        ALTER TABLE deals ADD CONSTRAINT fk_deals_whatsapp_session FOREIGN KEY (whatsapp_session_id) REFERENCES whatsapp_chat_sessions(id) ON DELETE SET NULL;
    END IF;
    
    SELECT COUNT(*) INTO tickets_has_whatsapp_col FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'tickets' AND column_name = 'whatsapp_session_id';
    IF tickets_has_whatsapp_col = 0 THEN
        ALTER TABLE tickets ADD COLUMN whatsapp_session_id BIGINT NULL;
        ALTER TABLE tickets ADD INDEX idx_whatsapp_session (whatsapp_session_id);
        ALTER TABLE tickets ADD CONSTRAINT fk_tickets_whatsapp_session FOREIGN KEY (whatsapp_session_id) REFERENCES whatsapp_chat_sessions(id) ON DELETE SET NULL;
    END IF;
END$$

DELIMITER ;

CALL create_whatsapp_tables_if_not_exists();
DROP PROCEDURE IF EXISTS create_whatsapp_tables_if_not_exists;
