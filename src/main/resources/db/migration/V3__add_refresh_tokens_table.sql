-- ENTERPRISE-GRADE: Idempotent migration - handles case where table already exists
-- This prevents migration failures when table was created manually or by previous failed migration

-- Use a stored procedure approach for true idempotency
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS create_refresh_tokens_if_not_exists()
BEGIN
    DECLARE table_count INT DEFAULT 0;
    
    -- Check if table exists
    SELECT COUNT(*) INTO table_count
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
    AND table_name = 'refresh_tokens';
    
    -- Create table only if it doesn't exist
    IF table_count = 0 THEN
        CREATE TABLE refresh_tokens (
            id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            created_by BIGINT UNSIGNED DEFAULT NULL,
            token VARCHAR(255) NOT NULL UNIQUE,
            user_id BIGINT UNSIGNED NOT NULL,
            expiry_date TIMESTAMP NOT NULL,
            INDEX idx_token (token),
            INDEX idx_user_id (user_id),
            INDEX idx_expiry_date (expiry_date),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
        ) ENGINE=InnoDB;
    END IF;
END$$

DELIMITER ;

-- Execute the procedure
CALL create_refresh_tokens_if_not_exists();

-- Clean up - drop the procedure after use
DROP PROCEDURE IF EXISTS create_refresh_tokens_if_not_exists;