-- =================================================================
-- Migration V34: Create international program permissions
-- Description: Creates permissions for international programs and dictionaries management
-- Author: Stephano Hernandez
-- Date: 2025-01-22
-- =================================================================

-- ================================================================
-- Insert permissions for International Programs
-- ================================================================
SELECT * FROM public.permissions ;

INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('PROGRAM_TYPE:CREATE', 'Crear programas internacionales', 'international_programs', 'CREATE', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:VIEW', 'Ver programas internacionales', 'international_programs', 'VIEW', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:UPDATE', 'Actualizar programas internacionales', 'international_programs', 'UPDATE', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:DELETE', 'Eliminar programas internacionales', 'international_programs', 'DELETE', 'ACADEMIC', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Insert permissions for Program Type Dictionary
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('PROGRAM_TYPE:CREATE', 'Crear tipos de programas', 'program_type_dict', 'CREATE', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:VIEW', 'Ver tipos de programas', 'program_type_dict', 'VIEW', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:UPDATE', 'Actualizar tipos de programas', 'program_type_dict', 'UPDATE', 'ACADEMIC', TRUE, TRUE),
('PROGRAM_TYPE:DELETE', 'Eliminar tipos de programas', 'program_type_dict', 'DELETE', 'ACADEMIC', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Insert permissions for Certification Level Dictionary
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('CERTIFICATION_LEVEL:CREATE', 'Crear niveles de certificación', 'certification_level_dict', 'CREATE', 'ACADEMIC', TRUE, TRUE),
('CERTIFICATION_LEVEL:VIEW', 'Ver niveles de certificación', 'certification_level_dict', 'VIEW', 'ACADEMIC', TRUE, TRUE),
('CERTIFICATION_LEVEL:UPDATE', 'Actualizar niveles de certificación', 'certification_level_dict', 'UPDATE', 'ACADEMIC', TRUE, TRUE),
('CERTIFICATION_LEVEL:DELETE', 'Eliminar niveles de certificación', 'certification_level_dict', 'DELETE', 'ACADEMIC', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('INTERNATIONAL_PROGRAM:CREATE', 'Crear programas internacionales ', 'international_program_dict', 'CREATE', 'ACADEMIC', TRUE, TRUE),
('INTERNATIONAL_PROGRAM:VIEW', 'Ver programas internacionales ', 'international_program_dict', 'VIEW', 'ACADEMIC', TRUE, TRUE),
('INTERNATIONAL_PROGRAM:UPDATE', 'Actualizar programas internacionales', 'international_program_dict', 'UPDATE', 'ACADEMIC', TRUE, TRUE),
('INTERNATIONAL_PROGRAM:DELETE', 'Eliminar programas internacionales', 'international_program_dict', 'DELETE', 'ACADEMIC', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Assign permissions to ADMIN role for demo-colegio tenant
-- ================================================================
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
    (SELECT u.id FROM public.users u
        WHERE u.username = 'admin'
          AND u.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio')
        LIMIT 1),
    NOW(),
    NOW()
FROM public.roles r
CROSS JOIN public.permissions p
WHERE r.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo-colegio')
  AND r.name = 'ADMIN'
  AND (p.resource IN ('international_programs', 'program_type_dict', 'certification_level_dict')
       OR p.module = 'ACADEMIC' AND p.resource LIKE '%international%' OR p.resource LIKE '%program_type%' OR p.resource LIKE '%certification_level%')
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- ================================================================
-- Also assign to the demo tenant ADMIN role (for backward compatibility)
-- ================================================================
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
    (SELECT u.id FROM public.users u
        WHERE u.username = 'admin'
          AND u.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo')
        LIMIT 1),
    NOW(),
    NOW()
FROM public.roles r
CROSS JOIN public.permissions p
WHERE r.tenant_id = (SELECT id FROM public.tenants WHERE subdomain = 'demo')
  AND r.name = 'ADMIN'
  AND (p.resource IN ('international_programs', 'program_type_dict', 'certification_level_dict')
       OR p.module = 'ACADEMIC' AND p.resource LIKE '%international%' OR p.resource LIKE '%program_type%' OR p.resource LIKE '%certification_level%')
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- ================================================================
-- Assign to SUPER_ADMIN role (all tenants)
-- ================================================================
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
    NULL,
    NOW(),
    NOW()
FROM public.roles r
CROSS JOIN public.permissions p
WHERE r.name in ('SUPER_ADMIN', 'ADMIN')
  AND (p.resource IN ('international_programs', 'program_type_dict', 'certification_level_dict', 'international_program_dict')
       OR p.module = 'ACADEMIC')
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );