# Quick Fix: Database Migration for OAuth2

## Problem
The backend is failing to start because the database is missing OAuth2 columns:
```
Schema-validation: missing column [oauth_name] in table [users]
```

## Solution

You have **3 options** to fix this:

### Option 1: Run SQL Script Manually (Recommended)

1. Open MySQL command line or MySQL Workbench
2. Connect to your database (`crm_db`)
3. Run the SQL script: `RUN_OAUTH_MIGRATION.sql`
   ```bash
   mysql -u root -p crm_db < RUN_OAUTH_MIGRATION.sql
   ```
   Or copy-paste the contents into MySQL Workbench

### Option 2: Enable Flyway (Automatic)

Flyway is now enabled in `application.yml`. The migration should run automatically on next startup.

**If it still fails**, you may need to:
1. Check Flyway schema history table exists
2. Or manually run the SQL first (Option 1)

### Option 3: Use Simple SQL (If Option 1 doesn't work)

Run this directly in MySQL:

```sql
USE crm_db;

ALTER TABLE users MODIFY COLUMN password VARCHAR(255) NULL;
ALTER TABLE users ADD COLUMN oauth_provider VARCHAR(50) NULL;
ALTER TABLE users ADD COLUMN oauth_provider_id VARCHAR(255) NULL;
ALTER TABLE users ADD COLUMN oauth_name VARCHAR(255) NULL;
ALTER TABLE users ADD COLUMN oauth_picture_url VARCHAR(500) NULL;
CREATE INDEX idx_users_oauth ON users(oauth_provider, oauth_provider_id);
```

**Note**: If columns already exist, you'll get errors - that's okay, just ignore them.

## After Running Migration

1. Restart the backend:
   ```bash
   mvn spring-boot:run
   ```

2. Verify it starts successfully - you should see:
   ```
   Started CrmApplication
   ```

3. Test health endpoint:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

## Verification

Check if columns were added:
```sql
DESCRIBE users;
```

You should see:
- `oauth_provider`
- `oauth_provider_id`
- `oauth_name`
- `oauth_picture_url`

