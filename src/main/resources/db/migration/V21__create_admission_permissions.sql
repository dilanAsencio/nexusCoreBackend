-- =================================================================
-- Migration V20: Created admission permission
-- Description: Created admission permission
-- Author: Stephano Hernandez
-- Date: 2025-10-12
-- =================================================================
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_PROCESS:CREATE', 'Crear proceso de admision', 'admission_process', 'create', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_PROCESS:READ', 'Obtener proceso de admision', 'admission_process', 'read', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_PROCESS:UPDATE', 'Actualizar proceso de admision', 'admission_process', 'update', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_APPLICATION:READ', 'Obtener aplicaciones', 'admission_applications', 'read', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_APPLICATION:APPROVE', 'Aprobar aplicaciones de admision', 'admission_applications_approve', 'update', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_APPLICATION:REJECT', 'Rechazar aplicaciones de admision', 'admission_applications_reject', 'update', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('ADMISSION_APPLICATION:COMMENT', 'Comentar las aplicaciones de admision', 'admission_applications_comment', 'create', 'admission', FALSE, TRUE, NOW(), NOW());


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
  AND p."module" IN ('admission')
ON CONFLICT DO NOTHING;


INSERT INTO public.status (code, name, description, created_by) VALUES
    ('DRAFT', 'draft', 'Borrador inicial', NULL),
    ('CLOSED', 'Closed', 'Elemento cerrado por administrador', NULL),
    ('PAUSED', 'Paused', 'Elemento pausado por administrador', NULL),
    ('IN_PROGRESS', 'En progreso', 'Elemento en progreso', NULL)
ON CONFLICT (code) DO NOTHING;
