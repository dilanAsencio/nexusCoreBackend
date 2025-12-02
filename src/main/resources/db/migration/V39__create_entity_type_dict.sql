-- =================================================================
-- Migration V39: Create entity_type_dict table in public schema
-- Description: Creates dictionary table for entity types
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

-- ================================================================
-- Create entity_type_dict table in public schema
-- ================================================================
CREATE TABLE IF NOT EXISTS public.entity_type_dict (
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
    CONSTRAINT fk_entity_type_status FOREIGN KEY (status_id) REFERENCES public.status(id) ON DELETE RESTRICT,
    CONSTRAINT fk_entity_type_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_entity_type_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_entity_type_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL
);

-- Indexes for entity_type_dict
CREATE INDEX IF NOT EXISTS idx_entity_type_code ON public.entity_type_dict (code);
CREATE INDEX IF NOT EXISTS idx_entity_type_active ON public.entity_type_dict (is_active);
CREATE INDEX IF NOT EXISTS idx_entity_type_status_id ON public.entity_type_dict (status_id);
CREATE INDEX IF NOT EXISTS idx_entity_type_created_by ON public.entity_type_dict (created_by);
CREATE INDEX IF NOT EXISTS idx_entity_type_updated_by ON public.entity_type_dict (updated_by);
CREATE INDEX IF NOT EXISTS idx_entity_type_deleted_by ON public.entity_type_dict (deleted_by);

-- ================================================================
-- Insert initial entity types
-- ================================================================
INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
SELECT 
    'USER',
    'Usuario',
    'Imágenes asociadas a usuarios',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
SELECT 
    'NEWS',
    'Noticia',
    'Imágenes asociadas a noticias',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
SELECT 
    'CAMPUS',
    'Campus',
    'Imágenes asociadas a campus',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
SELECT 
    'CAMPUS_BRANCH',
    'Sede de Campus',
    'Imágenes asociadas a sedes de campus',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
SELECT 
    'PERSON',
    'Persona',
    'Imágenes asociadas a personas',
    s.id,
    TRUE
FROM public.status s
WHERE s.code = 'ACTIVE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.entity_type_dict (code, name, description, status_id, is_active)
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
COMMENT ON TABLE public.entity_type_dict IS 'Dictionary table for entity types (USER, NEWS, CAMPUS, CAMPUS_BRANCH, PERSON, BANNER, etc.)';
COMMENT ON COLUMN public.entity_type_dict.code IS 'Unique code for the entity type (e.g., USER, NEWS)';
COMMENT ON COLUMN public.entity_type_dict.status_id IS 'Foreign key to public.status for entity type status management';

