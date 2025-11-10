-- =================================================================
-- Migration V24: Modified calendar column in branch & added geolocalization un campus branch
-- Description: Modified calendar column in branch & added geolocalization un campus branch
-- Author: Stephano Hernandez
-- Date: 2025-11-07
-- =================================================================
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
        SELECT id INTO tenant_id
        FROM public.tenants t
        WHERE t.schema_name = tenant_schema;

        BEGIN
        EXECUTE format($sql$
            DO $inner$
                        BEGIN
                            IF EXISTS (
                                SELECT 1
                                FROM information_schema.columns
                                WHERE table_schema = %L
                                  AND table_name = 'campus'
                                  AND column_name = 'calendar_type'
                            ) THEN
                                EXECUTE format('ALTER TABLE %I.campus DROP COLUMN calendar_type;', %L);
        END IF;
        END;
                        $inner$;
                    $sql$, tenant_schema, tenant_schema, tenant_schema);
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al eliminar calendar_type en %.campus: %', tenant_schema, SQLERRM;
        END;

        BEGIN
        EXECUTE format($sql$
            DO $inner$
                        BEGIN
                            IF NOT EXISTS (
                                SELECT 1
                                FROM information_schema.columns
                                WHERE table_schema = %L
                                  AND table_name = 'campus_branch'
                                  AND column_name = 'calendar_type'
                            ) THEN
                                EXECUTE format('ALTER TABLE %I.campus_branch ADD COLUMN calendar_type varchar(50) NULL;', %L);
        END IF;
        END;
                        $inner$;
                    $sql$, tenant_schema, tenant_schema, tenant_schema);
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar calendar_type en %.campus_branch: %', tenant_schema, SQLERRM;
        END;

        BEGIN
        EXECUTE format('ALTER TABLE %I.campus_branch ALTER COLUMN calendar_type SET STORAGE EXTENDED;', tenant_schema);
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al ajustar storage en %.campus_branch: %', tenant_schema, SQLERRM;
        END;

        BEGIN
        EXECUTE format($sql$
            DO $inner$
                        BEGIN
                            IF NOT EXISTS (
                                SELECT 1
                                FROM information_schema.columns
                                WHERE table_schema = %L
                                  AND table_name = 'campus_branch'
                                  AND column_name = 'latitude'
                            ) THEN
                                EXECUTE format('ALTER TABLE %I.campus_branch ADD COLUMN latitude numeric(10,6) NULL;', %L);
        END IF;
        END;
                        $inner$;
                    $sql$, tenant_schema, tenant_schema, tenant_schema);
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar latitude en %.campus_branch: %', tenant_schema, SQLERRM;
        END;

        BEGIN
        EXECUTE format($sql$
            DO $inner$
                        BEGIN
                            IF NOT EXISTS (
                                SELECT 1
                                FROM information_schema.columns
                                WHERE table_schema = %L
                                  AND table_name = 'campus_branch'
                                  AND column_name = 'longitude'
                            ) THEN
                                EXECUTE format('ALTER TABLE %I.campus_branch ADD COLUMN longitude numeric(10,6) NULL;', %L);
        END IF;
        END;
                        $inner$;
                    $sql$, tenant_schema, tenant_schema, tenant_schema);
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar longitude en %.campus_branch: %', tenant_schema, SQLERRM;
        END;

        BEGIN
        EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_%I_campus_branch_lat_long ON %I.campus_branch(latitude, longitude);',
                tenant_schema,
                tenant_schema
                );
        EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al crear índice lat/long en %.campus_branch: %', tenant_schema, SQLERRM;
        END;

    END LOOP;
END;
$$;
