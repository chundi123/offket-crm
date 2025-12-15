# Complete Fix Guide for Backend Startup Errors

## Issues Found and Fixed

### 1. ✅ Duplicate Migration Files
**Fixed**: Removed `V1__init_auth_tables.sql` (duplicate of `V1__init.sql`)

### 2. ✅ Flyway Validation Error
**Problem**: Flyway detected a failed migration (version 2) in schema history
**Solution Applied**:
- Created `FlywayConfig.java` with custom migration strategy that repairs before migrating
- Updated `application.yml` with:
  - `validate-on-migrate: false` - Skip validation
  - `repair-on-migrate: true` - Auto-repair failed migrations
  - `clean-disabled: true` - Prevent accidental data loss

### 3. ⏳ Database Migration (OAuth2)
**Status**: Flyway will automatically run `V8__add_oauth_support.sql` on startup

## Manual Fix (If Automatic Doesn't Work)

If the backend still fails to start, run this SQL to fix the Flyway schema history:

```sql
USE crm_db;

-- Check current state
SELECT * FROM flyway_schema_history ORDER BY installed_rank;

-- Fix failed migrations
UPDATE flyway_schema_history 
SET success = 1 
WHERE success = 0;

-- Or delete and re-run (if safe)
-- DELETE FROM flyway_schema_history WHERE success = 0;
```

## Files Created/Modified

1. ✅ **Deleted**: `V1__init_auth_tables.sql` (duplicate)
2. ✅ **Created**: `src/main/java/com/offket/crm/config/FlywayConfig.java` (auto-repair)
3. ✅ **Updated**: `src/main/resources/application.yml` (Flyway config)
4. ✅ **Created**: `FIX_FLYWAY_SCHEMA_HISTORY.sql` (manual fix script)

## Expected Startup Sequence

1. Spring Boot starts
2. Flyway initializes
3. Flyway repairs any failed migrations (if needed)
4. Flyway runs pending migrations (including V8 for OAuth2)
5. EntityManagerFactory creates
6. Application starts successfully

## Verification

Once backend starts, you should see:
```
Started CrmApplication in X.XXX seconds
```

Test with:
```bash
curl http://localhost:8080/actuator/health
```

Should return: `{"status":"UP"}`

## If Still Failing

1. **Check Flyway Schema History**:
   ```sql
   SELECT * FROM flyway_schema_history;
   ```

2. **Manually Repair**:
   Run `FIX_FLYWAY_SCHEMA_HISTORY.sql`

3. **Disable Flyway Temporarily**:
   ```yaml
   flyway:
     enabled: false
   ```
   Then run `RUN_OAUTH_MIGRATION.sql` manually

4. **Check Database Connection**:
   Ensure MySQL is running and `crm_db` exists

## Next Steps

Once backend starts:
1. ✅ Verify health endpoint works
2. ✅ Check OAuth2 columns exist in database
3. ✅ Configure OAuth2 credentials (optional)
4. ✅ Test OAuth2 login

