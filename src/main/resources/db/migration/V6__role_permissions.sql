-- =================================================================
-- Migration V6: Create role_permissions junction table
-- Description: Creates many-to-many relationship between roles and permissions
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create role_permissions junction table in public schema
CREATE TABLE IF NOT EXISTS public.role_permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    granted_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    granted_by UUID,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign keys
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES public.permissions(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_granted_by FOREIGN KEY (granted_by) REFERENCES public.users(id) ON DELETE SET NULL
);

-- Create unique constraint to prevent duplicate role-permission assignments
ALTER TABLE public.role_permissions ADD CONSTRAINT uk_role_permission UNIQUE (role_id, permission_id);

-- Create indexes for performance
CREATE INDEX idx_role_permissions_role ON public.role_permissions (role_id);
CREATE INDEX idx_role_permissions_permission ON public.role_permissions (permission_id);
CREATE INDEX idx_role_permissions_granted_by ON public.role_permissions (granted_by);
CREATE INDEX idx_role_permissions_active ON public.role_permissions (is_active);
CREATE INDEX idx_role_permissions_granted_date ON public.role_permissions (granted_date);

-- Create composite indexes for common queries
CREATE INDEX idx_role_permissions_role_active ON public.role_permissions (role_id, is_active);
CREATE INDEX idx_role_permissions_permission_active ON public.role_permissions (permission_id, is_active);

-- Create trigger for updated_at
CREATE TRIGGER update_role_permissions_updated_at 
    BEFORE UPDATE ON public.role_permissions 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create function to validate system role permission modifications
CREATE OR REPLACE FUNCTION validate_system_role_permission_changes()
RETURNS TRIGGER AS $$
DECLARE
    role_is_system BOOLEAN;
    permission_is_system BOOLEAN;
BEGIN
    -- Get role and permission system flags
    SELECT is_system_role INTO role_is_system 
    FROM public.roles 
    WHERE id = COALESCE(NEW.role_id, OLD.role_id);
    
    SELECT is_system_permission INTO permission_is_system 
    FROM public.permissions 
    WHERE id = COALESCE(NEW.permission_id, OLD.permission_id);
    
    -- For DELETE operations
    IF TG_OP = 'DELETE' THEN
        -- Prevent deletion of system role-permission assignments
        IF role_is_system AND permission_is_system THEN
            RAISE EXCEPTION 'Cannot delete system role-permission assignment';
        END IF;
        RETURN OLD;
    END IF;
    
    -- For INSERT/UPDATE operations
    -- Allow all operations for now, but log system changes
    IF role_is_system OR permission_is_system THEN
        -- Log the change (you could insert into an audit table here)
        RAISE NOTICE 'System role-permission assignment modified: role_id=%, permission_id=%', 
            NEW.role_id, NEW.permission_id;
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to validate system role permission changes
CREATE TRIGGER validate_system_role_permission_changes_trigger
    BEFORE INSERT OR UPDATE OR DELETE ON public.role_permissions
    FOR EACH ROW EXECUTE FUNCTION validate_system_role_permission_changes();

-- Create view for active role permissions (commonly used query)
CREATE VIEW public.active_role_permissions AS
SELECT 
    rp.id,
    rp.role_id,
    rp.permission_id,
    r.name AS role_name,
    r.code AS role_code,
    r.tenant_id,
    p.name AS permission_name,
    p.resource,
    p.action,
    p.module,
    rp.granted_date,
    rp.granted_by
FROM public.role_permissions rp
JOIN public.roles r ON rp.role_id = r.id
JOIN public.permissions p ON rp.permission_id = p.id
WHERE rp.is_active = TRUE 
AND r.is_active = TRUE 
AND p.is_active = TRUE;

-- Create view for user permissions (commonly used for authorization)
CREATE VIEW public.user_permissions AS
SELECT DISTINCT
    u.id AS user_id,
    u.tenant_id,
    u.username,
    u.email,
    p.id AS permission_id,
    p.name AS permission_name,
    p.resource,
    p.action,
    p.module,
    p.description AS permission_description,
    r.id AS role_id,
    r.name AS role_name,
    r.code AS role_code
FROM public.users u
JOIN public.user_roles ur ON u.id = ur.user_id
JOIN public.roles r ON ur.role_id = r.id
JOIN public.role_permissions rp ON r.id = rp.role_id
JOIN public.permissions p ON rp.permission_id = p.id
WHERE u.is_active = TRUE
AND ur.is_active = TRUE
AND (ur.expires_at IS NULL OR ur.expires_at > CURRENT_TIMESTAMP)
AND r.is_active = TRUE
AND rp.is_active = TRUE
AND p.is_active = TRUE;

-- Create index on the view for better performance
CREATE INDEX idx_user_permissions_user_id ON public.users (id) WHERE is_active = TRUE;

-- Comments for documentation
COMMENT ON TABLE public.role_permissions IS 'Junction table for many-to-many relationship between roles and permissions';
COMMENT ON COLUMN public.role_permissions.role_id IS 'Reference to role being granted the permission';
COMMENT ON COLUMN public.role_permissions.permission_id IS 'Reference to permission being granted to role';
COMMENT ON COLUMN public.role_permissions.granted_date IS 'When the permission was granted to the role';
COMMENT ON COLUMN public.role_permissions.granted_by IS 'User who granted this permission (for audit purposes)';
COMMENT ON COLUMN public.role_permissions.is_active IS 'Whether this permission assignment is currently active';

COMMENT ON VIEW public.active_role_permissions IS 'View showing all active role-permission assignments with role and permission details';
COMMENT ON VIEW public.user_permissions IS 'View showing all effective permissions for users through their role assignments';