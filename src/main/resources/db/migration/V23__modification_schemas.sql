-- =================================================================
-- Migration V23: Modify ownership of the schemas
-- Description: Modify all owners to nexuscore_user
-- Author: Stephano Hernandez
-- Date: 2025-11-05
-- =================================================================
DO $$
    DECLARE
    obj RECORD;
    BEGIN
    FOR obj IN
    SELECT schemaname, tablename
    FROM pg_tables
    WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
        LOOP
            EXECUTE format('ALTER TABLE %I.%I OWNER TO nexuscore_user;', obj.schemaname, obj.tablename);
    END LOOP;

    FOR obj IN
    SELECT schemaname, sequencename
    FROM pg_sequences
    WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
        LOOP
            EXECUTE format('ALTER SEQUENCE %I.%I OWNER TO nexuscore_user;', obj.schemaname, obj.sequencename);
    END LOOP;

    FOR obj IN
    SELECT n.nspname AS schema_name, p.proname AS func_name, pg_get_function_identity_arguments(p.oid) AS args
    FROM pg_proc p
             JOIN pg_namespace n ON n.oid = p.pronamespace
    WHERE n.nspname NOT IN ('pg_catalog', 'information_schema')
        LOOP
            EXECUTE format('ALTER FUNCTION %I.%I(%s) OWNER TO nexuscore_user;', obj.schema_name, obj.func_name, obj.args);
    END LOOP;
    END;
$$;

