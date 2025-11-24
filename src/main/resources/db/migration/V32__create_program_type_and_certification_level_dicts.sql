-- =================================================================
-- Migration V32: Create program type and certification level dictionary tables
-- Description: Creates dictionary tables for program types and certification levels in public schema
-- Author: Stephano Hernandez
-- Date: 2025-01-22
-- =================================================================

-- ================================================================
-- Create program_type_dict table in public schema
-- ================================================================
CREATE TABLE IF NOT EXISTS public.program_type_dict (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    CONSTRAINT fk_program_type_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_program_type_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_program_type_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL
);

-- Indexes for program_type_dict
CREATE INDEX IF NOT EXISTS idx_program_type_code ON public.program_type_dict (code);
CREATE INDEX IF NOT EXISTS idx_program_type_active ON public.program_type_dict (is_active);
CREATE INDEX IF NOT EXISTS idx_program_type_created_by ON public.program_type_dict (created_by);
CREATE INDEX IF NOT EXISTS idx_program_type_updated_by ON public.program_type_dict (updated_by);
CREATE INDEX IF NOT EXISTS idx_program_type_deleted_by ON public.program_type_dict (deleted_by);

-- ================================================================
-- Create certification_level_dict table in public schema
-- ================================================================
CREATE TABLE IF NOT EXISTS public.certification_level_dict (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    program_type_id UUID NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    CONSTRAINT fk_certification_level_program_type FOREIGN KEY (program_type_id) REFERENCES public.program_type_dict(id) ON DELETE RESTRICT,
    CONSTRAINT fk_certification_level_created_by FOREIGN KEY (created_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_certification_level_updated_by FOREIGN KEY (updated_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT fk_certification_level_deleted_by FOREIGN KEY (deleted_by) REFERENCES public.users(id) ON DELETE SET NULL,
    CONSTRAINT uk_certification_level_code_program_type UNIQUE (code, program_type_id)
);

-- Indexes for certification_level_dict
CREATE INDEX IF NOT EXISTS idx_certification_level_code ON public.certification_level_dict (code);
CREATE INDEX IF NOT EXISTS idx_certification_level_program_type ON public.certification_level_dict (program_type_id);
CREATE INDEX IF NOT EXISTS idx_certification_level_active ON public.certification_level_dict (is_active);
CREATE INDEX IF NOT EXISTS idx_certification_level_created_by ON public.certification_level_dict (created_by);
CREATE INDEX IF NOT EXISTS idx_certification_level_updated_by ON public.certification_level_dict (updated_by);
CREATE INDEX IF NOT EXISTS idx_certification_level_deleted_by ON public.certification_level_dict (deleted_by);

-- ================================================================
-- Insert initial program types
-- ================================================================
INSERT INTO public.program_type_dict (code, name, description, is_active) VALUES
    ('IB', 'International Baccalaureate', 'Programa del Bachillerato Internacional', TRUE),
    ('CAMBRIDGE', 'Cambridge International', 'Programa de Cambridge International', TRUE),
    ('AP', 'Advanced Placement', 'Programa Advanced Placement de College Board', TRUE),
    ('FRENCH_BACCALAUREATE', 'French Baccalaureate', 'Bachillerato Francés', TRUE),
    ('GERMAN_ABITUR', 'German Abitur', 'Abitur Alemán', TRUE),
    ('OTHER', 'Otro', 'Otro tipo de programa internacional', TRUE)
ON CONFLICT (code) DO NOTHING;

-- ================================================================
-- Insert initial certification levels for IB
-- ================================================================
INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'PYP',
    'Primary Years Programme',
    'Programa de Años Primarios (3-12 años)',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'IB'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'MYP',
    'Middle Years Programme',
    'Programa de Años Intermedios (11-16 años)',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'IB'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'DP',
    'Diploma Programme',
    'Programa del Diploma (16-19 años)',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'IB'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'CP',
    'Career-related Programme',
    'Programa de Orientación Profesional',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'IB'
ON CONFLICT (code, program_type_id) DO NOTHING;

-- ================================================================
-- Insert initial certification levels for Cambridge
-- ================================================================
INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'IGCSE',
    'International General Certificate of Secondary Education',
    'Certificado General Internacional de Educación Secundaria',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'CAMBRIDGE'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'A_LEVEL',
    'Advanced Level',
    'Nivel Avanzado',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'CAMBRIDGE'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'AS_LEVEL',
    'Advanced Subsidiary Level',
    'Nivel Subsidiario Avanzado',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'CAMBRIDGE'
ON CONFLICT (code, program_type_id) DO NOTHING;

-- ================================================================
-- Insert initial certification levels for AP
-- ================================================================
INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'AP_COURSE',
    'AP Course',
    'Curso Advanced Placement',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'AP'
ON CONFLICT (code, program_type_id) DO NOTHING;

INSERT INTO public.certification_level_dict (code, name, description, program_type_id, is_active)
SELECT 
    'AP_EXAM',
    'AP Exam',
    'Examen Advanced Placement',
    pt.id,
    TRUE
FROM public.program_type_dict pt
WHERE pt.code = 'AP'
ON CONFLICT (code, program_type_id) DO NOTHING;

-- Comments for documentation
COMMENT ON TABLE public.program_type_dict IS 'Dictionary table for international program types (IB, Cambridge, AP, etc.)';
COMMENT ON TABLE public.certification_level_dict IS 'Dictionary table for certification levels within each program type';
COMMENT ON COLUMN public.certification_level_dict.program_type_id IS 'Foreign key to program_type_dict - each certification level belongs to a program type';

