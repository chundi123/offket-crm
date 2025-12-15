-- Verify that the reports.generated_by column is now correctly set to BIGINT
USE crm_db;

SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_KEY
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'crm_db' 
  AND TABLE_NAME = 'reports' 
  AND COLUMN_NAME = 'generated_by';

-- Check if the foreign key constraint exists
SELECT 
    CONSTRAINT_NAME,
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'reports'
  AND COLUMN_NAME = 'generated_by'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

