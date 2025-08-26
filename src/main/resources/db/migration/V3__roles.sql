-- =================================================================
-- Migration V3: Create roles table in public schema
-- Description: Creates roles table for role-based access control
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create roles table in public schema
CREATE TABLE IF NOT EXISTS public.roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    is_system_role BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    priority INTEGER NOT NULL DEFAULT 0,
    color VARCHAR(7),
    icon VARCHAR(50),
    is_assignable BOOLEAN NOT NULL DEFAULT TRUE,
    is_visible BOOLEAN NOT NULL DEFAULT TRUE,
    max_users INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    -- Foreign key to tenants table
    CONSTRAINT fk_role_tenant FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE
);

-- Create unique constraints
ALTER TABLE public.roles ADD CONSTRAINT uk_tenant_role_name UNIQUE (tenant_id, name);
ALTER TABLE public.roles ADD CONSTRAINT uk_tenant_role_code UNIQUE (tenant_id, code);

-- Create indexes for performance
CREATE INDEX idx_role_name ON public.roles (name);
CREATE INDEX idx_tenant_role_name ON public.roles (tenant_id, name);
CREATE INDEX idx_role_code ON public.roles (code);
CREATE INDEX idx_system_role ON public.roles (is_system_role);
CREATE INDEX idx_role_active ON public.roles (is_active);
CREATE INDEX idx_role_assignable ON public.roles (is_assignable);
CREATE INDEX idx_role_priority ON public.roles (priority);
CREATE INDEX idx_role_tenant ON public.roles (tenant_id);

-- Create composite indexes for common queries
CREATE INDEX idx_role_tenant_active ON public.roles (tenant_id, is_active);
CREATE INDEX idx_role_tenant_assignable ON public.roles (tenant_id, is_assignable, is_active);

-- Create trigger for updated_at
CREATE TRIGGER update_roles_updated_at 
    BEFORE UPDATE ON public.roles 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add check constraints
ALTER TABLE public.roles ADD CONSTRAINT chk_role_name_not_empty 
    CHECK (length(trim(name)) > 0);

ALTER TABLE public.roles ADD CONSTRAINT chk_role_code_not_empty 
    CHECK (length(trim(code)) > 0);

ALTER TABLE public.roles ADD CONSTRAINT chk_role_code_format 
    CHECK (code ~ '^[A-Z][A-Z0-9_]*$');

ALTER TABLE public.roles ADD CONSTRAINT chk_role_priority_non_negative 
    CHECK (priority >= 0);

ALTER TABLE public.roles ADD CONSTRAINT chk_role_max_users_positive 
    CHECK (max_users IS NULL OR max_users > 0);

ALTER TABLE public.roles ADD CONSTRAINT chk_role_color_format 
    CHECK (color IS NULL OR color ~ '^#[0-9A-Fa-f]{6}$');

-- Comments for documentation
COMMENT ON TABLE public.roles IS 'Roles for role-based access control system';
COMMENT ON COLUMN public.roles.tenant_id IS 'Tenant ID for multi-tenant isolation (NULL for global system roles)';
COMMENT ON COLUMN public.roles.name IS 'Human-readable role name';
COMMENT ON COLUMN public.roles.code IS 'Machine-readable role code (uppercase with underscores)';
COMMENT ON COLUMN public.roles.is_system_role IS 'Whether this is a system-defined role (cannot be deleted)';
COMMENT ON COLUMN public.roles.priority IS 'Role priority for hierarchy (higher number = higher priority)';
COMMENT ON COLUMN public.roles.color IS 'Hexadecimal color code for UI representation';
COMMENT ON COLUMN public.roles.icon IS 'Icon identifier for UI representation';
COMMENT ON COLUMN public.roles.is_assignable IS 'Whether this role can be assigned to users';
COMMENT ON COLUMN public.roles.is_visible IS 'Whether this role is visible in role selection';
COMMENT ON COLUMN public.roles.max_users IS 'Maximum number of users that can have this role';