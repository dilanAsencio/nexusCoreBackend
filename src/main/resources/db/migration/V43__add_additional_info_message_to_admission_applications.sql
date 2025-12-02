-- =================================================================
-- Migration V43: Add additional_info_message column to admission_applications
-- Description: Add column to store the message sent by admin when requesting additional information
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

DO $$
    DECLARE
        tenant_schema TEXT;
    BEGIN
        FOR tenant_schema IN
            SELECT schema_name
            FROM information_schema.schemata
            WHERE schema_name LIKE 'tenant_%'
            LOOP
                -- Agregar columna additional_info_message
                EXECUTE format('
                    ALTER TABLE %I.admission_applications
                    ADD COLUMN IF NOT EXISTS additional_info_message TEXT;',
                    tenant_schema);
            END LOOP;
    END$$;

