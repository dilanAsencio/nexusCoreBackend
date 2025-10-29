-- =================================================================
-- Migration V22: Create payments concepts and tables for admission process
-- Description: Create payments concepts and tables for admission process
-- Author: Stephano Hernandez
-- Date: 2025-10-25
-- =================================================================
INSERT INTO public.permissions
("name", description, resource, "action", "module", is_system_permission, is_active, created_at, updated_at)
VALUES('PAYMENT:CONFIGURE', 'Configurar pagos', 'payment', 'create', 'payment', FALSE, TRUE, NOW(), NOW());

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
  AND p."module" IN ('payment')
ON CONFLICT DO NOTHING;

DO $$
    DECLARE
        tenant_schema TEXT;
        tenant_id UUID;
    BEGIN
        FOR tenant_schema IN
            SELECT schema_name
            FROM information_schema.schemata
            WHERE schema_name LIKE 'tenant_%'
            LOOP
                SELECT id INTO tenant_id FROM public.tenants t WHERE t.schema_name = tenant_schema;

                EXECUTE format($sql$
                CREATE TABLE IF NOT EXISTS %I.payment_concepts (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    purpose_id UUID NOT NULL REFERENCES public.payment_purpose_dict(id),
                    name VARCHAR(200) NOT NULL,
                    academic_year INTEGER NOT NULL CHECK (academic_year >= 2024),
                    payment_from DATE NOT NULL,
                    payment_until DATE NOT NULL,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMPTZ DEFAULT now(),
                    updated_at TIMESTAMPTZ,
                    deleted_at TIMESTAMPTZ,
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    CONSTRAINT check_dates CHECK (payment_until > payment_from),
                    CONSTRAINT uq_tenant_year_purpose UNIQUE (tenant_id, academic_year, purpose_id, is_active)
                );

                CREATE INDEX IF NOT EXISTS idx_%1$I_payment_concepts_tenant_id ON %1$I.payment_concepts(tenant_id);
                CREATE INDEX IF NOT EXISTS idx_%1$I_payment_concepts_purpose_id ON %1$I.payment_concepts(purpose_id);
                CREATE INDEX IF NOT EXISTS idx_%1$I_payment_concepts_year ON %1$I.payment_concepts(academic_year);
            $sql$, tenant_schema);

                EXECUTE format($sql$
                CREATE TABLE IF NOT EXISTS %I.payment_concept_amounts (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    concept_id UUID NOT NULL REFERENCES %I.payment_concepts(id) ON DELETE CASCADE,
                    grade_id UUID NOT NULL REFERENCES %I.academic_grade(id),
                    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
                    currency VARCHAR(10) NOT NULL DEFAULT 'COP',
                    created_at TIMESTAMPTZ DEFAULT now(),
                    updated_at TIMESTAMPTZ,
                    created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                    updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL
                );

                CREATE INDEX IF NOT EXISTS idx_%1$I_payment_concept_amounts_concept_id ON %1$I.payment_concept_amounts(concept_id);
                CREATE INDEX IF NOT EXISTS idx_%1$I_payment_concept_amounts_grade_id ON %1$I.payment_concept_amounts(grade_id);
            $sql$, tenant_schema, tenant_schema, tenant_schema);

            END LOOP;
    END;
$$;
