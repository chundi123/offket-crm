-- Fix token_blacklist table: Ensure expiry_date column exists and has proper default
-- This migration handles cases where the table might have been created with different column names

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS fix_token_blacklist_expiry_date()
BEGIN
    DECLARE column_exists INT DEFAULT 0;
    DECLARE column_name_var VARCHAR(64);
    
    -- Check if expiry_date column exists
    SELECT COUNT(*) INTO column_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'token_blacklist'
    AND column_name = 'expiry_date';
    
    -- Check if expires_at column exists (wrong name)
    SELECT COUNT(*) INTO column_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'token_blacklist'
    AND column_name = 'expires_at';
    
    IF column_exists > 0 THEN
        -- Rename expires_at to expiry_date if it exists
        SET @sql = 'ALTER TABLE token_blacklist CHANGE COLUMN expires_at expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP';
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    ELSE
        -- Check if expiry_date exists but doesn't have default
        SELECT COUNT(*) INTO column_exists
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
        AND table_name = 'token_blacklist'
        AND column_name = 'expiry_date';
        
        IF column_exists = 0 THEN
            -- Add expiry_date column if it doesn't exist
            ALTER TABLE token_blacklist 
            ADD COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
        ELSE
            -- Modify existing column to have default value
            ALTER TABLE token_blacklist 
            MODIFY COLUMN expiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
        END IF;
    END IF;
END$$

DELIMITER ;

-- Execute the procedure
CALL fix_token_blacklist_expiry_date();

-- Clean up
DROP PROCEDURE IF EXISTS fix_token_blacklist_expiry_date;

