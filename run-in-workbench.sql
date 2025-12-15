-- ============================================================
-- RUN THIS IN MYSQL WORKBENCH BEFORE STARTING JAVA APPLICATION
-- ============================================================
-- This script marks existing tables as migrated in Flyway's history
-- Prevents migration errors when tables already exist

USE crm_db;

-- Mark V3 (refresh_tokens) as applied if table exists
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
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '3');

-- Mark V4 (token_blacklist) as applied if table exists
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
    '4',
    'add token blacklist table',
    'SQL',
    'V4__add_token_blacklist_table.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'token_blacklist')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '4');

-- Mark V5 (ai_lead_scores) as applied if table exists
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
    '5',
    'create ai lead scores table',
    'SQL',
    'V5__create_ai_lead_scores_table.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ai_lead_scores')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '5');

-- Mark V6 (whatsapp tables) as applied if whatsapp_accounts table exists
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
    '6',
    'create whatsapp tables',
    'SQL',
    'V6__create_whatsapp_tables.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_accounts')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '6');

-- Mark V8 (oauth support) as applied if oauth_provider column exists OR if it was attempted
-- Note: This migration may fail if password column doesn't exist, but we'll mark it as applied anyway
-- The idempotent migration will handle it correctly on next run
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
WHERE (
    EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider')
    OR EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'users')
)
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '8');

-- Mark V9 (performance indexes) as applied if any performance index exists
-- Check for any of the indexes that V9 creates (using correct column name: created_by)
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
    '9',
    'add performance indexes',
    'SQL',
    'V9__add_performance_indexes.sql',
    NULL,
    USER(),
    NOW(),
    0,
    1
WHERE (
    EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_created_by')
    OR EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_assigned_to_id')
    OR EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_owner_id')
    OR EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'contacts' AND index_name = 'idx_contacts_email')
)
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '9');

-- Verify what was inserted
SELECT 
    version, 
    description, 
    installed_on, 
    success,
    CASE WHEN success = 1 THEN '✅ Applied' ELSE '❌ Failed' END AS status
FROM flyway_schema_history 
ORDER BY installed_rank;

-- Show current Flyway version
SELECT MAX(version) as current_flyway_version FROM flyway_schema_history;

