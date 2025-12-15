-- ============================================
-- COMPLETE DATABASE FIX SCRIPT
-- Run this in MySQL Workbench to fix ALL errors
-- ============================================

USE crm_db;

-- ============================================
-- Fix 1: ai_lead_scores.lead_id
-- ============================================
SET @fk_name = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'ai_lead_scores'
  AND COLUMN_NAME = 'lead_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql = IF(@fk_name IS NOT NULL,
    CONCAT('ALTER TABLE ai_lead_scores DROP FOREIGN KEY ', @fk_name),
    'SELECT "FK on ai_lead_scores.lead_id does not exist" as message');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

ALTER TABLE ai_lead_scores MODIFY COLUMN lead_id BIGINT NOT NULL;
ALTER TABLE ai_lead_scores 
ADD CONSTRAINT fk_ai_lead_scores_lead 
FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE;

-- ============================================
-- Fix 2: automation_rules.created_by_user_id
-- ============================================
SET @fk_name2 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name2
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'automation_rules'
  AND COLUMN_NAME = 'created_by_user_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql2 = IF(@fk_name2 IS NOT NULL,
    CONCAT('ALTER TABLE automation_rules DROP FOREIGN KEY ', @fk_name2),
    'SELECT "FK on automation_rules.created_by_user_id does not exist" as message');

PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

ALTER TABLE automation_rules MODIFY COLUMN created_by_user_id BIGINT;
ALTER TABLE automation_rules 
ADD CONSTRAINT fk_automation_rules_user 
FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;

-- ============================================
-- Fix 3: leads.created_by_id
-- ============================================
SET @fk_name3 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name3
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'leads'
  AND COLUMN_NAME = 'created_by_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql3 = IF(@fk_name3 IS NOT NULL,
    CONCAT('ALTER TABLE leads DROP FOREIGN KEY ', @fk_name3),
    'SELECT "FK on leads.created_by_id does not exist" as message');

PREPARE stmt3 FROM @sql3;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;

ALTER TABLE leads MODIFY COLUMN created_by_id BIGINT NOT NULL;
ALTER TABLE leads 
ADD CONSTRAINT fk_leads_created_by 
FOREIGN KEY (created_by_id) REFERENCES users(id) ON DELETE CASCADE;

-- ============================================
-- Fix 4: refresh_tokens.user_id
-- ============================================
SET @fk_name4 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name4
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'refresh_tokens'
  AND COLUMN_NAME = 'user_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql4 = IF(@fk_name4 IS NOT NULL,
    CONCAT('ALTER TABLE refresh_tokens DROP FOREIGN KEY ', @fk_name4),
    'SELECT "FK on refresh_tokens.user_id does not exist" as message');

PREPARE stmt4 FROM @sql4;
EXECUTE stmt4;
DEALLOCATE PREPARE stmt4;

ALTER TABLE refresh_tokens MODIFY COLUMN user_id BIGINT NOT NULL;
ALTER TABLE refresh_tokens 
ADD CONSTRAINT fk_refresh_tokens_user 
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- ============================================
-- Verify all fixes
-- ============================================
SELECT 'All database foreign key fixes applied successfully!' as status;
SELECT 'You can now start the backend application.' as next_step;

