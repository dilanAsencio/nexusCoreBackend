-- =================================================================
-- Migration V2: Create permissions table in public schema
-- Description: Creates permissions table for role-based access control
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create permissions table in public schema
CREATE TABLE IF NOT EXISTS public.permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    resource VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(50) NOT NULL,
    is_system_permission BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create unique constraints
ALTER TABLE public.permissions ADD CONSTRAINT uk_permission_name_resource UNIQUE (name, resource);
ALTER TABLE public.permissions ADD CONSTRAINT uk_permission_module_resource_action UNIQUE (module, resource, action);

-- Create indexes for performance
CREATE INDEX idx_permission_name ON public.permissions (name);
CREATE INDEX idx_permission_resource ON public.permissions (resource);
CREATE INDEX idx_permission_module ON public.permissions (module);
CREATE INDEX idx_permission_action ON public.permissions (action);
CREATE INDEX idx_permission_system ON public.permissions (is_system_permission);
CREATE INDEX idx_permission_active ON public.permissions (is_active);

-- Create composite index for common queries
CREATE INDEX idx_permission_module_resource ON public.permissions (module, resource);

-- Create trigger for updated_at
CREATE TRIGGER update_permissions_updated_at 
    BEFORE UPDATE ON public.permissions 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add check constraints
ALTER TABLE public.permissions ADD CONSTRAINT chk_permission_name_not_empty 
    CHECK (length(trim(name)) > 0);

ALTER TABLE public.permissions ADD CONSTRAINT chk_permission_resource_not_empty 
    CHECK (length(trim(resource)) > 0);

ALTER TABLE public.permissions ADD CONSTRAINT chk_permission_action_not_empty 
    CHECK (length(trim(action)) > 0);

ALTER TABLE public.permissions ADD CONSTRAINT chk_permission_module_not_empty 
    CHECK (length(trim(module)) > 0);

-- Comments for documentation
COMMENT ON TABLE public.permissions IS 'System permissions for role-based access control';
COMMENT ON COLUMN public.permissions.name IS 'Human-readable permission name';
COMMENT ON COLUMN public.permissions.resource IS 'Resource that the permission applies to';
COMMENT ON COLUMN public.permissions.action IS 'Action allowed on the resource (CREATE, READ, UPDATE, DELETE)';
COMMENT ON COLUMN public.permissions.module IS 'Module/system component the permission belongs to';
COMMENT ON COLUMN public.permissions.is_system_permission IS 'Whether this is a system-defined permission (cannot be deleted)';