-- ============================================================
-- SIMPLE FIX: Add Missing OAuth Columns to Users Table
-- ============================================================
-- Run this ONCE in MySQL Workbench to fix the missing columns
-- This is safe to run multiple times - it checks if columns exist first

USE crm_db;

-- Add oauth_provider column if it doesn't exist
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN oauth_provider VARCHAR(50) NULL', 
    'SELECT ''Column oauth_provider already exists, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add oauth_provider_id column if it doesn't exist
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider_id');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN oauth_provider_id VARCHAR(255) NULL', 
    'SELECT ''Column oauth_provider_id already exists, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add oauth_name column if it doesn't exist
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_name');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN oauth_name VARCHAR(255) NULL', 
    'SELECT ''Column oauth_name already exists, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add oauth_picture_url column if it doesn't exist
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_picture_url');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE users ADD COLUMN oauth_picture_url VARCHAR(500) NULL', 
    'SELECT ''Column oauth_picture_url already exists, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add index for OAuth lookups if it doesn't exist
SET @idx_exists = (SELECT COUNT(*) FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_oauth');
SET @sql = IF(@idx_exists = 0, 
    'CREATE INDEX idx_users_oauth ON users(oauth_provider, oauth_provider_id)', 
    'SELECT ''Index idx_users_oauth already exists, skipping'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Verify the columns were added
SELECT 
    COLUMN_NAME, 
    DATA_TYPE, 
    IS_NULLABLE,
    '✅ Column exists' AS status
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME IN ('oauth_provider', 'oauth_provider_id', 'oauth_name', 'oauth_picture_url')
ORDER BY COLUMN_NAME;

-- Show success message
SELECT '✅ OAuth columns added successfully! You can now start your Java application.' AS result;

