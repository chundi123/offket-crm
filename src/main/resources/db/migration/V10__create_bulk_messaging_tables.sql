-- Bulk Messaging System Tables
-- Supports WhatsApp, Email, and SMS bulk messaging for 100K+ recipients

-- Bulk Message Campaigns Table
CREATE TABLE IF NOT EXISTS bulk_message_campaigns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    channel VARCHAR(20) NOT NULL COMMENT 'WHATSAPP, EMAIL, SMS',
    template_id BIGINT,
    message_content TEXT NOT NULL,
    subject VARCHAR(500) COMMENT 'For email',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED, PAUSED',
    total_recipients INT NOT NULL DEFAULT 0,
    sent_count INT NOT NULL DEFAULT 0,
    delivered_count INT NOT NULL DEFAULT 0,
    failed_count INT NOT NULL DEFAULT 0,
    read_count INT NOT NULL DEFAULT 0,
    scheduled_at DATETIME,
    started_at DATETIME,
    completed_at DATETIME,
    created_by BIGINT NOT NULL,
    batch_size INT NOT NULL DEFAULT 100,
    delay_between_batches INT NOT NULL DEFAULT 1000 COMMENT 'Milliseconds',
    rate_limit_per_minute INT,
    estimated_cost DECIMAL(10, 2),
    actual_cost DECIMAL(10, 2),
    error_message TEXT,
    recipient_filters TEXT COMMENT 'JSON filters for CRM entities',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_bulk_campaign_status (status),
    INDEX idx_bulk_campaign_channel (channel),
    INDEX idx_bulk_campaign_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Message Deliveries Table
CREATE TABLE IF NOT EXISTS message_deliveries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL COMMENT 'WHATSAPP, EMAIL, SMS',
    recipient_id BIGINT,
    recipient_type VARCHAR(50) COMMENT 'LEAD, CONTACT, USER',
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(50),
    recipient_name VARCHAR(255),
    message_content TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PROCESSING, SENT, DELIVERED, READ, FAILED, BOUNCED, REJECTED, CANCELLED',
    provider_message_id VARCHAR(255) COMMENT 'External provider message ID',
    sent_at DATETIME,
    delivered_at DATETIME,
    read_at DATETIME,
    failed_at DATETIME,
    error_message TEXT,
    retry_count INT NOT NULL DEFAULT 0,
    cost DECIMAL(10, 4) COMMENT 'Cost per message',
    metadata TEXT COMMENT 'JSON for additional data',
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (campaign_id) REFERENCES bulk_message_campaigns(id) ON DELETE CASCADE,
    INDEX idx_delivery_campaign (campaign_id),
    INDEX idx_delivery_status (status),
    INDEX idx_delivery_recipient (recipient_id),
    INDEX idx_delivery_channel (channel),
    INDEX idx_delivery_provider_id (provider_message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

