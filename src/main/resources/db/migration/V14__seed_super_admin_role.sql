-- Ensure SUPER_ADMIN role exists
-- This migration ensures the SUPER_ADMIN role is available in the database

-- Insert SUPER_ADMIN role if it doesn't exist
INSERT INTO roles (id, created_at, updated_at, name) 
SELECT COALESCE((SELECT MAX(id) FROM roles), 0) + 1, NOW(), NOW(), 'SUPER_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'SUPER_ADMIN');

