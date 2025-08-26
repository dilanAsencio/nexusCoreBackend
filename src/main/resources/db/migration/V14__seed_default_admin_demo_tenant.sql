-- ================================================================
-- Migration V14: Seed default admin user for demo tenant
-- Description: Creates an "admin" user (Demo Admin) with password Demo1234!
--              for the demo-colegio tenant
-- Author: NexusCore Development Team
-- Date: 2025-07-30
-- ================================================================

INSERT INTO public.users (
    id,
    tenant_id,
    username,
    email,
    password,
    first_name,
    last_name,
    is_active,
    is_first_login,
    email_verified,
    created_at,
    updated_at
)
VALUES (
    gen_random_uuid(),
    (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio'),
    'admin',
    'admin@demo-colegio.com',
    -- bcrypt hash for "Demo1234!"
    '$2b$12$IFWiWFb30AajQc5Q0II.kOKGuE9GGM3kiHMFApqATbo0SdyympOoC',
    'Demo',
    'Admin',
    TRUE,
    FALSE,
    TRUE,
    NOW(),
    NOW()
);
