-- =================================================================
-- Migration V27: Create territories catalog table
-- Description: Creates public.territories table for geographic territory management
-- Author: Stephano Hernandez
-- Date: 2025-11-20
-- =================================================================

-- Create territories table in public schema
CREATE TABLE IF NOT EXISTS public.territories (
    id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code        VARCHAR(3)      NOT NULL,
    territory_code      VARCHAR(10)     NOT NULL,
    territory_name      VARCHAR(255)    NOT NULL,
    territory_type      VARCHAR(50)     NOT NULL CHECK (territory_type IN ('DEPARTMENT', 'PROVINCE', 'STATE', 'REGION')),
    parent_territory_id UUID            NULL,
    status_id           UUID            NOT NULL,
    is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT now(),

    -- Foreign key for hierarchical territories (optional)
    CONSTRAINT fk_territory_parent
        FOREIGN KEY (parent_territory_id)
        REFERENCES public.territories(id)
        ON DELETE SET NULL,

    -- Foreign key for status
    CONSTRAINT fk_territory_status
        FOREIGN KEY (status_id)
        REFERENCES public.status(id)
        ON DELETE RESTRICT,

    -- Unique constraint: territory_code must be unique per country
    CONSTRAINT uk_territory_country_code
        UNIQUE (country_code, territory_code)
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_territories_country_code ON public.territories(country_code);
CREATE INDEX IF NOT EXISTS idx_territories_territory_code ON public.territories(territory_code);
CREATE INDEX IF NOT EXISTS idx_territories_country_active ON public.territories(country_code, is_active);
CREATE INDEX IF NOT EXISTS idx_territories_type ON public.territories(territory_type);
CREATE INDEX IF NOT EXISTS idx_territories_parent ON public.territories(parent_territory_id);
CREATE INDEX IF NOT EXISTS idx_territories_active ON public.territories(is_active);
CREATE INDEX IF NOT EXISTS idx_territories_status_id ON public.territories(status_id);

-- Comments for documentation
COMMENT ON TABLE public.territories IS 'Catalog of geographic territories (departments, provinces, states, regions) for multi-country support';
COMMENT ON COLUMN public.territories.country_code IS 'ISO country code (CO, MX, AR, etc.)';
COMMENT ON COLUMN public.territories.territory_code IS 'Unique territory code within country (e.g., ANT, CUN for Colombia)';
COMMENT ON COLUMN public.territories.territory_name IS 'Full name of the territory';
COMMENT ON COLUMN public.territories.territory_type IS 'Type of territory: DEPARTMENT, PROVINCE, STATE, or REGION';
COMMENT ON COLUMN public.territories.parent_territory_id IS 'Optional parent territory for hierarchical structures';
COMMENT ON COLUMN public.territories.status_id IS 'Status ID referencing public.status(id) for territory status management';

