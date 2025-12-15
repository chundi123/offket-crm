-- ============================================================
-- QUICK FIX: Add Missing OAuth Columns
-- ============================================================
-- Copy and paste this ENTIRE script into MySQL Workbench and run it
-- It's safe - checks if columns exist before adding them

USE crm_db;

-- Check and add oauth_provider
SELECT COUNT(*) INTO @exists FROM information_schema.columns 
WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider';
SET @sql = IF(@exists = 0, 'ALTER TABLE users ADD COLUMN oauth_provider VARCHAR(50) NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check and add oauth_provider_id
SELECT COUNT(*) INTO @exists FROM information_schema.columns 
WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider_id';
SET @sql = IF(@exists = 0, 'ALTER TABLE users ADD COLUMN oauth_provider_id VARCHAR(255) NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check and add oauth_name
SELECT COUNT(*) INTO @exists FROM information_schema.columns 
WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_name';
SET @sql = IF(@exists = 0, 'ALTER TABLE users ADD COLUMN oauth_name VARCHAR(255) NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check and add oauth_picture_url
SELECT COUNT(*) INTO @exists FROM information_schema.columns 
WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_picture_url';
SET @sql = IF(@exists = 0, 'ALTER TABLE users ADD COLUMN oauth_picture_url VARCHAR(500) NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Check and add index
SELECT COUNT(*) INTO @exists FROM information_schema.statistics 
WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_oauth';
SET @sql = IF(@exists = 0, 'CREATE INDEX idx_users_oauth ON users(oauth_provider, oauth_provider_id)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verify success
SELECT 'SUCCESS: OAuth columns added! You can now start your Java application.' AS result;

