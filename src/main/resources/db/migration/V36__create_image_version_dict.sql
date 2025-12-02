-- =================================================================
-- Migration V36: Create image_version_dict table in public schema
-- Description: Creates dictionary table for image versions with processing configuration
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

-- ================================================================
-- Create image_version_dict table in public schema
-- ================================================================
CREATE TABLE IF NOT EXISTS public.image_version_dict (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    width INTEGER,
    height INTEGER,
    quality DECIMAL(3,2) DEFAULT 0.85,
    format VARCHAR(10) DEFAULT 'JPEG',
    status_id UUID NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    CONSTRAINT fk_image_version_status FOREIGN KEY (status_id) REFERENCES public.status(id) ON DELETE RESTRICT,
    CONSTRAINT fk_image_version_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_image_version_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_image_version_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT chk_image_version_quality CHECK (quality >= 0.1 AND quality <= 1.0),
    CONSTRAINT chk_image_version_dimensions CHECK (width IS NULL OR width > 0),
    CONSTRAINT chk_image_version_dimensions_height CHECK (height IS NULL OR height > 0)
);

-- Indexes for image_version_dict
CREATE INDEX IF NOT EXISTS idx_image_version_code ON public.image_version_dict (code);
CREATE INDEX IF NOT EXISTS idx_image_version_active ON public.image_version_dict (is_active);
CREATE INDEX IF NOT EXISTS idx_image_version_status_id ON public.image_version_dict (status_id);
CREATE INDEX IF NOT EXISTS idx_image_version_created_by ON public.image_version_dict (created_by);
CREATE INDEX IF NOT EXISTS idx_image_version_updated_by ON public.image_version_dict (updated_by);
CREATE INDEX IF NOT EXISTS idx_image_version_deleted_by ON public.image_version_dict (deleted_by);

-- ================================================================
-- Insert initial image versions
-- ================================================================
INSERT INTO public.image_version_dict (code, name, description, width, height, quality, format, status_id, is_active)
SELECT 
    'ORIGINAL',
    'Original',
    'Versión original sin procesamiento',
    NULL,
    NULL,
    1.0,
    'ORIGINAL',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_version_dict (code, name, description, width, height, quality, format, status_id, is_active)
SELECT 
    'OPTIMIZED',
    'Optimizada',
    'Versión optimizada con compresión',
    1920,
    1080,
    0.85,
    'JPEG',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_version_dict (code, name, description, width, height, quality, format, status_id, is_active)
SELECT 
    'THUMBNAIL',
    'Miniatura',
    'Versión miniatura para listados',
    300,
    300,
    0.75,
    'JPEG',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_version_dict (code, name, description, width, height, quality, format, status_id, is_active)
SELECT 
    'WEBP',
    'WebP',
    'Versión en formato WebP optimizado',
    1920,
    1080,
    0.80,
    'WEBP',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

-- Comments for documentation
COMMENT ON TABLE public.image_version_dict IS 'Dictionary table for image versions with processing configuration (ORIGINAL, OPTIMIZED, THUMBNAIL, WEBP)';
COMMENT ON COLUMN public.image_version_dict.code IS 'Unique code for the version (e.g., ORIGINAL, OPTIMIZED, THUMBNAIL, WEBP)';
COMMENT ON COLUMN public.image_version_dict.width IS 'Target width in pixels (NULL means no resize)';
COMMENT ON COLUMN public.image_version_dict.height IS 'Target height in pixels (NULL means no resize)';
COMMENT ON COLUMN public.image_version_dict.quality IS 'Compression quality (0.1 to 1.0)';
COMMENT ON COLUMN public.image_version_dict.format IS 'Output format (JPEG, PNG, WEBP, ORIGINAL)';

