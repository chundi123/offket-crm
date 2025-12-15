-- Check if user exists and create if needed
USE crm_db;

-- Check existing users
SELECT id, username, email, active, created_at FROM users;

-- If naveen@crm.com doesn't exist, you can create it
-- But first, try logging in with the default admin:
-- Email: admin@offket.com
-- Password: admin123

