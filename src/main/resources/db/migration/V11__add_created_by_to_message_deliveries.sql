-- Add missing created_by column to message_deliveries table
-- This column is required because MessageDelivery extends BaseEntity

DELIMITER $$

DROP PROCEDURE IF EXISTS add_created_by_column_if_not_exists$$

CREATE PROCEDURE add_created_by_column_if_not_exists()
BEGIN
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS 
        WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'message_deliveries'
        AND COLUMN_NAME = 'created_by'
    ) THEN
        ALTER TABLE message_deliveries 
        ADD COLUMN created_by BIGINT AFTER metadata;
    END IF;
END$$

CALL add_created_by_column_if_not_exists()$$

DROP PROCEDURE IF EXISTS add_created_by_column_if_not_exists$$

DELIMITER ;

