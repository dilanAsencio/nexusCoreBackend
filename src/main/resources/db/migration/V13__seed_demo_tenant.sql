-- ================================================================
-- Migration V13: Seed demo tenant and create its schema
-- Description: Inserts a demo tenant "Demo Colegio" and creates its schema
-- Author: NexusCore Development Team
-- Date: 2025-07-30
-- ================================================================

-- 1) Insert the tenant into the public schema
INSERT INTO public.tenants (
    id, name, subdomain, schema_name, plan_type, is_active, created_at, updated_at
)
VALUES (
    gen_random_uuid(),
    'Demo Colegio',
    'demo-colegio',
    'tenant_demo_colegio',
    'BRONZE',
    TRUE,
    NOW(),
    NOW()
);

-- 2) Insert its configuration into public.tenant_configs
INSERT INTO public.tenant_configs (
    id, tenant_id, schema_name, subdomain, display_name, module_configs, settings,
    is_active, created_at, updated_at
)
VALUES (
    gen_random_uuid(),
    -- reference the id we just inserted
    (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio'),
    'tenant_demo_colegio',
    'demo-colegio',
    'Demo Colegio',
    '{}'::jsonb,
    '{}'::jsonb,
    TRUE,
    NOW(),
    NOW()
);

-- 3) Create the physical schema for the tenant
CREATE SCHEMA IF NOT EXISTS tenant_demo_colegio
    AUTHORIZATION nexuscore_user;

-- 4) Grant minimum permissions (if applicable)
GRANT USAGE ON SCHEMA tenant_demo_colegio TO nexuscore_user;

-- Note:
-- After this, Flyway (or your migration mechanism) must be configured
-- to also run the tenant migrations (V10, V11, V12, etc.) on the
-- tenant_demo_colegio schema to create the specific tables for that tenant.
