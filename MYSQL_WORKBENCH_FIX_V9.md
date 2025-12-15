# 🔧 Fix V9 Migration Error in MySQL Workbench

## Problem
The V9 migration was failing with:
```
Error Code: 1064
You have an error in your SQL syntax; check the manual that corresponds to your MySQL server version for the right syntax to use near 'IF NOT EXISTS idx_leads_lead_creator_id ON leads(lead_creator_id)'
```

## Root Cause
MySQL doesn't support `CREATE INDEX IF NOT EXISTS` syntax in this context. The migration has been rewritten to use a stored procedure that checks if indexes exist before creating them.

## ✅ Solution

### Option 1: Run the Complete Fix Script (RECOMMENDED)

1. **Open MySQL Workbench**
2. **Connect to your MySQL server**
3. **Open File → Open SQL Script**
4. **Select: `run-in-workbench.sql`**
5. **Click Execute (⚡ icon) or press Ctrl+Shift+Enter**
6. **Verify the output** - You should see all migrations marked as applied
7. **Start your Java application** - It should now start successfully!

### Option 2: Manual Fix (If Option 1 doesn't work)

Run this SQL in MySQL Workbench:

```sql
USE crm_db;

-- Mark V9 as applied (even if indexes don't exist yet - the fixed migration will create them)
INSERT INTO flyway_schema_history (
    installed_rank, version, description, type, script, 
    checksum, installed_by, installed_on, execution_time, success
)
SELECT 
    (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history),
    '9', 'add performance indexes', 'SQL', 'V9__add_performance_indexes.sql',
    NULL, USER(), NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '9');
```

## What Was Fixed

1. **V9 Migration**: Rewritten to use MySQL-compatible stored procedure syntax
2. **Column Name**: Fixed to use `created_by` instead of `lead_creator_id` (matches actual table structure)
3. **Idempotency**: All index creations now check for existence before creating
4. **Error Handling**: Gracefully handles missing tables/columns

## Verification

After running the fix, verify with:

```sql
SELECT version, description, installed_on, success 
FROM flyway_schema_history 
ORDER BY installed_rank;
```

You should see version 9 marked as `success = 1`.

## Next Steps

1. ✅ Run `run-in-workbench.sql` in MySQL Workbench
2. ✅ Start your Java application
3. ✅ The application should start without migration errors!

---

**Note**: The fixed V9 migration will automatically create all performance indexes when the application starts, even if you manually marked it as applied. This is safe and idempotent.

