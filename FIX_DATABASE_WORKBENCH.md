# How to Fix Database Password Column Issue in MySQL Workbench

## Step-by-Step Instructions

### Step 1: Connect to Your Database
1. Open **MySQL Workbench**
2. Connect to your MySQL server:
   - Host: `localhost`
   - Port: `3306`
   - Username: `root`
   - Password: `chandra@123`
   - Database: `crm_db`

### Step 2: Check Current Table Structure
Run this query to see the current structure of the `users` table:

```sql
DESCRIBE users;
```

OR

```sql
SHOW COLUMNS FROM users;
```

### Step 3: Check What Column Name Exists
Look at the output. You'll see either:
- Column name: `password` 
- Column name: `password_hash`

### Step 4: Fix Based on What You Find

#### Option A: If the column is named `password` (needs to be `password_hash`)

Run this SQL to rename the column:

```sql
ALTER TABLE users 
CHANGE COLUMN password password_hash VARCHAR(255) NOT NULL;
```

#### Option B: If the column is named `password_hash` but has issues

Check if it allows NULL values:

```sql
ALTER TABLE users 
MODIFY COLUMN password_hash VARCHAR(255) NOT NULL;
```

#### Option C: If the column doesn't exist at all

Add the column:

```sql
ALTER TABLE users 
ADD COLUMN password_hash VARCHAR(255) NOT NULL AFTER email;
```

### Step 5: Verify the Fix
Run this to confirm:

```sql
DESCRIBE users;
```

You should see:
- Column name: `password_hash`
- Type: `varchar(255)`
- Null: `NO`
- Default: `NULL` (or no default)

### Step 6: Test the Application
1. Restart your Spring Boot application
2. Try registering a new user
3. The error should be gone!

---

## Alternative: Quick Fix SQL Script

If you want to do it all at once, run this complete script:

```sql
-- Connect to your database first
USE crm_db;

-- Check if password column exists and rename it
-- If password_hash already exists, this will give an error (which is fine)
ALTER TABLE users 
CHANGE COLUMN password password_hash VARCHAR(255) NOT NULL;

-- Verify
DESCRIBE users;
```

---

## If You Get Errors

### Error: "Duplicate column name 'password_hash'"
This means both `password` and `password_hash` exist. Run:

```sql
-- First, check what data is in password column
SELECT id, username, email, password, password_hash FROM users LIMIT 5;

-- If password_hash is empty, copy data from password
UPDATE users SET password_hash = password WHERE password_hash IS NULL OR password_hash = '';

-- Then drop the old password column
ALTER TABLE users DROP COLUMN password;
```

### Error: "Column 'password' doesn't exist"
This means the column is already named `password_hash`. You're good! Just verify:

```sql
DESCRIBE users;
```

---

## Complete Database Schema Check

To see all columns in the users table:

```sql
SELECT 
    COLUMN_NAME, 
    DATA_TYPE, 
    IS_NULLABLE, 
    COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND TABLE_NAME = 'users'
ORDER BY ORDINAL_POSITION;
```

This will show you exactly what columns exist and their properties.

