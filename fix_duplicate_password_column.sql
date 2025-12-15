-- Fix duplicate password columns in users table
-- Run this in MySQL Workbench

USE crm_db;

-- Step 1: Check what columns exist
DESCRIBE users;

-- Step 2: Check if password_hash has data
SELECT 
    COUNT(*) as total_users,
    COUNT(password) as has_password,
    COUNT(password_hash) as has_password_hash
FROM users;

-- Step 3: If password_hash is empty, copy data from password
UPDATE users 
SET password_hash = password 
WHERE (password_hash IS NULL OR password_hash = '') 
  AND password IS NOT NULL 
  AND password != '';

-- Step 4: Verify the copy worked
SELECT id, username, email, 
       CASE WHEN password IS NOT NULL THEN 'Has password' ELSE 'No password' END as password_status,
       CASE WHEN password_hash IS NOT NULL THEN 'Has password_hash' ELSE 'No password_hash' END as password_hash_status
FROM users 
LIMIT 5;

-- Step 5: Drop the old password column
ALTER TABLE users DROP COLUMN password;

-- Step 6: Verify final structure
DESCRIBE users;

