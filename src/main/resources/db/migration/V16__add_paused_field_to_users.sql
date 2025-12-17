-- Add paused field to users table for subscription-based admin pausing
ALTER TABLE users ADD COLUMN paused BOOLEAN NOT NULL DEFAULT FALSE;

-- Add index for paused field for efficient queries
CREATE INDEX idx_users_paused ON users(paused);

