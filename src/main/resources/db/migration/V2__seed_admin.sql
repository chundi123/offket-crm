-- Seed default roles and admin user

-- Insert default roles
INSERT INTO roles (id, created_at, updated_at, name) VALUES 
(1, NOW(), NOW(), 'ADMIN'),
(2, NOW(), NOW(), 'SALE'),
(3, NOW(), NOW(), 'SUPPORT');

-- Insert admin user (password is 'admin123')
INSERT INTO users (id, created_at, updated_at, username, email, password, active) VALUES 
(1, NOW(), NOW(), 'admin', 'admin@offket.com', '$2a$10$8K1p/a0dhrxiowP.dnkgNORTWgdEDHn5L2/xjpEWuC.QQv4rKO9jO', TRUE);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);