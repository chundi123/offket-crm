-- ENTERPRISE-GRADE: Idempotent migration - handles case where columns already exist
-- Add OAuth2 support to users table

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS add_oauth_support_if_not_exists()
BEGIN
    DECLARE password_exists INT DEFAULT 0;
    DECLARE password_hash_exists INT DEFAULT 0;
    DECLARE password_nullable INT DEFAULT 0;
    DECLARE password_hash_nullable INT DEFAULT 0;
    DECLARE oauth_provider_exists INT DEFAULT 0;
    DECLARE oauth_provider_id_exists INT DEFAULT 0;
    DECLARE oauth_name_exists INT DEFAULT 0;
    DECLARE oauth_picture_exists INT DEFAULT 0;
    DECLARE oauth_index_exists INT DEFAULT 0;
    
    -- CRITICAL FIX: Check if password OR password_hash column exists
    -- The User model maps to password_hash, but V1 migration creates 'password'
    SELECT COUNT(*) INTO password_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'password';
    
    SELECT COUNT(*) INTO password_hash_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'password_hash';
    
    -- Only check if password/password_hash is nullable if the column exists
    IF password_exists > 0 THEN
        SELECT COUNT(*) INTO password_nullable FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'password' AND is_nullable = 'YES';
    END IF;
    
    IF password_hash_exists > 0 THEN
        SELECT COUNT(*) INTO password_hash_nullable FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'password_hash' AND is_nullable = 'YES';
    END IF;
    
    -- Check if OAuth columns exist
    SELECT COUNT(*) INTO oauth_provider_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider';
    SELECT COUNT(*) INTO oauth_provider_id_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider_id';
    SELECT COUNT(*) INTO oauth_name_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_name';
    SELECT COUNT(*) INTO oauth_picture_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_picture_url';
    
    -- Check if index exists
    SELECT COUNT(*) INTO oauth_index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_oauth';
    
    -- CRITICAL FIX: Make password/password_hash nullable for OAuth users
    -- Handle both 'password' (from V1) and 'password_hash' (from User model) column names
    IF password_exists > 0 AND password_nullable = 0 THEN
        ALTER TABLE users MODIFY COLUMN password VARCHAR(255) NULL;
    END IF;
    
    IF password_hash_exists > 0 AND password_hash_nullable = 0 THEN
        ALTER TABLE users MODIFY COLUMN password_hash VARCHAR(255) NULL;
    END IF;
    
    -- Add OAuth provider fields
    IF oauth_provider_exists = 0 THEN
        ALTER TABLE users ADD COLUMN oauth_provider VARCHAR(50) NULL;
    END IF;
    
    IF oauth_provider_id_exists = 0 THEN
        ALTER TABLE users ADD COLUMN oauth_provider_id VARCHAR(255) NULL;
    END IF;
    
    IF oauth_name_exists = 0 THEN
        ALTER TABLE users ADD COLUMN oauth_name VARCHAR(255) NULL;
    END IF;
    
    IF oauth_picture_exists = 0 THEN
        ALTER TABLE users ADD COLUMN oauth_picture_url VARCHAR(500) NULL;
    END IF;
    
    -- Add index for OAuth lookups
    IF oauth_index_exists = 0 THEN
        CREATE INDEX idx_users_oauth ON users(oauth_provider, oauth_provider_id);
    END IF;
END$$

DELIMITER ;

CALL add_oauth_support_if_not_exists();
DROP PROCEDURE IF EXISTS add_oauth_support_if_not_exists;

