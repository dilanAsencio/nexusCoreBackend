-- =================================================================
-- Migration V29: Add status_id and territory_id to campus and campus_branch
-- Description: Adds status_id fields with FK to public.status and territory_id to campus with FK to public.territories.
-- Author: Stephano Hernandez
-- Date: 2025-11-20
-- =================================================================

DO $$
DECLARE
    tenant_schema TEXT;
    active_status_id UUID;
BEGIN
    -- Get ACTIVE status ID
    SELECT id INTO active_status_id
    FROM public.status
    WHERE code = 'ACTIVE'
    LIMIT 1;

    IF active_status_id IS NULL THEN
        RAISE EXCEPTION 'ACTIVE status not found in public.status table';
    END IF;

    -- Iterate through all tenant schemas
    FOR tenant_schema IN
        SELECT schema_name
        FROM information_schema.schemata
        WHERE schema_name LIKE 'tenant_%'
    LOOP

        ----------------------------------------------------------------
        -- CAMPUS
        ----------------------------------------------------------------
        BEGIN
            -- Add status_id column
            EXECUTE format(
                'ALTER TABLE %I.campus ADD COLUMN IF NOT EXISTS status_id UUID;',
                tenant_schema
            );

            -- Set default temporarily
            EXECUTE format(
                'ALTER TABLE %I.campus ALTER COLUMN status_id SET DEFAULT %L;',
                tenant_schema,
                active_status_id
            );

            -- Update existing rows
            EXECUTE format(
                'UPDATE %I.campus SET status_id = %L WHERE status_id IS NULL;',
                tenant_schema,
                active_status_id
            );

            -- Add FK
            EXECUTE format(
                'ALTER TABLE %I.campus DROP CONSTRAINT IF EXISTS fk_campus_status_id;',
                tenant_schema
            );

            EXECUTE format(
                'ALTER TABLE %I.campus ADD CONSTRAINT fk_campus_status_id
                 FOREIGN KEY (status_id) REFERENCES public.status(id);',
                tenant_schema
            );

            -- Drop default
            EXECUTE format(
                'ALTER TABLE %I.campus ALTER COLUMN status_id DROP DEFAULT;',
                tenant_schema
            );

            -- Index
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_campus_status_id ON %I.campus(status_id);',
                tenant_schema
            );

            -- Add territory_id column
            EXECUTE format(
                'ALTER TABLE %I.campus ADD COLUMN IF NOT EXISTS territory_id UUID;',
                tenant_schema
            );

            -- Add FK for territory
            EXECUTE format(
                'ALTER TABLE %I.campus DROP CONSTRAINT IF EXISTS fk_campus_territory_id;',
                tenant_schema
            );

            EXECUTE format(
                'ALTER TABLE %I.campus ADD CONSTRAINT fk_campus_territory_id
                 FOREIGN KEY (territory_id) REFERENCES public.territories(id);',
                tenant_schema
            );

            -- Index for territory_id
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_campus_territory_id ON %I.campus(territory_id);',
                tenant_schema
            );
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding status_id/territory_id to %.campus: %', tenant_schema, SQLERRM;
        END;


        ----------------------------------------------------------------
        -- CAMPUS BRANCH
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.campus_branch ADD COLUMN IF NOT EXISTS status_id UUID;',
                tenant_schema
            );

            EXECUTE format(
                'ALTER TABLE %I.campus_branch ALTER COLUMN status_id SET DEFAULT %L;',
                tenant_schema,
                active_status_id
            );

            EXECUTE format(
                'UPDATE %I.campus_branch SET status_id = %L WHERE status_id IS NULL;',
                tenant_schema,
                active_status_id
            );

            EXECUTE format(
                'ALTER TABLE %I.campus_branch DROP CONSTRAINT IF EXISTS fk_branch_status_id;',
                tenant_schema
            );

            EXECUTE format(
                'ALTER TABLE %I.campus_branch ADD CONSTRAINT fk_branch_status_id
                 FOREIGN KEY (status_id) REFERENCES public.status(id);',
                tenant_schema
            );

            EXECUTE format(
                'ALTER TABLE %I.campus_branch ALTER COLUMN status_id DROP DEFAULT;',
                tenant_schema
            );

            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_branch_status_id ON %I.campus_branch(status_id);',
                tenant_schema
            );
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding status_id to %.campus_branch: %', tenant_schema, SQLERRM;
        END;

    END LOOP;
END;
$$;


-- Comments for documentation
COMMENT ON COLUMN campus.status_id IS 'Status ID referencing public.status(id) for campus status management';
COMMENT ON COLUMN campus.territory_id IS 'Territory ID referencing public.territories(id) for campus geographic location';
COMMENT ON COLUMN campus_branch.status_id IS 'Status ID referencing public.status(id) for branch status management';
