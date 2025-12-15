-- Drop all existing tables first for clean production setup
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `ai_deal_probabilities` CASCADE;
DROP TABLE IF EXISTS `ai_lead_scores` CASCADE;
DROP TABLE IF EXISTS `audit_logs` CASCADE;
DROP TABLE IF EXISTS `contacts` CASCADE;
DROP TABLE IF EXISTS `deal_pipeline_stages` CASCADE;
DROP TABLE IF EXISTS `deals` CASCADE;
DROP TABLE IF EXISTS `flyway_schema_history` CASCADE;
DROP TABLE IF EXISTS `leads` CASCADE;
DROP TABLE IF EXISTS `notifications` CASCADE;
DROP TABLE IF EXISTS `permissions` CASCADE;
DROP TABLE IF EXISTS `refresh_tokens` CASCADE;
DROP TABLE IF EXISTS `reports` CASCADE;
DROP TABLE IF EXISTS `roles` CASCADE;
DROP TABLE IF EXISTS `settings` CASCADE;
DROP TABLE IF EXISTS `support_tickets` CASCADE;
DROP TABLE IF EXISTS `tasks` CASCADE;
DROP TABLE IF EXISTS `tickets` CASCADE;
DROP TABLE IF EXISTS `token_blacklist` CASCADE;
DROP TABLE IF EXISTS `user_roles` CASCADE;
DROP TABLE IF EXISTS `users` CASCADE;

-- Drop WhatsApp tables if they exist
DROP TABLE IF EXISTS `whatsapp_webhooks` CASCADE;
DROP TABLE IF EXISTS `whatsapp_messages` CASCADE;
DROP TABLE IF EXISTS `whatsapp_chat_sessions` CASCADE;
DROP TABLE IF EXISTS `whatsapp_broadcast_recipients` CASCADE;
DROP TABLE IF EXISTS `whatsapp_broadcasts` CASCADE;
DROP TABLE IF EXISTS `whatsapp_templates` CASCADE;
DROP TABLE IF EXISTS `whatsapp_accounts` CASCADE;

SET FOREIGN_KEY_CHECKS = 1;

