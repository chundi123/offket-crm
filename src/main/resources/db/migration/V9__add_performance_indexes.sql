-- ENTERPRISE-GRADE: Idempotent Performance Indexes Migration
-- CRITICAL FIX: Adds indexes to improve query performance under load
-- MySQL doesn't support CREATE INDEX IF NOT EXISTS, so we use stored procedure

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS add_performance_indexes_if_not_exists()
BEGIN
    DECLARE index_exists INT DEFAULT 0;
    
    -- Indexes for Leads table
    -- Note: Using created_by (not lead_creator_id) as per V1 migration
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_created_by';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_created_by ON leads(created_by);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_assigned_to_id';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_assigned_to_id ON leads(assigned_to_id);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_status';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_status ON leads(status);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_created_at';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_created_at ON leads(created_at);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_contact_id';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_contact_id ON leads(contact_id);
    END IF;
    
    -- Indexes for Deals table
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_owner_id';
    IF index_exists = 0 THEN
        CREATE INDEX idx_deals_owner_id ON deals(owner_id);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_stage';
    IF index_exists = 0 THEN
        CREATE INDEX idx_deals_stage ON deals(stage);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_created_at';
    IF index_exists = 0 THEN
        CREATE INDEX idx_deals_created_at ON deals(created_at);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_lead_id';
    IF index_exists = 0 THEN
        CREATE INDEX idx_deals_lead_id ON deals(lead_id);
    END IF;
    
    -- Check if pipeline_stage_id column exists before creating index
    SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND column_name = 'pipeline_stage_id';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_pipeline_stage_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_deals_pipeline_stage_id ON deals(pipeline_stage_id);
        END IF;
    END IF;
    
    -- Indexes for Tickets table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'tickets';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_assigned_to_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tickets_assigned_to_id ON tickets(assigned_to_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_status';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tickets_status ON tickets(status);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_priority';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tickets_priority ON tickets(priority);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_created_at';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tickets_created_at ON tickets(created_at);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'tickets' AND column_name = 'customer_id';
        IF index_exists > 0 THEN
            SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
            WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_customer_id';
            IF index_exists = 0 THEN
                CREATE INDEX idx_tickets_customer_id ON tickets(customer_id);
            END IF;
        END IF;
    END IF;
    
    -- Indexes for Tasks table
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'tasks';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tasks' AND index_name = 'idx_tasks_assigned_to_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tasks_assigned_to_id ON tasks(assigned_to_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tasks' AND index_name = 'idx_tasks_status';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tasks_status ON tasks(status);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tasks' AND index_name = 'idx_tasks_due_date';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tasks_due_date ON tasks(due_date);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'tasks' AND index_name = 'idx_tasks_created_at';
        IF index_exists = 0 THEN
            CREATE INDEX idx_tasks_created_at ON tasks(created_at);
        END IF;
    END IF;
    
    -- Indexes for Contacts table
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'contacts' AND index_name = 'idx_contacts_email';
    IF index_exists = 0 THEN
        CREATE INDEX idx_contacts_email ON contacts(email);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'contacts' AND index_name = 'idx_contacts_phone';
    IF index_exists = 0 THEN
        CREATE INDEX idx_contacts_phone ON contacts(phone);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'contacts' AND index_name = 'idx_contacts_created_at';
    IF index_exists = 0 THEN
        CREATE INDEX idx_contacts_created_at ON contacts(created_at);
    END IF;
    
    -- Indexes for Notifications table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'notifications';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'notifications' AND index_name = 'idx_notifications_user_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_notifications_user_id ON notifications(user_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'notifications' AND index_name = 'idx_notifications_type';
        IF index_exists = 0 THEN
            CREATE INDEX idx_notifications_type ON notifications(type);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'notifications' AND index_name = 'idx_notifications_created_at';
        IF index_exists = 0 THEN
            CREATE INDEX idx_notifications_created_at ON notifications(created_at);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'notifications' AND column_name = 'is_read';
        IF index_exists > 0 THEN
            SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
            WHERE table_schema = DATABASE() AND table_name = 'notifications' AND index_name = 'idx_notifications_is_read';
            IF index_exists = 0 THEN
                CREATE INDEX idx_notifications_is_read ON notifications(is_read);
            END IF;
        END IF;
    END IF;
    
    -- Indexes for Audit Logs table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'audit_logs';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_user_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_entity_type';
        IF index_exists = 0 THEN
            CREATE INDEX idx_audit_logs_entity_type ON audit_logs(entity_type);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_entity_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_audit_logs_entity_id ON audit_logs(entity_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_timestamp';
        IF index_exists = 0 THEN
            CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_action';
        IF index_exists = 0 THEN
            CREATE INDEX idx_audit_logs_action ON audit_logs(action);
        END IF;
    END IF;
    
    -- Indexes for Automation Rules table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'automation_rules';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'automation_rules' AND index_name = 'idx_automation_rules_entity_type';
        IF index_exists = 0 THEN
            CREATE INDEX idx_automation_rules_entity_type ON automation_rules(entity_type);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'automation_rules' AND index_name = 'idx_automation_rules_is_active';
        IF index_exists = 0 THEN
            CREATE INDEX idx_automation_rules_is_active ON automation_rules(is_active);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'automation_rules' AND column_name = 'trigger_type';
        IF index_exists > 0 THEN
            SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
            WHERE table_schema = DATABASE() AND table_name = 'automation_rules' AND index_name = 'idx_automation_rules_trigger_type';
            IF index_exists = 0 THEN
                CREATE INDEX idx_automation_rules_trigger_type ON automation_rules(trigger_type);
            END IF;
        END IF;
    END IF;
    
    -- Indexes for Refresh Tokens table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND index_name = 'idx_refresh_tokens_user_id';
        IF index_exists = 0 THEN
            CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND index_name = 'idx_refresh_tokens_token';
        IF index_exists = 0 THEN
            CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
        WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND column_name = 'expires_at';
        IF index_exists = 0 THEN
            SELECT COUNT(*) INTO index_exists FROM information_schema.columns 
            WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND column_name = 'expiry_date';
            IF index_exists > 0 THEN
                SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
                WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND index_name = 'idx_refresh_tokens_expiry_date';
                IF index_exists = 0 THEN
                    CREATE INDEX idx_refresh_tokens_expiry_date ON refresh_tokens(expiry_date);
                END IF;
            END IF;
        ELSE
            SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
            WHERE table_schema = DATABASE() AND table_name = 'refresh_tokens' AND index_name = 'idx_refresh_tokens_expires_at';
            IF index_exists = 0 THEN
                CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);
            END IF;
        END IF;
    END IF;
    
    -- Indexes for Token Blacklist table (only if table exists)
    SELECT COUNT(*) INTO index_exists FROM information_schema.tables 
    WHERE table_schema = DATABASE() AND table_name = 'token_blacklist';
    IF index_exists > 0 THEN
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'token_blacklist' AND index_name = 'idx_token_blacklist_token';
        IF index_exists = 0 THEN
            CREATE INDEX idx_token_blacklist_token ON token_blacklist(token);
        END IF;
        
        SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
        WHERE table_schema = DATABASE() AND table_name = 'token_blacklist' AND index_name = 'idx_token_blacklist_expiry_date';
        IF index_exists = 0 THEN
            CREATE INDEX idx_token_blacklist_expiry_date ON token_blacklist(expiry_date);
        END IF;
    END IF;
    
    -- Composite indexes for common query patterns
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'leads' AND index_name = 'idx_leads_created_by_status';
    IF index_exists = 0 THEN
        CREATE INDEX idx_leads_created_by_status ON leads(created_by, status);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'deals' AND index_name = 'idx_deals_owner_stage';
    IF index_exists = 0 THEN
        CREATE INDEX idx_deals_owner_stage ON deals(owner_id, stage);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'tickets' AND index_name = 'idx_tickets_assigned_status';
    IF index_exists = 0 AND EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'tickets') THEN
        CREATE INDEX idx_tickets_assigned_status ON tickets(assigned_to_id, status);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'tasks' AND index_name = 'idx_tasks_assigned_status';
    IF index_exists = 0 AND EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'tasks') THEN
        CREATE INDEX idx_tasks_assigned_status ON tasks(assigned_to_id, status);
    END IF;
    
    SELECT COUNT(*) INTO index_exists FROM information_schema.statistics 
    WHERE table_schema = DATABASE() AND table_name = 'audit_logs' AND index_name = 'idx_audit_logs_entity_type_id';
    IF index_exists = 0 AND EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'audit_logs') THEN
        CREATE INDEX idx_audit_logs_entity_type_id ON audit_logs(entity_type, entity_id);
    END IF;
END$$

DELIMITER ;

CALL add_performance_indexes_if_not_exists();

DROP PROCEDURE IF EXISTS add_performance_indexes_if_not_exists;

