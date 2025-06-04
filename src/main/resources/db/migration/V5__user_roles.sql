-- =================================================================
-- Migration V5: Create user_roles junction table
-- Description: Creates many-to-many relationship between users and roles
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create user_roles junction table in public schema
CREATE TABLE IF NOT EXISTS public.user_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    assigned_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign keys
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_assigned_by FOREIGN KEY (assigned_by) REFERENCES public.users(id) ON DELETE SET NULL
);

-- Create unique constraint to prevent duplicate user-role assignments
ALTER TABLE public.user_roles ADD CONSTRAINT uk_user_role_active UNIQUE (user_id, role_id, is_active);

-- Create indexes for performance
CREATE INDEX idx_user_roles_user ON public.user_roles (user_id);
CREATE INDEX idx_user_roles_role ON public.user_roles (role_id);
CREATE INDEX idx_user_roles_assigned_by ON public.user_roles (assigned_by);
CREATE INDEX idx_user_roles_active ON public.user_roles (is_active);
CREATE INDEX idx_user_roles_assigned_date ON public.user_roles (assigned_date);
CREATE INDEX idx_user_roles_expires_at ON public.user_roles (expires_at);

-- Create composite indexes for common queries
CREATE INDEX idx_user_roles_user_active ON public.user_roles (user_id, is_active);
CREATE INDEX idx_user_roles_role_active ON public.user_roles (role_id, is_active);
CREATE INDEX idx_user_roles_user_role ON public.user_roles (user_id, role_id);
CREATE INDEX idx_user_roles_active_not_expired ON public.user_roles (user_id, is_active, expires_at);

-- Create trigger for updated_at
CREATE TRIGGER update_user_roles_updated_at 
    BEFORE UPDATE ON public.user_roles 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add check constraints
ALTER TABLE public.user_roles ADD CONSTRAINT chk_user_roles_expires_after_assigned 
    CHECK (expires_at IS NULL OR expires_at > assigned_date);

-- Create function to validate user-role tenant consistency
CREATE OR REPLACE FUNCTION validate_user_role_tenant_consistency()
RETURNS TRIGGER AS $$
DECLARE
    user_tenant_id UUID;
    role_tenant_id UUID;
BEGIN
    -- Get user's tenant ID
    SELECT tenant_id INTO user_tenant_id 
    FROM public.users 
    WHERE id = NEW.user_id;
    
    -- Get role's tenant ID
    SELECT tenant_id INTO role_tenant_id 
    FROM public.roles 
    WHERE id = NEW.role_id;
    
    -- Check consistency (roles with NULL tenant_id are global and can be assigned to any user)
    IF role_tenant_id IS NOT NULL AND user_tenant_id != role_tenant_id THEN
        RAISE EXCEPTION 'User and role must belong to the same tenant';
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to validate tenant consistency
CREATE TRIGGER validate_user_role_tenant_consistency_trigger
    BEFORE INSERT OR UPDATE ON public.user_roles
    FOR EACH ROW EXECUTE FUNCTION validate_user_role_tenant_consistency();

-- Create function to check role assignment limits
CREATE OR REPLACE FUNCTION check_role_assignment_limits()
RETURNS TRIGGER AS $$
DECLARE
    role_max_users INTEGER;
    current_user_count INTEGER;
BEGIN
    -- Skip check if deactivating a role assignment
    IF OLD.is_active = TRUE AND NEW.is_active = FALSE THEN
        RETURN NEW;
    END IF;
    
    -- Skip check if not activating a role assignment
    IF NEW.is_active = FALSE THEN
        RETURN NEW;
    END IF;
    
    -- Get role's max_users limit
    SELECT max_users INTO role_max_users 
    FROM public.roles 
    WHERE id = NEW.role_id;
    
    -- If no limit, allow assignment
    IF role_max_users IS NULL THEN
        RETURN NEW;
    END IF;
    
    -- Count current active users for this role
    SELECT COUNT(*) INTO current_user_count
    FROM public.user_roles ur
    JOIN public.users u ON ur.user_id = u.id
    WHERE ur.role_id = NEW.role_id 
    AND ur.is_active = TRUE 
    AND u.is_active = TRUE
    AND (ur.expires_at IS NULL OR ur.expires_at > CURRENT_TIMESTAMP)
    AND ur.user_id != NEW.user_id; -- Exclude current user for updates
    
    -- Check if limit would be exceeded
    IF current_user_count >= role_max_users THEN
        RAISE EXCEPTION 'Role has reached maximum user limit of %', role_max_users;
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to check role assignment limits
CREATE TRIGGER check_role_assignment_limits_trigger
    BEFORE INSERT OR UPDATE ON public.user_roles
    FOR EACH ROW EXECUTE FUNCTION check_role_assignment_limits();

-- Comments for documentation
COMMENT ON TABLE public.user_roles IS 'Junction table for many-to-many relationship between users and roles';
COMMENT ON COLUMN public.user_roles.user_id IS 'Reference to user being assigned the role';
COMMENT ON COLUMN public.user_roles.role_id IS 'Reference to role being assigned to user';
COMMENT ON COLUMN public.user_roles.assigned_date IS 'When the role was assigned to the user';
COMMENT ON COLUMN public.user_roles.assigned_by IS 'User who assigned this role (for audit purposes)';
COMMENT ON COLUMN public.user_roles.is_active IS 'Whether this role assignment is currently active';
COMMENT ON COLUMN public.user_roles.expires_at IS 'Optional expiration date for temporary role assignments';