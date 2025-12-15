# QUICK FIX: Flyway Migration Error

## Problem
The `refresh_tokens` table already exists in your database, but Flyway's migration history shows version 2, so it's trying to run migration V3 which fails because the table already exists.

## Solution (Choose One)

### Option 1: Mark Migration as Applied (FASTEST - Recommended)

Run this SQL in your MySQL database:

```sql
USE crm_db;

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
```

Then restart your application.

### Option 2: Drop and Recreate (Use if Option 1 doesn't work)

**WARNING: This will delete all data in refresh_tokens table!**

```sql
USE crm_db;

DROP TABLE IF EXISTS refresh_tokens;
DELETE FROM flyway_schema_history WHERE version = '3';
```

Then restart your application - Flyway will recreate the table.

### Option 3: Use Updated Migration (Already Applied)

The migration file has been updated to be idempotent. Try running the application again - it should handle the existing table gracefully.

---

## After Fix

Once fixed, your application should start successfully. The migration is now idempotent and will handle this case automatically in the future.

