-- =================================================================
-- Migration V4: Create users table in public schema
-- Description: Creates users table for authentication and user management
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create users table in public schema
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_first_login BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    last_failed_login TIMESTAMP WITH TIME ZONE,
    last_login TIMESTAMP WITH TIME ZONE,
    password_changed_at TIMESTAMP WITH TIME ZONE,
    password_reset_token VARCHAR(255),
    password_reset_token_expiry TIMESTAMP WITH TIME ZONE,
    email_verification_token VARCHAR(255),
    email_verification_token_expiry TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    -- Foreign key to tenants table
    CONSTRAINT fk_user_tenant FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE
);

-- Create unique constraints
ALTER TABLE public.users ADD CONSTRAINT uk_tenant_username UNIQUE (tenant_id, username);
ALTER TABLE public.users ADD CONSTRAINT uk_tenant_email UNIQUE (tenant_id, email);

-- Create indexes for performance
CREATE INDEX idx_username ON public.users (username);
CREATE INDEX idx_email ON public.users (email);
CREATE INDEX idx_tenant_username ON public.users (tenant_id, username);
CREATE INDEX idx_tenant_email ON public.users (tenant_id, email);
CREATE INDEX idx_password_reset_token ON public.users (password_reset_token);
CREATE INDEX idx_email_verification_token ON public.users (email_verification_token);
CREATE INDEX idx_user_tenant ON public.users (tenant_id);
CREATE INDEX idx_user_active ON public.users (is_active);
CREATE INDEX idx_user_first_login ON public.users (is_first_login);
CREATE INDEX idx_user_email_verified ON public.users (email_verified);
CREATE INDEX idx_user_failed_attempts ON public.users (failed_attempts);
CREATE INDEX idx_user_last_login ON public.users (last_login);

-- Create composite indexes for common queries
CREATE INDEX idx_user_tenant_active ON public.users (tenant_id, is_active);
CREATE INDEX idx_user_tenant_username_active ON public.users (tenant_id, username, is_active);
CREATE INDEX idx_user_tenant_email_active ON public.users (tenant_id, email, is_active);

-- Create trigger for updated_at
CREATE TRIGGER update_users_updated_at 
    BEFORE UPDATE ON public.users 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add check constraints
ALTER TABLE public.users ADD CONSTRAINT chk_user_username_not_empty 
    CHECK (length(trim(username)) > 0);

ALTER TABLE public.users ADD CONSTRAINT chk_user_email_format 
    CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$');

ALTER TABLE public.users ADD CONSTRAINT chk_user_password_not_empty 
    CHECK (length(trim(password)) > 0);

ALTER TABLE public.users ADD CONSTRAINT chk_user_failed_attempts_non_negative 
    CHECK (failed_attempts >= 0);

ALTER TABLE public.users ADD CONSTRAINT chk_user_username_length 
    CHECK (length(username) >= 3 AND length(username) <= 50);

ALTER TABLE public.users ADD CONSTRAINT chk_user_password_reset_token_consistency 
    CHECK ((password_reset_token IS NULL AND password_reset_token_expiry IS NULL) OR 
           (password_reset_token IS NOT NULL AND password_reset_token_expiry IS NOT NULL));

ALTER TABLE public.users ADD CONSTRAINT chk_user_email_verification_token_consistency 
    CHECK ((email_verification_token IS NULL AND email_verification_token_expiry IS NULL) OR 
           (email_verification_token IS NOT NULL AND email_verification_token_expiry IS NOT NULL));

-- Comments for documentation
COMMENT ON TABLE public.users IS 'Users table for authentication and user management';
COMMENT ON COLUMN public.users.tenant_id IS 'Tenant ID for multi-tenant isolation';
COMMENT ON COLUMN public.users.username IS 'Unique username within tenant for authentication';
COMMENT ON COLUMN public.users.email IS 'Unique email within tenant for authentication and communication';
COMMENT ON COLUMN public.users.password IS 'Encrypted password hash';
COMMENT ON COLUMN public.users.is_first_login IS 'Whether user needs to change password on first login';
COMMENT ON COLUMN public.users.email_verified IS 'Whether user email has been verified';
COMMENT ON COLUMN public.users.failed_attempts IS 'Number of consecutive failed login attempts';
COMMENT ON COLUMN public.users.last_failed_login IS 'Timestamp of last failed login attempt';
COMMENT ON COLUMN public.users.password_reset_token IS 'Token for password reset process';
COMMENT ON COLUMN public.users.password_reset_token_expiry IS 'Expiry timestamp for password reset token';
COMMENT ON COLUMN public.users.email_verification_token IS 'Token for email verification process';
COMMENT ON COLUMN public.users.email_verification_token_expiry IS 'Expiry timestamp for email verification token';