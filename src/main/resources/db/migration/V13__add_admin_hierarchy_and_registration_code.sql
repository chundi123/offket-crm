-- Add admin hierarchy and registration code support
-- This allows admins to have sales/support users under them
-- And provides registration codes for admins
-- IDEMPOTENT: Checks if columns exist before adding them

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS add_admin_hierarchy_columns()
BEGIN
    DECLARE parent_admin_exists INT DEFAULT 0;
    DECLARE registration_code_exists INT DEFAULT 0;
    DECLARE storage_used_exists INT DEFAULT 0;
    DECLARE index_exists INT DEFAULT 0;
    DECLARE fk_exists INT DEFAULT 0;
    
    -- Check if parent_admin_id column exists
    SELECT COUNT(*) INTO parent_admin_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'users'
    AND column_name = 'parent_admin_id';
    
    -- Check if registration_code column exists
    SELECT COUNT(*) INTO registration_code_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'users'
    AND column_name = 'registration_code';
    
    -- Check if storage_used_mb column exists
    SELECT COUNT(*) INTO storage_used_exists
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
    AND table_name = 'users'
    AND column_name = 'storage_used_mb';
    
    -- Add parent_admin_id if it doesn't exist
    IF parent_admin_exists = 0 THEN
        ALTER TABLE users ADD COLUMN parent_admin_id BIGINT NULL;
    END IF;
    
    -- Add index if it doesn't exist
    SELECT COUNT(*) INTO index_exists
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
    AND table_name = 'users'
    AND index_name = 'idx_users_parent_admin';
    
    IF index_exists = 0 THEN
        ALTER TABLE users ADD INDEX idx_users_parent_admin (parent_admin_id);
    END IF;
    
    -- Add registration_code if it doesn't exist
    IF registration_code_exists = 0 THEN
        ALTER TABLE users ADD COLUMN registration_code VARCHAR(50) NULL;
        ALTER TABLE users ADD UNIQUE INDEX idx_users_registration_code (registration_code);
    END IF;
    
    -- Add storage_used_mb if it doesn't exist
    IF storage_used_exists = 0 THEN
        ALTER TABLE users ADD COLUMN storage_used_mb BIGINT DEFAULT 0;
    END IF;
    
    -- Add foreign key constraint if it doesn't exist
    SELECT COUNT(*) INTO fk_exists
    FROM information_schema.table_constraints
    WHERE table_schema = DATABASE()
    AND table_name = 'users'
    AND constraint_name = 'fk_users_parent_admin';
    
    IF fk_exists = 0 THEN
        ALTER TABLE users 
        ADD CONSTRAINT fk_users_parent_admin 
        FOREIGN KEY (parent_admin_id) REFERENCES users(id) ON DELETE SET NULL;
    END IF;
    
    -- Update existing admins to have registration codes (if they don't have one)
    UPDATE users u
    SET registration_code = CONCAT('ADMIN-', LPAD(u.id, 6, '0'), '-', SUBSTRING(MD5(CONCAT(u.id, u.email)), 1, 8))
    WHERE u.id IN (
        SELECT ur.user_id 
        FROM user_roles ur 
        JOIN roles r ON ur.role_id = r.id 
        WHERE r.name = 'ADMIN'
    ) 
    AND (registration_code IS NULL OR registration_code = '');
END$$

DELIMITER ;

-- Execute the procedure
CALL add_admin_hierarchy_columns();

-- Clean up
DROP PROCEDURE IF EXISTS add_admin_hierarchy_columns;

