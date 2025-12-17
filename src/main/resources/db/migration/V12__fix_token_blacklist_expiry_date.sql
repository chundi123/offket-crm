-- Fix token_blacklist table: Ensure expiry_date column exists and has proper default
-- This migration handles cases where the table might have been created with different column names

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS fix_token_blacklist_expiry_date()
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
    -- If expiry_date already exists, just ensure it has the right properties
    ELSEIF expiry_date_exists > 0 THEN
        -- Modify existing column to ensure it has default value (safe to run multiple times)
        SET @sql = 'ALTER TABLE token_blacklist MODIFY COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    -- If neither exists, add expiry_date
    ELSE
        SET @sql = 'ALTER TABLE token_blacklist ADD COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- Execute the procedure
CALL fix_token_blacklist_expiry_date();

-- Clean up
DROP PROCEDURE IF EXISTS fix_token_blacklist_expiry_date;

