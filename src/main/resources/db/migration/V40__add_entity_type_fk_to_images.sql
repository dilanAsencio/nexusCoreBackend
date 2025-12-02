-- =================================================================
-- Migration V40: Add entity_type_id FK to images table
-- Description: Modifies images table to use FK to entity_type_dict instead of String
-- Author: NexusCore Development Team
-- Date: 2025-11-28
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
        -- Add entity_type_id column
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD COLUMN IF NOT EXISTS entity_type_id UUID;',
                tenant_schema
            );
            RAISE NOTICE 'Added entity_type_id column to %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding entity_type_id to %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Migrate existing data: convert entity_type String to entity_type_id UUID
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'UPDATE %I.images i
                 SET entity_type_id = etd.id
                 FROM public.entity_type_dict etd
                 WHERE i.entity_type = etd.code
                   AND i.entity_type_id IS NULL;',
                tenant_schema
            );
            RAISE NOTICE 'Migrated entity_type data in %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error migrating entity_type data in %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Add foreign key constraint
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP CONSTRAINT IF EXISTS fk_image_entity_type;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD CONSTRAINT fk_image_entity_type
                 FOREIGN KEY (entity_type_id) REFERENCES public.entity_type_dict(id) ON DELETE RESTRICT;',
                tenant_schema
            );
            RAISE NOTICE 'Added FK constraint fk_image_entity_type to %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding FK constraint to %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Make entity_type_id NOT NULL after migration
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ALTER COLUMN entity_type_id SET NOT NULL;',
                tenant_schema
            );
            RAISE NOTICE 'Set entity_type_id as NOT NULL in %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error setting entity_type_id as NOT NULL in %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Create index for entity_type_id
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_entity_type_id 
                 ON %I.images (entity_type_id);',
                tenant_schema
            );
            RAISE NOTICE 'Created index idx_images_entity_type_id on %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating index on %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Drop old entity_type column
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP COLUMN IF EXISTS entity_type;',
                tenant_schema
            );
            RAISE NOTICE 'Dropped entity_type column from %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error dropping entity_type column from %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Update composite index to use entity_type_id instead of entity_type
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'DROP INDEX IF EXISTS %I.idx_images_entity;',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_entity 
                 ON %I.images (entity_type_id, entity_id);',
                tenant_schema
            );
            RAISE NOTICE 'Updated composite index idx_images_entity on %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error updating composite index on %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- Update category_entity composite index if it exists
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'DROP INDEX IF EXISTS %I.idx_images_category_entity;',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_category_entity 
                 ON %I.images (category_id, entity_type_id, entity_id);',
                tenant_schema
            );
            RAISE NOTICE 'Updated composite index idx_images_category_entity on %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error updating category_entity index on %.images: %', tenant_schema, SQLERRM;
        END;

    END LOOP;

    RAISE NOTICE 'Migration V40 completed: entity_type_id FK added to images tables in all tenant schemas';
END;
$$;

