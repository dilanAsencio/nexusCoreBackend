-- =================================================================
-- Migration V18: Created status table, insert basic statuses, modify user and person table
-- Description: Create status table, insert basic statuses, modify user table and all the person table in different schemas
-- Author: Stephano Hernandez
-- Date: 2025-09-23
-- =================================================================

CREATE TABLE IF NOT EXISTS public.status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    CONSTRAINT fk_status_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_status_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_status_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL
    );

-- Índices para las FKs del status
CREATE INDEX IF NOT EXISTS idx_status_created_by ON public.status (created_by);
CREATE INDEX IF NOT EXISTS idx_status_updated_by ON public.status (updated_by);
CREATE INDEX IF NOT EXISTS idx_status_deleted_by ON public.status (deleted_by);

-- Insertar estados base
INSERT INTO public.status (code, name, description, created_by) VALUES
    ('ACTIVE', 'Activo', 'Elemento habilitado en el sistema', NULL),
    ('INACTIVE', 'Inactivo', 'Elemento registrado pero no en uso', NULL),
    ('BLOCKED', 'Bloqueado', 'Elemento restringido temporalmente', NULL),
    ('DISABLED', 'Deshabilitado', 'Elemento desactivado por decisión administrativa', NULL),
    ('PENDING', 'Pendiente', 'Elemento en espera de validación', NULL),
    ('APPROVED', 'Aprobado', 'Elemento aprobado', NULL),
    ('REJECTED', 'Rejected', 'Elemento rechazado', NULL),
    ('UNDER_REVIEW', 'Under review', 'Elemento bajo revision administrativa', NULL)
    ON CONFLICT (code) DO NOTHING;

-- Agregar status_id a users
ALTER TABLE public.users ADD COLUMN IF NOT EXISTS status_id UUID REFERENCES public.status(id);
CREATE INDEX IF NOT EXISTS idx_users_status_id ON public.users (status_id);

UPDATE public.users
SET status_id = (SELECT id FROM public.status WHERE code = 'ACTIVE')
WHERE status_id IS NULL;

-- Procesar cada esquema tenant
DO $$
DECLARE
tenant_schema TEXT;
BEGIN
    FOR tenant_schema IN
    SELECT schema_name
    FROM information_schema.schemata
    WHERE schema_name LIKE 'tenant_%'
        LOOP
            -- Agregar columna status_id
            EXECUTE format('
                ALTER TABLE %I.person
                ADD COLUMN IF NOT EXISTS status_id UUID REFERENCES public.status(id);',
                tenant_schema);

    -- Crear índice para status_id
    EXECUTE format('
                CREATE INDEX IF NOT EXISTS %I_person_status_id_idx
                ON %I.person (status_id);',
                   tenant_schema, tenant_schema);

    -- Migrar status textual si existe la columna
    BEGIN
    EXECUTE format('
                    UPDATE %I.person p
                    SET status_id = (
                        SELECT s.id FROM public.status s WHERE UPPER(p.status) = s.code
                    )
                    WHERE p.status IS NOT NULL;',
                   tenant_schema);
    EXCEPTION WHEN undefined_column THEN
                RAISE NOTICE 'Columna status no encontrada en %.person, se omite migración', tenant_schema;
    END;

            -- Asignar ACTIVE por defecto
    EXECUTE format('
                UPDATE %I.person
                SET status_id = (SELECT id FROM public.status WHERE code = ''ACTIVE'')
                WHERE status_id IS NULL;',
                   tenant_schema);

    -- Eliminar columna status antigua
    BEGIN
    EXECUTE format('ALTER TABLE %I.person DROP COLUMN IF EXISTS status;', tenant_schema);
    EXCEPTION WHEN undefined_column THEN
                NULL;
    END;

            -- Agregar user_id con FK
    EXECUTE format('
                ALTER TABLE %I.person
                ADD COLUMN IF NOT EXISTS user_id UUID NULL;',
                   tenant_schema);

    BEGIN
    EXECUTE format('
                    ALTER TABLE %I.person
                    ADD CONSTRAINT %I_person_user_fk
                    FOREIGN KEY (user_id) REFERENCES public.users(id)
                    ON DELETE SET NULL;',
                   tenant_schema, tenant_schema);
    EXCEPTION
                WHEN duplicate_object THEN
                    RAISE NOTICE 'Constraint ya existe en schema %', tenant_schema;
    END;

            -- Crear índice para user_id
    EXECUTE format('
                CREATE INDEX IF NOT EXISTS %I_person_user_id_idx
                ON %I.person (user_id);',
                   tenant_schema, tenant_schema);
    END LOOP;
END$$;

