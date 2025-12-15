-- ENTERPRISE-GRADE: Idempotent migration - handles case where table already exists
-- This prevents migration failures when table was created manually or by previous failed migration

-- Use a stored procedure approach for true idempotency
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS create_token_blacklist_if_not_exists()
BEGIN
    DECLARE table_count INT DEFAULT 0;
    
    -- Check if table exists
    SELECT COUNT(*) INTO table_count
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
    AND table_name = 'token_blacklist';
    
    -- Create table only if it doesn't exist
    IF table_count = 0 THEN
        CREATE TABLE token_blacklist (
            id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            created_by BIGINT UNSIGNED DEFAULT NULL,
            token VARCHAR(500) NOT NULL UNIQUE,
            expiry_date TIMESTAMP NOT NULL,
            INDEX idx_token (token),
            INDEX idx_expiry_date (expiry_date),
            FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
        ) ENGINE=InnoDB;
    END IF;
END$$

DELIMITER ;

-- Execute the procedure
CALL create_token_blacklist_if_not_exists();

-- Clean up - drop the procedure after use
DROP PROCEDURE IF EXISTS create_token_blacklist_if_not_exists;