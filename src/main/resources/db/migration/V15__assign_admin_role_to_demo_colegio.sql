-- ================================================================
-- Migration V15: Ensure demo-colegio admin has Administrator role with permissions
-- Description: Creates the ADMIN role for the demo-colegio tenant, assigns all active permissions to it, and assigns it to the admin user
-- ================================================================

-- 1. Create the ADMIN role for demo-colegio if it does not exist (fixed UUID for idempotency)
INSERT INTO public.roles (
    id,
    tenant_id,
    name,
    code,
    description,
    is_system_role,
    is_active,
    priority,
    color,
    icon,
    is_assignable,
    is_visible
)
VALUES (
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbc'::uuid,
    (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio'),
    'Administrator',
    'ADMIN',
    'Institution administrator with full access',
    TRUE,
    TRUE,
    900,
    '#FF4500',
    'admin-panel-settings',
    TRUE,
    TRUE
)
ON CONFLICT (tenant_id, code) DO NOTHING;

-- 2. Assign all active permissions to the ADMIN role of that tenant (if not already assigned)
INSERT INTO public.role_permissions (
    id,
    role_id,
    permission_id,
    granted_by,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    r.id,
    p.id,
    -- granted by: the tenant's admin user (if exists)
    (SELECT u.id FROM public.users u
        WHERE u.username = 'admin'
          AND u.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio')
        LIMIT 1),
    NOW(),
    NOW()
FROM public.roles r
CROSS JOIN public.permissions p
WHERE r.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio')
  AND r.code = 'ADMIN'
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 3. Assign the ADMIN role to the admin user of demo-colegio (if not already assigned)
INSERT INTO public.user_roles (
    id,
    user_id,
    role_id,
    assigned_by,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    u.id,
    r.id,
    u.id,
    NOW(),
    NOW()
FROM public.users u
JOIN public.roles r ON r.tenant_id = u.tenant_id AND r.code = 'ADMIN'
WHERE u.username = 'admin'
  AND u.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio')
  AND NOT EXISTS (
      SELECT 1 FROM public.user_roles ur
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );
