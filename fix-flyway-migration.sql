-- ENTERPRISE-GRADE: Fix Flyway Migration Issue
-- This script fixes the issue where refresh_tokens table exists but Flyway migration V3 hasn't been marked as applied

-- Option 1: Mark migration V3 as already applied (if table structure matches)
-- Run this if the refresh_tokens table already exists and has the correct structure

INSERT INTO flyway_schema_history (
    installed_rank,
    version,
    description,
    type,
    script,
    checksum,
    installed_by,
    installed_on,
    execution_time,
    success
)
SELECT 
    (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history),
    '3',
    'add refresh tokens table',
    'SQL',
    'V3__add_refresh_tokens_table.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE NOT EXISTS (
    SELECT 1 FROM flyway_schema_history WHERE version = '3'
);

-- Option 2: If you want to drop and recreate (USE WITH CAUTION - will lose data)
-- Uncomment the following lines if you want to drop the table and let Flyway recreate it:
-- DROP TABLE IF EXISTS refresh_tokens;
-- DELETE FROM flyway_schema_history WHERE version = '3';

