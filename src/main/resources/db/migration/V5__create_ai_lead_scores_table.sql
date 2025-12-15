-- ENTERPRISE-GRADE: Idempotent migration - handles case where table already exists
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS create_ai_lead_scores_if_not_exists()
BEGIN
    DECLARE table_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO table_count
    FROM information_schema.tables
    WHERE table_schema = DATABASE()
    AND table_name = 'ai_lead_scores';
    
    IF table_count = 0 THEN
        CREATE TABLE ai_lead_scores (
            id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            created_by BIGINT UNSIGNED DEFAULT NULL,
            lead_id BIGINT UNSIGNED NOT NULL,
            score DECIMAL(5,2) NOT NULL,
            confidence DECIMAL(5,2) NOT NULL,
            factors TEXT,
            model_version VARCHAR(50) NOT NULL,
            INDEX idx_lead_id (lead_id),
            INDEX idx_score (score),
            INDEX idx_created_by (created_by),
            FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE,
            FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
        ) ENGINE=InnoDB;
    END IF;
END$$

DELIMITER ;

CALL create_ai_lead_scores_if_not_exists();
DROP PROCEDURE IF EXISTS create_ai_lead_scores_if_not_exists;