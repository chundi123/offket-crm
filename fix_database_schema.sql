-- Fix Database Schema Issues
-- Run this in MySQL Workbench

USE crm_db;

-- Fix 1: Remove incorrect foreign key constraint on reports.generated_by
-- The generated_by column is VARCHAR but has a FK to users.id (BIGINT)
ALTER TABLE reports 
DROP FOREIGN KEY IF EXISTS fk_reports_generated_by;

-- Fix 2: Check and fix ai_deal_probabilities.deal_id foreign key
-- First, check if the constraint exists and remove it
SET @constraint_name = (
    SELECT CONSTRAINT_NAME 
    FROM information_schema.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = 'crm_db' 
      AND TABLE_NAME = 'ai_deal_probabilities' 
      AND COLUMN_NAME = 'deal_id'
      AND REFERENCED_TABLE_NAME IS NOT NULL
    LIMIT 1
);

SET @sql = IF(@constraint_name IS NOT NULL, 
    CONCAT('ALTER TABLE ai_deal_probabilities DROP FOREIGN KEY ', @constraint_name), 
    'SELECT "No foreign key constraint found" as message');
    
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Fix 3: Ensure deal_id column in ai_deal_probabilities is BIGINT
ALTER TABLE ai_deal_probabilities 
MODIFY COLUMN deal_id BIGINT;

-- Fix 4: Re-add the foreign key constraint with correct types
ALTER TABLE ai_deal_probabilities 
ADD CONSTRAINT fk_ai_deal_probabilities_deal_id 
FOREIGN KEY (deal_id) REFERENCES deals(id) ON DELETE CASCADE;

-- Verify fixes
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_TYPE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND (
    (TABLE_NAME = 'reports' AND COLUMN_NAME = 'generated_by') OR
    (TABLE_NAME = 'ai_deal_probabilities' AND COLUMN_NAME = 'deal_id')
  );

