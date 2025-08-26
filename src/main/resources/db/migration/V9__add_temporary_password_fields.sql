-- V9: Add temporary password fields for first login flow
-- Author: NexusCore Development Team
-- Date: 2025-06-20
-- Description: Adds support for temporary passwords during first login process

-- Step 1: Remove password constraint to allow NULL passwords for first login users
ALTER TABLE users DROP CONSTRAINT IF EXISTS chk_user_password_not_empty;

-- Step 2: Allow NULL values in password column for users without initial password
ALTER TABLE users ALTER COLUMN password DROP NOT NULL;

-- Step 3: Add temporary password fields
ALTER TABLE users ADD COLUMN IF NOT EXISTS temporary_password VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS temporary_password_expiry TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS temporary_password_sent BOOLEAN DEFAULT FALSE;

-- Step 4: Add indexes for better performance on temporary password queries
CREATE INDEX IF NOT EXISTS idx_user_temporary_password ON users(temporary_password) WHERE temporary_password IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_user_temporary_password_expiry ON users(temporary_password_expiry) WHERE temporary_password_expiry IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_user_first_login_temp_sent ON users(is_first_login, temporary_password_sent) WHERE is_first_login = true;

-- Step 5: Add comment documentation
COMMENT ON COLUMN users.temporary_password IS 'Hashed temporary password for first login users';
COMMENT ON COLUMN users.temporary_password_expiry IS 'Expiration timestamp for temporary password';
COMMENT ON COLUMN users.temporary_password_sent IS 'Flag indicating if temporary password email was sent';

-- Step 6: Update existing users with empty passwords to NULL (data cleanup)
UPDATE users SET password = NULL WHERE password = '' OR trim(password) = '';

-- Step 7: Ensure temporary_password_sent is false for all existing users
UPDATE users SET temporary_password_sent = false WHERE temporary_password_sent IS NULL;

-- Step 8: Add new constraint to ensure temporary password consistency
ALTER TABLE users ADD CONSTRAINT chk_user_temporary_password_consistency 
    CHECK (
        (temporary_password IS NULL AND temporary_password_expiry IS NULL) OR 
        (temporary_password IS NOT NULL AND temporary_password_expiry IS NOT NULL)
    );

-- Step 9: Add constraint to ensure at least one of password or temporary_password exists for active first login users
ALTER TABLE users ADD CONSTRAINT chk_user_password_or_temp_password 
    CHECK (
        is_active = false OR 
        is_first_login = false OR 
        password IS NOT NULL OR 
        temporary_password IS NOT NULL
    );