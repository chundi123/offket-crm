-- Fix Flyway Schema History
-- Run this SQL script to repair the Flyway schema history table

USE crm_db;

-- Check current Flyway schema history
SELECT * FROM flyway_schema_history ORDER BY installed_rank;

-- Option 1: Mark failed migrations as successful (if they actually completed)
UPDATE flyway_schema_history 
SET success = 1 
WHERE success = 0 AND version = '2';

-- Option 2: Delete failed migration records (if you want to re-run them)
-- DELETE FROM flyway_schema_history WHERE success = 0;

-- Option 3: Repair all failed migrations
UPDATE flyway_schema_history 
SET success = 1 
WHERE success = 0;

-- Verify the fix
SELECT * FROM flyway_schema_history ORDER BY installed_rank;

