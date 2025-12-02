-- =================================================================
-- Migration V37: Create images and image_versions tables in all tenant schemas
-- Description: Creates tables for image storage and versions in each tenant schema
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
        -- CREATE TABLE images
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE TABLE IF NOT EXISTS %I.images (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    tenant_id UUID NOT NULL,
                    category_id UUID NOT NULL,
                    entity_type VARCHAR(100) NOT NULL,
                    entity_id UUID NOT NULL,
                    original_filename VARCHAR(255) NOT NULL,
                    mime_type VARCHAR(100) NOT NULL,
                    file_size BIGINT NOT NULL,
                    status_id UUID NOT NULL,
                    is_active BOOLEAN NOT NULL DEFAULT TRUE,
                    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                    uploaded_by UUID
                );',
                tenant_schema
            );
            RAISE NOTICE 'Created table %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating table %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- CREATE TABLE image_versions
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE TABLE IF NOT EXISTS %I.image_versions (
                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    image_id UUID NOT NULL,
                    version_id UUID NOT NULL,
                    file_path VARCHAR(512) NOT NULL,
                    file_url VARCHAR(512) NOT NULL,
                    width INTEGER,
                    height INTEGER,
                    file_size BIGINT NOT NULL,
                    mime_type VARCHAR(100) NOT NULL,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                    CONSTRAINT uk_image_version_image_version UNIQUE (image_id, version_id)
                );',
                tenant_schema
            );
            RAISE NOTICE 'Created table %.image_versions', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating table %.image_versions: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD FOREIGN KEYS for images table
        ----------------------------------------------------------------
        BEGIN
            -- FK to public.tenants
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP CONSTRAINT IF EXISTS fk_image_tenant;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD CONSTRAINT fk_image_tenant
                 FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE;',
                tenant_schema
            );

            -- FK to public.image_category_dict
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP CONSTRAINT IF EXISTS fk_image_category;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD CONSTRAINT fk_image_category
                 FOREIGN KEY (category_id) REFERENCES public.image_category_dict(id) ON DELETE RESTRICT;',
                tenant_schema
            );

            -- FK to public.status
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP CONSTRAINT IF EXISTS fk_image_status;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD CONSTRAINT fk_image_status
                 FOREIGN KEY (status_id) REFERENCES public.status(id) ON DELETE RESTRICT;',
                tenant_schema
            );

            -- FK to public.users (uploaded_by)
            EXECUTE format(
                'ALTER TABLE %I.images 
                 DROP CONSTRAINT IF EXISTS fk_image_uploaded_by;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.images 
                 ADD CONSTRAINT fk_image_uploaded_by
                 FOREIGN KEY (uploaded_by) REFERENCES public.users(id) ON DELETE SET NULL;',
                tenant_schema
            );

            RAISE NOTICE 'Added foreign keys to %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding foreign keys to %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD FOREIGN KEYS for image_versions table
        ----------------------------------------------------------------
        BEGIN
            -- FK to images
            EXECUTE format(
                'ALTER TABLE %I.image_versions 
                 DROP CONSTRAINT IF EXISTS fk_image_version_image;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.image_versions 
                 ADD CONSTRAINT fk_image_version_image
                 FOREIGN KEY (image_id) REFERENCES %I.images(id) ON DELETE CASCADE;',
                tenant_schema, tenant_schema
            );

            -- FK to public.image_version_dict
            EXECUTE format(
                'ALTER TABLE %I.image_versions 
                 DROP CONSTRAINT IF EXISTS fk_image_version_version_dict;',
                tenant_schema
            );
            EXECUTE format(
                'ALTER TABLE %I.image_versions 
                 ADD CONSTRAINT fk_image_version_version_dict
                 FOREIGN KEY (version_id) REFERENCES public.image_version_dict(id) ON DELETE RESTRICT;',
                tenant_schema
            );

            RAISE NOTICE 'Added foreign keys to %.image_versions', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding foreign keys to %.image_versions: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- CREATE INDEXES for images table
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_tenant 
                 ON %I.images (tenant_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_category 
                 ON %I.images (category_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_entity 
                 ON %I.images (entity_type, entity_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_active 
                 ON %I.images (is_active);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_status 
                 ON %I.images (status_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_uploaded_by 
                 ON %I.images (uploaded_by);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_tenant_active 
                 ON %I.images (tenant_id, is_active);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_images_category_entity 
                 ON %I.images (category_id, entity_type, entity_id);',
                tenant_schema
            );

            RAISE NOTICE 'Created indexes on %.images', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating indexes on %.images: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- CREATE INDEXES for image_versions table
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_image_versions_image 
                 ON %I.image_versions (image_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_image_versions_version 
                 ON %I.image_versions (version_id);',
                tenant_schema
            );
            EXECUTE format(
                'CREATE INDEX IF NOT EXISTS idx_image_versions_image_version 
                 ON %I.image_versions (image_id, version_id);',
                tenant_schema
            );

            RAISE NOTICE 'Created indexes on %.image_versions', tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error creating indexes on %.image_versions: %', tenant_schema, SQLERRM;
        END;

        ----------------------------------------------------------------
        -- ADD COMMENTS
        ----------------------------------------------------------------
        BEGIN
            EXECUTE format(
                'COMMENT ON TABLE %I.images IS ''Images uploaded to the system with metadata'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON TABLE %I.image_versions IS ''Different versions of each image (original, optimized, thumbnail, webp)'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.images.entity_type IS ''Type of entity this image belongs to (e.g., USER, NEWS, CAMPUS)'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.images.entity_id IS ''ID of the entity this image belongs to'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.image_versions.file_path IS ''Physical path to the image file on disk'';',
                tenant_schema
            );
            EXECUTE format(
                'COMMENT ON COLUMN %I.image_versions.file_url IS ''Public URL to access the image'';',
                tenant_schema
            );

            RAISE NOTICE 'Added comments to %.images and %.image_versions', tenant_schema, tenant_schema;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE 'Error adding comments: %', SQLERRM;
        END;

    END LOOP;

    RAISE NOTICE 'Migration V37 completed: images and image_versions tables created in all tenant schemas';
END;
$$;

