-- =================================================================
-- Migration V33: Create international_programs table in all tenant schemas
-- Description: Creates table for international programs offered by campuses
-- Author: Stephano Hernandez
-- Date: 2025-01-22
-- Updated: 2025-11-27 - Changed to multi-tenant schema pattern
-- =================================================================

DO $$
DECLARE
    tenant_schema TEXT;
BEGIN
    -- Iterate through all tenant schemas
    FOR tenant_schema IN
        SELECT schema_name
        FROM information_schema.schemata
        WHERE schema_name LIKE 'tenant_%'
    LOOP
        ----------------------------------------------------------------
        -- CREATE TABLE international_programs
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE TABLE IF NOT EXISTS %I.international_programs (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    campus_id UUID,
                    program_type_id UUID NOT NULL,
                    program_name VARCHAR(255) NOT NULL,
                    description TEXT,
                    certification_level_id UUID NOT NULL,
                    accreditation_number VARCHAR(100),
                    start_date DATE,
                    is_visible_public BOOLEAN NOT NULL DEFAULT FALSE,
                    display_order INTEGER NOT NULL DEFAULT 0,
                    logo_url VARCHAR(512),
                    website_url VARCHAR(512),
                    is_active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                    deleted_at TIMESTAMPTZ,
                    created_by UUID,
                    updated_by UUID,
                    deleted_by UUID
                );',
                tenant_schema
            );
            RAISE NOTICE 'Created table %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating table %.international_programs: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD FOREIGN KEYS
        ----------------------------------------------------------------
        BEGIN
            -- FK to public.tenants
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS fk_international_program_tenant;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT fk_international_program_tenant
                 FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE;',
                tenant_schema
            );

            -- FK to campus (same tenant schema)
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS fk_international_program_campus;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT fk_international_program_campus
                 FOREIGN KEY (campus_id) REFERENCES %I.campus(id) ON DELETE SET NULL;',
                tenant_schema, tenant_schema
            );

            -- FK to public.program_type_dict
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS fk_international_program_program_type;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT fk_international_program_program_type
                 FOREIGN KEY (program_type_id) REFERENCES public.program_type_dict(id) ON DELETE RESTRICT;',
                tenant_schema
            );

            -- FK to public.certification_level_dict
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS fk_international_program_certification_level;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT fk_international_program_certification_level
                 FOREIGN KEY (certification_level_id) REFERENCES public.certification_level_dict(id) ON DELETE RESTRICT;',
                tenant_schema
            );

            RAISE NOTICE 'Added foreign keys to %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding foreign keys to %.international_programs: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD UNIQUE CONSTRAINT
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS uk_international_program_campus_type_level;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT uk_international_program_campus_type_level
                 UNIQUE (campus_id, program_type_id, certification_level_id);',
                tenant_schema
            );
            RAISE NOTICE 'Added unique constraint to %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding unique constraint to %.international_programs: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- CREATE INDEXES
        ----------------------------------------------------------------
        BEGIN
            -- Basic indexes
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_tenant 
                 ON %I.international_programs (tenant_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_campus 
                 ON %I.international_programs (campus_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_program_type 
                 ON %I.international_programs (program_type_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_certification_level 
                 ON %I.international_programs (certification_level_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_visible_public 
                 ON %I.international_programs (is_visible_public);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_active 
                 ON %I.international_programs (is_active);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_display_order 
                 ON %I.international_programs (campus_id, display_order);',
                tenant_schema
            );

            -- Composite indexes for common queries
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_campus_visible_active 
                 ON %I.international_programs (campus_id, is_visible_public, is_active);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_international_program_tenant_active 
                 ON %I.international_programs (tenant_id, is_active);',
                tenant_schema
            );

            RAISE NOTICE 'Created indexes on %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating indexes on %.international_programs: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD CHECK CONSTRAINTS
        ----------------------------------------------------------------
        BEGIN
            -- Check display_order is non-negative
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS chk_international_program_display_order_positive;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT chk_international_program_display_order_positive
                 CHECK (display_order >= 0);',
                tenant_schema
            );

            -- Check start_date is not more than 5 years in the future
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 DROP CONSTRAINT IF EXISTS chk_international_program_start_date_future;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.international_programs 
                 ADD CONSTRAINT chk_international_program_start_date_future
                 CHECK (start_date IS NULL OR start_date <= CURRENT_DATE + INTERVAL ''5 years'');',
                tenant_schema
            );

            RAISE NOTICE 'Added check constraints to %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding check constraints to %.international_programs: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD COMMENTS
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'COMMENT ON TABLE %I.international_programs IS ''International programs offered by campuses (IB, Cambridge, AP, etc.)'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.international_programs.campus_id IS ''Campus offering the program. NULL if applies to all campuses of the tenant'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.international_programs.is_visible_public IS ''Whether this program is visible on the public landing page'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.international_programs.display_order IS ''Order for display on public landing (lower numbers appear first)'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.international_programs.accreditation_number IS ''Official accreditation number from the program organization'';',
                tenant_schema
            );

            RAISE NOTICE 'Added comments to %.international_programs', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding comments to %.international_programs: %', tenant_schema, SQLERRM;
        END;

    END LOOP;

    RAISE NOTICE 'Migration V33 completed: international_programs table created in all tenant schemas';
END;
$$;
