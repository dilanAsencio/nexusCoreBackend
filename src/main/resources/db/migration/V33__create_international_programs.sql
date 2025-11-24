-- =================================================================
-- Migration V33: Create international_programs table in tenant schema
-- Description: Creates table for international programs offered by campuses
-- Author: Stephano Hernandez
-- Date: 2025-01-22
-- =================================================================

-- ================================================================
-- Create international_programs table in tenant schema
-- ================================================================
CREATE TABLE IF NOT EXISTS international_programs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    campus_id UUID,
    program_type_id UUID NOT NULL,
    program_name VARCHAR(255) NOT NULL,
    description TEXT,
    certification_level_id UUID NOT NULL,
    accreditation_number VARCHAR(100),
    start_date DATE,
    is_visible_public BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INTEGER NOT NULL DEFAULT 0,
    logo_url VARCHAR(512),
    website_url VARCHAR(512),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    
    -- Foreign keys
    CONSTRAINT fk_international_program_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES public.tenants(id)
        ON DELETE CASCADE,
    
    CONSTRAINT fk_international_program_campus
        FOREIGN KEY (campus_id)
        REFERENCES campus(id)
        ON DELETE SET NULL,
    
    CONSTRAINT fk_international_program_program_type
        FOREIGN KEY (program_type_id)
        REFERENCES public.program_type_dict(id)
        ON DELETE RESTRICT,
    
    CONSTRAINT fk_international_program_certification_level
        FOREIGN KEY (certification_level_id)
        REFERENCES public.certification_level_dict(id)
        ON DELETE RESTRICT,
    
    -- Unique constraint: a campus cannot have duplicate programs of same type and level
    CONSTRAINT uk_international_program_campus_type_level
        UNIQUE (campus_id, program_type_id, certification_level_id)
);

-- ================================================================
-- Create indexes for performance
-- ================================================================
CREATE INDEX IF NOT EXISTS idx_international_program_tenant ON international_programs (tenant_id);
CREATE INDEX IF NOT EXISTS idx_international_program_campus ON international_programs (campus_id);
CREATE INDEX IF NOT EXISTS idx_international_program_program_type ON international_programs (program_type_id);
CREATE INDEX IF NOT EXISTS idx_international_program_certification_level ON international_programs (certification_level_id);
CREATE INDEX IF NOT EXISTS idx_international_program_visible_public ON international_programs (is_visible_public);
CREATE INDEX IF NOT EXISTS idx_international_program_active ON international_programs (is_active);
CREATE INDEX IF NOT EXISTS idx_international_program_display_order ON international_programs (campus_id, display_order);

-- Composite index for common queries
CREATE INDEX IF NOT EXISTS idx_international_program_campus_visible_active 
    ON international_programs (campus_id, is_visible_public, is_active);

-- Index for tenant and active status
CREATE INDEX IF NOT EXISTS idx_international_program_tenant_active 
    ON international_programs (tenant_id, is_active);

-- ================================================================
-- Add check constraints
-- ================================================================
ALTER TABLE international_programs 
    ADD CONSTRAINT chk_international_program_display_order_positive 
    CHECK (display_order >= 0);

ALTER TABLE international_programs 
    ADD CONSTRAINT chk_international_program_start_date_future 
    CHECK (start_date IS NULL OR start_date <= CURRENT_DATE + INTERVAL '5 years');

-- Comments for documentation
COMMENT ON TABLE international_programs IS 'International programs offered by campuses (IB, Cambridge, AP, etc.)';
COMMENT ON COLUMN international_programs.campus_id IS 'Campus offering the program. NULL if applies to all campuses of the tenant';
COMMENT ON COLUMN international_programs.is_visible_public IS 'Whether this program is visible on the public landing page';
COMMENT ON COLUMN international_programs.display_order IS 'Order for display on public landing (lower numbers appear first)';
COMMENT ON COLUMN international_programs.accreditation_number IS 'Official accreditation number from the program organization';

