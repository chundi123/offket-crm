-- Add subscription fields to users table
ALTER TABLE users
ADD COLUMN trial_start_date TIMESTAMP NULL,
ADD COLUMN subscription_end_date TIMESTAMP NULL,
ADD COLUMN subscription_status VARCHAR(20) NULL;

-- Create index for subscription status queries
CREATE INDEX idx_users_subscription_status ON users(subscription_status);

-- Update existing admins to have TRIAL status if they don't have subscription
UPDATE users u
SET subscription_status = 'TRIAL',
    trial_start_date = u.created_at
WHERE EXISTS (
    SELECT 1 FROM user_roles ur
    JOIN roles r ON ur.role_id = r.id
    WHERE ur.user_id = u.id AND r.name = 'ADMIN'
)
AND subscription_status IS NULL;

