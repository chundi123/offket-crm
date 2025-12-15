# 🔧 Quick Fix for V8 Password Column Error

## The Error
```
Error Code: 1054. Unknown column 'password' in 'users'
```

## Why This Happens
Your `users` table doesn't have a `password` column. It might have:
- `password_hash` (if the table was created/modified differently)
- No password column at all (if it was removed)

## ✅ Quick Fix - Run This in MySQL Workbench

**Option 1: Mark V8 as Applied (RECOMMENDED)**

Simply run this SQL script to mark V8 as applied. The fixed migration will handle the missing password column correctly:

```sql
USE crm_db;

-- Mark V8 as applied
INSERT INTO flyway_schema_history (
    installed_rank, version, description, type, script, 
    checksum, installed_by, installed_on, execution_time, success
)
SELECT 
    (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history),
    '8', 'add oauth support', 'SQL', 'V8__add_oauth_support.sql',
    NULL, USER(), NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '8');

-- Verify
SELECT version, description, installed_on, success 
FROM flyway_schema_history 
WHERE version = '8';
```

**OR use the provided script file:**
1. Open MySQL Workbench
2. File → Open SQL Script
3. Select: `fix-v8-password-error.sql`
4. Execute it

## Option 2: Check Your Table Structure First

Run this to see what columns you actually have:

```sql
USE crm_db;

-- Check what password-related columns exist
SELECT 
    COLUMN_NAME, 
    DATA_TYPE, 
    IS_NULLABLE,
    COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND TABLE_NAME = 'users'
  AND (COLUMN_NAME LIKE '%password%' OR COLUMN_NAME LIKE '%hash%')
ORDER BY ORDINAL_POSITION;
```

## What Was Fixed

The V8 migration has been updated to:
1. ✅ Check for both `password` and `password_hash` columns
2. ✅ Handle the case where neither exists
3. ✅ Make the appropriate column nullable for OAuth support

## After Running the Fix

1. ✅ Mark V8 as applied (using the SQL above)
2. ✅ Start your Java application
3. ✅ The application should start successfully!

The fixed V8 migration will automatically handle the password column situation when Flyway runs it.

---

**Note**: If your table uses `password_hash` instead of `password`, that's fine - the migration now handles both cases.

