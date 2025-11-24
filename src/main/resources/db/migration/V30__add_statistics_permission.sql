-- =================================================================
-- Migration V30: Add STATISTICS:VIEW permission
-- Description: Adds permission for viewing statistics
-- Author: Stephano Hernandez
-- Date: 2025-11-20
-- =================================================================

-- Insert STATISTICS:VIEW permission
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('STATISTICS:VIEW', 'Ver estadísticas', 'statistics', 'VIEW', 'ADMIN', TRUE, TRUE, NOW(), NOW())
ON CONFLICT (name, resource) DO NOTHING;

-- Assign the new permission to SUPER_ADMIN and ADMIN roles
INSERT INTO public.role_permissions
(role_id, permission_id, granted_by, created_at, updated_at)
SELECT
    r.id AS role_id,
    p.id AS permission_id,
    NULL AS granted_by,
    NOW() AS created_at,
    NOW() AS updated_at
FROM public.roles r
         CROSS JOIN public.permissions p
WHERE r.name IN ('SUPER_ADMIN', 'ADMIN')
  AND p.name = 'STATISTICS:VIEW'
  AND p.resource = 'statistics'
ON CONFLICT DO NOTHING;

