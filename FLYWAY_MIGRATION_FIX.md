# FLYWAY MIGRATION FIX - Complete Solution

## Problem
Multiple Flyway migrations are failing because tables/columns already exist in the database, but Flyway's schema history doesn't show them as applied.

## Solution Applied

All migrations (V3, V4, V5, V6, V8) have been updated to be **idempotent** - they check if tables/columns exist before creating them.

## Quick Fix Options

### Option 1: Mark Migrations as Applied (FASTEST - Recommended)

Run this SQL in your MySQL database:

```sql
USE crm_db;

-- Mark V3 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '3', 'add refresh tokens table', 'SQL', 'V3__add_refresh_tokens_table.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '3');

-- Mark V4 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '4', 'add token blacklist table', 'SQL', 'V4__add_token_blacklist_table.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'token_blacklist')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '4');

-- Mark V5 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '5', 'create ai lead scores table', 'SQL', 'V5__create_ai_lead_scores_table.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ai_lead_scores')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '5');

-- Mark V6 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '6', 'create whatsapp tables', 'SQL', 'V6__create_whatsapp_tables.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'whatsapp_accounts')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '6');

-- Mark V8 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '8', 'add oauth support', 'SQL', 'V8__add_oauth_support.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'oauth_provider')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '8');

-- Mark V9 as applied
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history), '9', 'add performance indexes', 'SQL', 'V9__add_performance_indexes.sql', NULL, USER(), NOW(), 0, 1
WHERE EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_lead_creator_id')
AND NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '9');
```

**Or use the provided script:**
```bash
mysql -u root -p crm_db < fix-all-flyway-migrations.sql
```

### Option 2: Use Idempotent Migrations (Automatic)

The migration files have been updated to be idempotent. Simply restart your application - the migrations will check if tables exist and skip creation if they do.

**Note:** If you get errors about stored procedures, you may need to use Option 1 instead.

## Files Updated

1. ✅ `V3__add_refresh_tokens_table.sql` - Made idempotent
2. ✅ `V4__add_token_blacklist_table.sql` - Made idempotent
3. ✅ `V5__create_ai_lead_scores_table.sql` - Made idempotent
4. ✅ `V6__create_whatsapp_tables.sql` - Made idempotent
5. ✅ `V8__add_oauth_support.sql` - Made idempotent
6. ✅ `V9__add_performance_indexes.sql` - Already idempotent (uses IF NOT EXISTS)

## After Fix

Once you've run the SQL fix or restarted with idempotent migrations, your application should start successfully.

---

**END OF FIX GUIDE**

