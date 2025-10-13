-- =================================================================
-- Migration V19: Created Pre-registration tables
-- Description: Create pre-registration in all tenant schemas
-- Author: Stephano Hernandez
-- Date: 2025-10-04
-- =================================================================

INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('VIEW_PRE_REGISTRATIONS', 'Visualizar pre registros', 'admission', 'read', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('REJECT_PRE_REGISTRATIONS', 'Rechazar pre registros', 'admission', 'update', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('APPROVE_PRE_REGISTRATIONS', 'Aprobar pre registros', 'approve_admission', 'update', 'admission', FALSE, TRUE, NOW(), NOW());
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('REVIEW_PRE_REGISTRATIONS', 'Revisar pre registros', 'review_admission', 'read', 'admission', FALSE, TRUE, NOW(), NOW());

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
  AND p."module" = 'admission';

DO $$
DECLARE
    tenant_schema TEXT;
    active_status UUID;
	tenant_id UUID;
BEGIN
    SELECT id INTO active_status FROM public.status WHERE code = 'ACTIVE';

    FOR tenant_schema IN
        SELECT schema_name
        FROM information_schema.schemata
        WHERE schema_name LIKE 'tenant_%'
    LOOP

    SELECT id INTO tenant_id FROM public.tenants t where schema_name = tenant_schema;

    -- document_type
    EXECUTE format($sql$
        CREATE TABLE IF NOT EXISTS %I.document_type (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    code VARCHAR(50) NOT NULL,
                    name VARCHAR(150) NOT NULL,
                    description TEXT,
                    status_id UUID NOT NULL REFERENCES public.status(id),
                    is_required BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMPTZ DEFAULT now(),
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_at TIMESTAMPTZ DEFAULT now(),
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    deleted_at TIMESTAMPTZ,
                    deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    CONSTRAINT uk_%1$I_document_type_code UNIQUE (tenant_id, code)
                );
    CREATE INDEX IF NOT EXISTS idx_%1$I_document_type_tenant ON %1$I.document_type(tenant_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_document_type_status ON %1$I.document_type(status_id);
    $sql$, tenant_schema);

            -- inserts document_type
    EXECUTE format($sql$
                       INSERT INTO %I.document_type (tenant_id, code, name, description, status_id, is_required, created_at)
                VALUES
                    (%L, 'ID_CARD', 'Documento de Identidad', 'Documento nacional de identificación del estudiante o acudiente.', %L, TRUE, now()),
                   (%L, 'BIRTH_CERTIFICATE', 'Certificado de Nacimiento', 'Documento oficial que acredita el nacimiento del estudiante.', %L, TRUE, now()),
                   (%L, 'ADDRESS_PROOF', 'Comprobante de Domicilio', 'Documento que acredita el lugar de residencia del estudiante.', %L, FALSE, now()),
                   (%L, 'VACCINATION_CARD', 'Carné de Vacunación', 'Registro de vacunación del estudiante, requerido para ciertos niveles educativos.', %L, FALSE, now()),
                   (%L, 'SCHOOL_RECORD', 'Certificado Académico Anterior', 'Certificado o boletín de calificaciones de la institución anterior.', %L, FALSE, now()),
                   (%L, 'PARENT_ID', 'Documento del Acudiente', 'Documento de identidad del padre, madre o tutor legal.', %L, TRUE, now()),
                   (%L, 'PHOTO', 'Fotografía del Estudiante', 'Foto reciente tipo documento del estudiante.', %L, TRUE, now())
                       ON CONFLICT (tenant_id, code) DO NOTHING;
    $sql$, tenant_schema, tenant_id, active_status, tenant_id, active_status, tenant_id, active_status, tenant_id, active_status, tenant_id, active_status, tenant_id, active_status, tenant_id, active_status);

            -- pre_registration
    EXECUTE format($sql$
        CREATE TABLE IF NOT EXISTS %I.pre_registration (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    parent_user_id UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    campus_id UUID REFERENCES %I.campus(id) ON DELETE SET NULL,
                    student_info JSONB NOT NULL,
                    status_id UUID NOT NULL REFERENCES public.status(id),
                    rejection_reason TEXT,
                    reviewed_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    reviewed_at TIMESTAMPTZ,
                    submitted_at TIMESTAMPTZ DEFAULT now(),
                    custom_fields JSONB,
                    created_at TIMESTAMPTZ DEFAULT now(),
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_at TIMESTAMPTZ DEFAULT now(),
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    deleted_at TIMESTAMPTZ,
                    deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL
                );
    CREATE INDEX IF NOT EXISTS idx_%1$I_pre_registration_tenant ON %1$I.pre_registration(tenant_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_pre_registration_status ON %1$I.pre_registration(status_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_pre_registration_campus ON %1$I.pre_registration(campus_id);
    $sql$, tenant_schema, tenant_schema);

            -- pre_registration_document
    EXECUTE format($sql$
        CREATE TABLE IF NOT EXISTS %I.pre_registration_document (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    pre_registration_id UUID NOT NULL REFERENCES %I.pre_registration(id) ON DELETE CASCADE,
                    document_type_id UUID NOT NULL REFERENCES %I.document_type(id) ON DELETE RESTRICT,
                    file_name VARCHAR(255) NOT NULL,



                    file_url TEXT NOT NULL,
                    uploaded_at TIMESTAMPTZ DEFAULT now(),
                    is_verified BOOLEAN DEFAULT FALSE,
                    status_id UUID NOT NULL REFERENCES public.status(id),
                    created_at TIMESTAMPTZ DEFAULT now(),
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_at TIMESTAMPTZ DEFAULT now(),
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    deleted_at TIMESTAMPTZ,
                    deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL
                );
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_doc_tenant ON %1$I.pre_registration_document(tenant_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_doc_status ON %1$I.pre_registration_document(status_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_doc_type ON %1$I.pre_registration_document(document_type_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_doc_prereg ON %1$I.pre_registration_document(pre_registration_id);
    $sql$, tenant_schema, tenant_schema, tenant_schema);

            -- pre_registration_status_history
    EXECUTE format($sql$
        CREATE TABLE IF NOT EXISTS %I.pre_registration_status_history (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    pre_registration_id UUID NOT NULL REFERENCES %I.pre_registration(id) ON DELETE CASCADE,
                    previous_status_id UUID REFERENCES public.status(id),
                    new_status_id UUID NOT NULL REFERENCES public.status(id),
                    changed_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    reason TEXT,
                    changed_at TIMESTAMPTZ DEFAULT now()
                );
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_statushist_tenant ON %1$I.pre_registration_status_history(tenant_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_statushist_prereg ON %1$I.pre_registration_status_history(pre_registration_id);
    $sql$, tenant_schema, tenant_schema);

            -- pre_registration_review
    EXECUTE format($sql$
        CREATE TABLE IF NOT EXISTS %I.pre_registration_review (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    pre_registration_id UUID NOT NULL REFERENCES %I.pre_registration(id) ON DELETE CASCADE,
                    reviewer_id UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    comments TEXT,
                    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
                    status_id UUID NOT NULL REFERENCES public.status(id),
                    created_at TIMESTAMPTZ DEFAULT now(),
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_at TIMESTAMPTZ DEFAULT now(),
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    deleted_at TIMESTAMPTZ,
                    deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL
                );
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_review_tenant ON %1$I.pre_registration_review(tenant_id);
    CREATE INDEX IF NOT EXISTS idx_%1$I_prereg_review_prereg ON %1$I.pre_registration_review(pre_registration_id);
    $sql$, tenant_schema, tenant_schema);

    END LOOP;
END;
$$;
