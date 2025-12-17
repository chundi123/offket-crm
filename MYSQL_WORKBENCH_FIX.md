# Fix Flyway Migration in MySQL Workbench

## Quick Fix Steps:

### Step 1: Open MySQL Workbench
1. Open MySQL Workbench
2. Connect to your database server (localhost:3306)
3. Select the `crm_db` database

### Step 2: Run the Fix Script
1. Open a new SQL tab (File → New Query Tab or press `Ctrl+T`)
2. Copy and paste this SQL:

```sql
-- Check current migration status
SELECT * FROM flyway_schema_history WHERE version = '12';

-- Mark migration as successful (if it exists)
UPDATE flyway_schema_history 
SET success = 1, execution_time = 0
WHERE version = '12';

-- Verify the fix
SELECT * FROM flyway_schema_history WHERE version = '12';
```

3. Click the Execute button (lightning bolt icon) or press `Ctrl+Enter`
4. Check the results - you should see 1 row affected

### Step 3: Verify
- The SELECT query should show version '12' with `success = 1`
- If UPDATE returns "0 rows affected", the migration might not be in history yet

### Step 4: Restart Application
- After running the SQL, restart your Spring Boot application
- The application should start successfully now

---

## Alternative: If UPDATE doesn't work

If the UPDATE returns 0 rows, run this instead:

```sql
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
SELECT 
    COALESCE(MAX(installed_rank), 0) + 1,
    '12',
    'fix token blacklist expiry date',
    'SQL',
    'V12__fix_token_blacklist_expiry_date.sql',
    0,
    USER(),
    NOW(),
    0,
    1
FROM flyway_schema_history
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '12');
```

---

**After running this, restart your application and it should work!** ✅

