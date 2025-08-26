-- ================================================================
-- Migration V16: Add Academic Level Permissions
-- Description: Adds specific permissions for academic level management
-- Author: NexusCore Development Team
-- Date: 2025-08-16
-- ================================================================

-- Add Academic Level specific permissions
INSERT INTO public.permissions (id, name, description, resource, action, module, is_system_permission, is_active) VALUES
('55555555-5555-5555-5555-555555555551'::uuid, 'Create Academic Levels', 'Create new academic levels', 'academic_levels', 'CREATE', 'ACADEMIC', TRUE, TRUE),
('55555555-5555-5555-5555-555555555552'::uuid, 'Read Academic Levels', 'View academic level information', 'academic_levels', 'READ', 'ACADEMIC', TRUE, TRUE),
('55555555-5555-5555-5555-555555555553'::uuid, 'Update Academic Levels', 'Update academic level information', 'academic_levels', 'UPDATE', 'ACADEMIC', TRUE, TRUE),
('55555555-5555-5555-5555-555555555554'::uuid, 'Delete Academic Levels', 'Delete academic levels', 'academic_levels', 'DELETE', 'ACADEMIC', TRUE, TRUE),
('55555555-5555-5555-5555-555555555555'::uuid, 'Manage Academic Levels', 'Full access to academic level management', 'academic_levels', 'MANAGE', 'ACADEMIC', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- Assign these permissions to the ADMIN role for demo-colegio tenant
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
  AND p.resource = 'academic_levels'
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- Also assign to the demo tenant ADMIN role (for backward compatibility)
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
          AND u.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo')
        LIMIT 1),
    NOW(),
    NOW()
FROM public.roles r
CROSS JOIN public.permissions p
WHERE r.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo')
  AND r.code = 'ADMIN'
  AND p.resource = 'academic_levels'
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
