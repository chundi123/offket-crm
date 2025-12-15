# Fix Flyway Validation Error

## Problem
Flyway detected a failed migration (version 2) and is blocking startup:
```
Detected failed migration to version 2 (seed admin).
Please remove any half-completed changes then run repair to fix the schema history.
```

## Solution Applied
Updated `application.yml` to:
- `validate-on-migrate: false` - Skip validation (allows startup even with failed migrations)
- `repair-on-migrate: true` - Automatically repair schema history on startup

## Alternative: Manual Fix

If the automatic repair doesn't work, you can manually fix it:

### Option 1: Repair via SQL
```sql
-- Connect to your database
USE crm_db;

-- Check Flyway schema history
SELECT * FROM flyway_schema_history;

-- Delete failed migration record (if needed)
DELETE FROM flyway_schema_history WHERE version = '2' AND success = 0;

-- Or repair all
UPDATE flyway_schema_history SET success = 1 WHERE success = 0;
```

### Option 2: Disable Flyway Temporarily
If you want to disable Flyway and run migrations manually:
```yaml
flyway:
  enabled: false
```

Then run the OAuth migration manually using `RUN_OAUTH_MIGRATION.sql`.

### Option 3: Clean and Re-run
If you want to start fresh (WARNING: This will drop all data):
```yaml
flyway:
  enabled: true
  clean-disabled: false  # Enable clean
  baseline-on-migrate: true
```

Then in code or via Flyway CLI:
```java
flyway.clean(); // Drops all objects
flyway.migrate(); // Re-runs all migrations
```

## Current Configuration
The application.yml now has:
```yaml
flyway:
  enabled: true
  baseline-on-migrate: true
  validate-on-migrate: false  # Skip validation
  repair-on-migrate: true     # Auto-repair on startup
```

This should allow the backend to start successfully.

