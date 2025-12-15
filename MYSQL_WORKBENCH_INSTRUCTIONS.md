# MySQL Workbench Instructions - Before Running Java Application

## Quick Steps

### Step 1: Open MySQL Workbench
1. Launch MySQL Workbench
2. Connect to your MySQL server (usually `localhost:3306`)

### Step 2: Open the SQL Script
1. In MySQL Workbench, go to **File → Open SQL Script**
2. Navigate to: `C:\Users\CHANR\Downloads\crm\run-in-workbench.sql`
3. Click **Open**

### Step 3: Run the Script
1. Make sure you're connected to the correct database
2. Click the **Execute** button (⚡ lightning bolt icon) or press `Ctrl+Shift+Enter`
3. Wait for "Query OK" messages

### Step 4: Verify
You should see output showing:
- Which migrations were marked as applied
- Current Flyway version (should be 9 or higher)

### Step 5: Start Java Application
Now you can run your Spring Boot application - it should start without migration errors!

---

## What This Script Does

This script marks existing database tables/columns as already migrated in Flyway's history table. This prevents Flyway from trying to create tables that already exist.

**It's safe to run multiple times** - it only inserts records if:
- The table/column exists in the database
- The migration hasn't been recorded in Flyway history yet

---

## Alternative: Manual SQL

If you prefer to run SQL manually, copy and paste this into MySQL Workbench:

```sql
USE crm_db;

-- Check current Flyway status
SELECT version, description, installed_on, success 
FROM flyway_schema_history 
ORDER BY installed_rank;

-- Then run the INSERT statements from run-in-workbench.sql
```

---

## Troubleshooting

**If you get "Table doesn't exist" error:**
- Make sure you're connected to the `crm_db` database
- Run: `USE crm_db;` first

**If migrations still fail:**
- Check which tables exist: `SHOW TABLES;`
- Check Flyway history: `SELECT * FROM flyway_schema_history;`
- The idempotent migrations should handle it automatically on next startup

---

**After running this script, your Java application should start successfully!** ✅

