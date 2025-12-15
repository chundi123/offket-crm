-- Complete Fix for All Database Schema Errors
-- Run this in MySQL Workbench to fix ALL foreign key constraint errors

USE crm_db;

-- ============================================
-- Fix 1: reports.generated_by
-- ============================================
SET @fk_name = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'reports'
  AND CONSTRAINT_NAME = 'fk_reports_generated_by'
LIMIT 1;

SET @sql = IF(@fk_name IS NOT NULL,
    CONCAT('ALTER TABLE reports DROP FOREIGN KEY ', @fk_name),
    'SELECT "FK fk_reports_generated_by does not exist" as message');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Fix the column type if it's not BIGINT
ALTER TABLE reports MODIFY COLUMN generated_by BIGINT UNSIGNED;

-- Re-add the foreign key constraint
ALTER TABLE reports 
ADD CONSTRAINT fk_reports_generated_by 
FOREIGN KEY (generated_by) REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE;

-- ============================================
-- Fix 2: ai_deal_probabilities.deal_id
-- ============================================
SET @fk_name2 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name2
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'ai_deal_probabilities'
  AND COLUMN_NAME = 'deal_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql2 = IF(@fk_name2 IS NOT NULL,
    CONCAT('ALTER TABLE ai_deal_probabilities DROP FOREIGN KEY ', @fk_name2),
    'SELECT "FK on ai_deal_probabilities.deal_id does not exist" as message');

PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

ALTER TABLE ai_deal_probabilities MODIFY COLUMN deal_id BIGINT NOT NULL;
ALTER TABLE ai_deal_probabilities 
ADD CONSTRAINT fk_ai_deal_prob_deal 
FOREIGN KEY (deal_id) REFERENCES deals(id) ON DELETE CASCADE;

-- ============================================
-- Fix 3: ai_lead_scores.lead_id
-- ============================================
SET @fk_name3 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name3
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'ai_lead_scores'
  AND COLUMN_NAME = 'lead_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql3 = IF(@fk_name3 IS NOT NULL,
    CONCAT('ALTER TABLE ai_lead_scores DROP FOREIGN KEY ', @fk_name3),
    'SELECT "FK on ai_lead_scores.lead_id does not exist" as message');

PREPARE stmt3 FROM @sql3;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;

ALTER TABLE ai_lead_scores MODIFY COLUMN lead_id BIGINT NOT NULL;
ALTER TABLE ai_lead_scores 
ADD CONSTRAINT fk_ai_lead_scores_lead 
FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE;

-- ============================================
-- Fix 4: automation_rules.created_by_user_id
-- ============================================
SET @fk_name4 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name4
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'automation_rules'
  AND COLUMN_NAME = 'created_by_user_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql4 = IF(@fk_name4 IS NOT NULL,
    CONCAT('ALTER TABLE automation_rules DROP FOREIGN KEY ', @fk_name4),
    'SELECT "FK on automation_rules.created_by_user_id does not exist" as message');

PREPARE stmt4 FROM @sql4;
EXECUTE stmt4;
DEALLOCATE PREPARE stmt4;

ALTER TABLE automation_rules MODIFY COLUMN created_by_user_id BIGINT;
ALTER TABLE automation_rules 
ADD CONSTRAINT fk_automation_rules_user 
FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL;

-- ============================================
-- Fix 5: deals.pipeline_stage_id
-- ============================================
SET @fk_name5 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name5
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'deals'
  AND COLUMN_NAME = 'pipeline_stage_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql5 = IF(@fk_name5 IS NOT NULL,
    CONCAT('ALTER TABLE deals DROP FOREIGN KEY ', @fk_name5),
    'SELECT "FK on deals.pipeline_stage_id does not exist" as message');

PREPARE stmt5 FROM @sql5;
EXECUTE stmt5;
DEALLOCATE PREPARE stmt5;

ALTER TABLE deals MODIFY COLUMN pipeline_stage_id BIGINT;
ALTER TABLE deals 
ADD CONSTRAINT fk_deals_pipeline_stage 
FOREIGN KEY (pipeline_stage_id) REFERENCES deal_pipeline_stages(id) ON DELETE SET NULL;

-- ============================================
-- Fix 6: leads.created_by_id
-- ============================================
SET @fk_name6 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name6
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'leads'
  AND COLUMN_NAME = 'created_by_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql6 = IF(@fk_name6 IS NOT NULL,
    CONCAT('ALTER TABLE leads DROP FOREIGN KEY ', @fk_name6),
    'SELECT "FK on leads.created_by_id does not exist" as message');

PREPARE stmt6 FROM @sql6;
EXECUTE stmt6;
DEALLOCATE PREPARE stmt6;

ALTER TABLE leads MODIFY COLUMN created_by_id BIGINT;
ALTER TABLE leads 
ADD CONSTRAINT fk_leads_created_by 
FOREIGN KEY (created_by_id) REFERENCES users(id) ON DELETE SET NULL;

-- ============================================
-- Fix 7: refresh_tokens.user_id
-- ============================================
SET @fk_name7 = NULL;
SELECT CONSTRAINT_NAME INTO @fk_name7
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'crm_db'
  AND TABLE_NAME = 'refresh_tokens'
  AND COLUMN_NAME = 'user_id'
  AND REFERENCED_TABLE_NAME IS NOT NULL
LIMIT 1;

SET @sql7 = IF(@fk_name7 IS NOT NULL,
    CONCAT('ALTER TABLE refresh_tokens DROP FOREIGN KEY ', @fk_name7),
    'SELECT "FK on refresh_tokens.user_id does not exist" as message');

PREPARE stmt7 FROM @sql7;
EXECUTE stmt7;
DEALLOCATE PREPARE stmt7;

ALTER TABLE refresh_tokens MODIFY COLUMN user_id BIGINT NOT NULL;
ALTER TABLE refresh_tokens 
ADD CONSTRAINT fk_refresh_tokens_user 
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- ============================================
-- Success Message
-- ============================================
SELECT 'All database schema fixes applied successfully!' as status;
