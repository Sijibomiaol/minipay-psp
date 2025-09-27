-- Add user_id column to merchants table (nullable initially)
ALTER TABLE merchants ADD COLUMN user_id BIGINT;

-- Add foreign key constraint (deferrable to allow updates)
ALTER TABLE merchants ADD CONSTRAINT fk_merchants_user_id 
    FOREIGN KEY (user_id) REFERENCES users(id) DEFERRABLE INITIALLY DEFERRED;

-- For existing merchants, create corresponding users if they don't exist
-- This handles the case where merchants were created before the user-merchant relationship
INSERT INTO users (username, password_hash, email, status, created_at, updated_at)
SELECT 
    'merchant_' || merchant_id as username,
    '$2a$10$dummy.hash.for.existing.merchants' as password_hash,
    email,
    'ACTIVE' as status,
    created_at,
    updated_at
FROM merchants 
WHERE user_id IS NULL
  AND NOT EXISTS (SELECT 1 FROM users WHERE users.email = merchants.email);

-- Update merchants with the corresponding user IDs
UPDATE merchants 
SET user_id = u.id
FROM users u
WHERE merchants.email = u.email 
  AND merchants.user_id IS NULL;

-- Now make user_id NOT NULL
ALTER TABLE merchants ALTER COLUMN user_id SET NOT NULL;

-- Add index for better performance
CREATE INDEX idx_merchants_user_id ON merchants(user_id);