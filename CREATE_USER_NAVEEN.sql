-- Create user naveen@crm.com if it doesn't exist
USE crm_db;

-- Check if user exists
SELECT id, username, email, active FROM users WHERE email = 'naveen@crm.com';

-- If user doesn't exist, create it
-- Note: Password will be hashed using BCrypt
-- The password 'naveen@123' needs to be hashed
-- For now, use the default admin or register through the UI

-- To create the user properly, you should:
-- 1. Use the registration endpoint in the frontend, OR
-- 2. Use the default admin credentials first

-- Default Admin Credentials:
-- Email: admin@offket.com
-- Password: admin123

