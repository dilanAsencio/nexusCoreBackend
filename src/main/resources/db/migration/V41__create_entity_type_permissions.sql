-- =================================================================
-- Migration V41: Create entity type dictionary permissions
-- Description: Creates permissions for entity type dictionary management
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

-- ================================================================
-- Insert permissions for Entity Type Dictionary
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('ENTITY_TYPE:CREATE', 'Crear tipos de entidad', 'entity_type_dict', 'CREATE', 'COMMON', TRUE, TRUE),
('ENTITY_TYPE:VIEW', 'Ver tipos de entidad', 'entity_type_dict', 'VIEW', 'COMMON', TRUE, TRUE),
('ENTITY_TYPE:UPDATE', 'Actualizar tipos de entidad', 'entity_type_dict', 'UPDATE', 'COMMON', TRUE, TRUE),
('ENTITY_TYPE:DELETE', 'Eliminar tipos de entidad', 'entity_type_dict', 'DELETE', 'COMMON', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Assign to SUPER_ADMIN and ADMIN roles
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
  AND p.resource = 'entity_type_dict'
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

