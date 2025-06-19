-- V8__expand_password_reset_token_field.sql
-- Expand password_reset_token field to accommodate JWT tokens
-- 
-- Problem: JWT tokens for password reset can exceed 255 characters
-- Solution: Change from VARCHAR(255) to TEXT type
-- 
-- Author: NexusCore Development Team
-- Date: 2025-06-19

-- Expand password_reset_token field to TEXT to accommodate long JWT tokens
ALTER TABLE users ALTER COLUMN password_reset_token TYPE TEXT;

-- Add documentation comment
COMMENT ON COLUMN users.password_reset_token IS 'JWT token for password reset - expanded to TEXT to accommodate tokens longer than 255 characters';

-- Optional: Also expand email_verification_token for consistency (if needed in future)
ALTER TABLE users ALTER COLUMN email_verification_token TYPE TEXT;

COMMENT ON COLUMN users.email_verification_token IS 'JWT token for email verification - expanded to TEXT to accommodate tokens longer than 255 characters';