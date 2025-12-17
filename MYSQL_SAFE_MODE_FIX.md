# Fix MySQL Safe Update Mode Error

## Quick Solution (Recommended):

### Run this SQL in MySQL Workbench:

```sql
UPDATE flyway_schema_history 
SET success = 1, execution_time = 0
WHERE version = '12' 
AND installed_rank > 0
LIMIT 1;
```

This works because:
- `installed_rank` is a key column
- `LIMIT 1` makes it safe
- The WHERE clause uses a key column

---

## Alternative: Disable Safe Update Mode

If the above doesn't work, you can temporarily disable safe update mode:

### Step 1: Disable Safe Mode
1. In MySQL Workbench, go to: **Edit → Preferences → SQL Editor**
2. Uncheck: **"Safe Updates"** (rejects UPDATEs and DELETEs with no restrictions)
3. Click **OK**
4. **Reconnect** to your database (right-click connection → "Reconnect")

### Step 2: Run the Original SQL
```sql
UPDATE flyway_schema_history 
SET success = 1, execution_time = 0
WHERE version = '12';
```

### Step 3: Re-enable Safe Mode (Optional)
- Go back to Preferences and re-enable "Safe Updates" if you want

---

## Verify Fix:
```sql
SELECT * FROM flyway_schema_history WHERE version = '12';
```

You should see `success = 1` after running the UPDATE.

---

**After this, restart your Spring Boot application!** ✅

