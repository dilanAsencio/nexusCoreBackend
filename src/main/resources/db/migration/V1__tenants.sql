-- =================================================================
-- Migration V1: Create tenants table in public schema
-- Description: Creates the main tenants table for multi-tenancy support
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create tenants table in public schema
CREATE TABLE IF NOT EXISTS public.tenants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    subdomain VARCHAR(50) NOT NULL,
    schema_name VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(50),
    plan_type VARCHAR(20) NOT NULL DEFAULT 'BRONZE',
    max_users INTEGER,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    subscription_start_date TIMESTAMP,
    subscription_end_date TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create unique constraints
ALTER TABLE public.tenants ADD CONSTRAINT uk_tenant_subdomain UNIQUE (subdomain);
ALTER TABLE public.tenants ADD CONSTRAINT uk_tenant_schema_name UNIQUE (schema_name);

-- Create indexes for performance
CREATE INDEX idx_tenant_subdomain ON public.tenants (subdomain);
CREATE INDEX idx_tenant_schema ON public.tenants (schema_name);
CREATE INDEX idx_tenant_active ON public.tenants (is_active);
CREATE INDEX idx_tenant_plan_type ON public.tenants (plan_type);

-- Add check constraints
ALTER TABLE public.tenants ADD CONSTRAINT chk_plan_type 
    CHECK (plan_type IN ('BRONZE', 'SILVER', 'GOLD'));

ALTER TABLE public.tenants ADD CONSTRAINT chk_max_users_positive 
    CHECK (max_users IS NULL OR max_users > 0);

ALTER TABLE public.tenants ADD CONSTRAINT chk_subdomain_format 
    CHECK (subdomain ~ '^[a-z0-9][a-z0-9-]*[a-z0-9]$' AND length(subdomain) >= 2);

-- Create function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create trigger for updated_at
CREATE TRIGGER update_tenants_updated_at 
    BEFORE UPDATE ON public.tenants 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comments for documentation
COMMENT ON TABLE public.tenants IS 'Main tenants table for multi-tenant architecture';
COMMENT ON COLUMN public.tenants.id IS 'Primary key UUID for tenant';
COMMENT ON COLUMN public.tenants.subdomain IS 'Unique subdomain for tenant (used in URLs)';
COMMENT ON COLUMN public.tenants.schema_name IS 'Database schema name for tenant data isolation';
COMMENT ON COLUMN public.tenants.plan_type IS 'Subscription plan: BRONZE, SILVER, or GOLD';
COMMENT ON COLUMN public.tenants.max_users IS 'Maximum users allowed for the tenant plan';