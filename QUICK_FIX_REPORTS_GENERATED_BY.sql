-- Quick Fix for reports.generated_by Column Type Mismatch
-- Run this in MySQL Workbench to fix the immediate error

USE crm_db;

-- Step 1: Drop the foreign key constraint if it exists
SET @fk_name = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'reports'
  AND CONSTRAINT_NAME = 'fk_reports_generated_by'
LIMIT 1;

SET @sql = IF(@fk_name IS NOT NULL,
    CONCAT('ALTER TABLE reports DROP FOREIGN KEY ', @fk_name),
    'SELECT "FK fk_reports_generated_by does not exist" as message');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Step 2: Modify the column type from VARCHAR to BIGINT UNSIGNED
-- First, clear any existing data that might be non-numeric (if any)
-- Update any string values to NULL (you may need to adjust this based on your data)
UPDATE reports SET generated_by = NULL WHERE generated_by IS NOT NULL AND generated_by NOT REGEXP '^[0-9]+$';

-- Step 3: Change the column type
ALTER TABLE reports MODIFY COLUMN generated_by BIGINT UNSIGNED;

-- Step 4: Re-add the foreign key constraint
ALTER TABLE reports 
ADD CONSTRAINT fk_reports_generated_by 
FOREIGN KEY (generated_by) REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE;

-- Verify the fix
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND TABLE_NAME = 'reports' 
  AND COLUMN_NAME = 'generated_by';

SELECT 'reports.generated_by column fixed successfully!' as status;

