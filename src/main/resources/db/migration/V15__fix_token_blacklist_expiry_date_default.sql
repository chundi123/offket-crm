-- Fix token_blacklist table: Ensure expiry_date column has default value
-- This migration ensures the expiry_date column exists and has a default value

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS ensure_expiry_date_has_default()
BEGIN
    DECLARE expiry_date_exists INT DEFAULT 0;
    DECLARE expires_at_exists INT DEFAULT 0;
    
    -- Check if expiry_date column exists
    SELECT COUNT(*) INTO expiry_date_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'token_blacklist'
    AND column_name = 'expiry_date';
    
    -- Check if expires_at column exists (wrong name)
    SELECT COUNT(*) INTO expires_at_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'token_blacklist'
    AND column_name = 'expires_at';
    
    -- If expires_at exists but expiry_date doesn't, rename it
    IF expires_at_exists > 0 AND expiry_date_exists = 0 THEN
        SET @sql = 'ALTER TABLE token_blacklist CHANGE COLUMN expires_at expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    -- If expiry_date exists, ensure it has default value
    ELSEIF expiry_date_exists > 0 THEN
        -- Modify to ensure it has default value (safe to run multiple times)
        SET @sql = 'ALTER TABLE token_blacklist MODIFY COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    -- If neither exists, add expiry_date with default
    ELSE
        SET @sql = 'ALTER TABLE token_blacklist ADD COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
    
    -- Also remove expires_at if it exists (cleanup)
    IF expires_at_exists > 0 AND expiry_date_exists > 0 THEN
        SET @sql = 'ALTER TABLE token_blacklist DROP COLUMN expires_at';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- Execute the procedure
CALL ensure_expiry_date_has_default();

-- Clean up
DROP PROCEDURE IF EXISTS ensure_expiry_date_has_default;

