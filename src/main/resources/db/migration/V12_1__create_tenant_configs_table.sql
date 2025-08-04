-- ================================================================
-- Migration V12.1: Create tenant_configs table in public schema
-- Description: Creates the tenant configuration table (tenant_configs)
-- Author: NexusCore Development Team
-- Date: 2025-07-30
-- ================================================================

CREATE TABLE IF NOT EXISTS public.tenant_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL UNIQUE,
    schema_name VARCHAR(63) NOT NULL UNIQUE,
    subdomain VARCHAR(100) NOT NULL UNIQUE,
    display_name VARCHAR(200) NOT NULL,
    module_configs JSONB NOT NULL DEFAULT '{}',
    settings JSONB NOT NULL DEFAULT '{}',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_tenant_configs_tenant_id   ON public.tenant_configs(tenant_id);
CREATE INDEX idx_tenant_configs_schema_name ON public.tenant_configs(schema_name);
CREATE INDEX idx_tenant_configs_subdomain   ON public.tenant_configs(subdomain);
CREATE INDEX idx_tenant_configs_active      ON public.tenant_configs(is_active);

-- Trigger to keep updated_at up to date
CREATE OR REPLACE FUNCTION update_tenant_configs_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_tenant_configs_updated_at
  BEFORE UPDATE ON public.tenant_configs
  FOR EACH ROW
  EXECUTE FUNCTION update_tenant_configs_updated_at();
