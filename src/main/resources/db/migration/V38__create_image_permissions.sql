-- =================================================================
-- Migration V38: Create image management permissions
-- Description: Creates permissions for image categories, versions and images management
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

-- ================================================================
-- Insert permissions for Image Category Dictionary
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('IMAGE_CATEGORY:CREATE', 'Crear categorías de imagen', 'image_category_dict', 'CREATE', 'COMMON', TRUE, TRUE),
('IMAGE_CATEGORY:VIEW', 'Ver categorías de imagen', 'image_category_dict', 'VIEW', 'COMMON', TRUE, TRUE),
('IMAGE_CATEGORY:UPDATE', 'Actualizar categorías de imagen', 'image_category_dict', 'UPDATE', 'COMMON', TRUE, TRUE),
('IMAGE_CATEGORY:DELETE', 'Eliminar categorías de imagen', 'image_category_dict', 'DELETE', 'COMMON', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Insert permissions for Image Version Dictionary
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('IMAGE_VERSION:CREATE', 'Crear versiones de imagen', 'image_version_dict', 'CREATE', 'COMMON', TRUE, TRUE),
('IMAGE_VERSION:VIEW', 'Ver versiones de imagen', 'image_version_dict', 'VIEW', 'COMMON', TRUE, TRUE),
('IMAGE_VERSION:UPDATE', 'Actualizar versiones de imagen', 'image_version_dict', 'UPDATE', 'COMMON', TRUE, TRUE),
('IMAGE_VERSION:DELETE', 'Eliminar versiones de imagen', 'image_version_dict', 'DELETE', 'COMMON', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

-- ================================================================
-- Insert permissions for Images
-- ================================================================
INSERT INTO public.permissions (name, description, resource, action, module, is_system_permission, is_active) VALUES
('IMAGE:UPLOAD', 'Subir imágenes', 'images', 'UPLOAD', 'COMMON', TRUE, TRUE),
('IMAGE:VIEW', 'Ver imágenes', 'images', 'VIEW', 'COMMON', TRUE, TRUE),
('IMAGE:DELETE', 'Eliminar imágenes', 'images', 'DELETE', 'COMMON', TRUE, TRUE)
ON CONFLICT (module, resource, action) DO NOTHING;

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
  AND (p.resource IN ('image_category_dict', 'image_version_dict', 'images')
       OR p.module = 'COMMON')
  AND p.is_active = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM public.role_permissions rp
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

