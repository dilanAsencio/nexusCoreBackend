-- =================================================================
-- Migration V35: Create image_category_dict table in public schema
-- Description: Creates dictionary table for image categories
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

-- ================================================================
-- Create image_category_dict table in public schema
-- ================================================================
CREATE TABLE IF NOT EXISTS public.image_category_dict (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status_id UUID NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    CONSTRAINT fk_image_category_status FOREIGN KEY (status_id) REFERENCES public.status(id) ON DELETE RESTRICT,
    CONSTRAINT fk_image_category_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_image_category_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_image_category_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL
);

-- Indexes for image_category_dict
CREATE INDEX IF NOT EXISTS idx_image_category_code ON public.image_category_dict (code);
CREATE INDEX IF NOT EXISTS idx_image_category_active ON public.image_category_dict (is_active);
CREATE INDEX IF NOT EXISTS idx_image_category_status_id ON public.image_category_dict (status_id);
CREATE INDEX IF NOT EXISTS idx_image_category_created_by ON public.image_category_dict (created_by);
CREATE INDEX IF NOT EXISTS idx_image_category_updated_by ON public.image_category_dict (updated_by);
CREATE INDEX IF NOT EXISTS idx_image_category_deleted_by ON public.image_category_dict (deleted_by);

-- ================================================================
-- Insert initial image categories
-- ================================================================
INSERT INTO public.image_category_dict (code, name, description, status_id, is_active)
SELECT 
    'PROFILE',
    'Perfil',
    'Imágenes de perfil de usuarios',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_category_dict (code, name, description, status_id, is_active)
SELECT 
    'GALLERY',
    'Galería',
    'Imágenes de galería',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_category_dict (code, name, description, status_id, is_active)
SELECT 
    'NEWS',
    'Noticias',
    'Imágenes para artículos de noticias',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.image_category_dict (code, name, description, status_id, is_active)
SELECT 
    'BANNER',
    'Banner',
    'Imágenes de banner publicitario',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

-- Comments for documentation
COMMENT ON TABLE public.image_category_dict IS 'Dictionary table for image categories (PROFILE, GALLERY, NEWS, BANNER, etc.)';
COMMENT ON COLUMN public.image_category_dict.code IS 'Unique code for the category (e.g., PROFILE, GALLERY)';
COMMENT ON COLUMN public.image_category_dict.status_id IS 'Foreign key to public.status for category status management';

