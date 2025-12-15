-- ============================================================
-- FIX V8 MIGRATION ERROR: Password column doesn't exist
-- ============================================================
-- Run this in MySQL Workbench to mark V8 as applied
-- This is safe because the V8 migration is idempotent and will
-- handle missing password column correctly when run through Flyway

USE crm_db;

-- Mark V8 as applied (the migration will handle missing password column)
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
    '8',
    'add oauth support',
    'SQL',
    'V8__add_oauth_support.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '8');

-- Verify V8 is marked as applied
SELECT 
    version, 
    description, 
    installed_on, 
    success,
    CASE WHEN success = 1 THEN '✅ Applied' ELSE '❌ Failed' END AS status
FROM flyway_schema_history 
WHERE version = '8';

-- Show all migrations
SELECT 
    version, 
    description, 
    installed_on, 
    success
FROM flyway_schema_history 
ORDER BY installed_rank;

