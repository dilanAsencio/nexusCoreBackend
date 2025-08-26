-- ================================================================
-- Migration V10: Create campus (school) table in tenant schema
-- Description: Basic structure of "school" with general data
-- ================================================================

CREATE TABLE IF NOT EXISTS campus (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID            NOT NULL,
    code            VARCHAR(50)     NOT NULL,
    name            VARCHAR(255)    NOT NULL,
    legal_name      VARCHAR(255),
    address         TEXT,
    max_students    INTEGER         NOT NULL CHECK (max_students > 0),
    branch_count    INTEGER         NOT NULL DEFAULT 0 CHECK (branch_count >= 0),
    description     TEXT,
    foundation_year SMALLINT,
    gender          VARCHAR(50),
    languages       TEXT[],
    religion        VARCHAR(100),
    calendar_type   VARCHAR(50),
    mission         TEXT,
    vision          TEXT,
    logo_url        VARCHAR(512),
    custom_fields   JSONB,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT fk_campus_tenant
      FOREIGN KEY (tenant_id)
      REFERENCES public.tenants(id)
      ON DELETE CASCADE
);

-- Indexes
CREATE UNIQUE INDEX IF NOT EXISTS ux_campus_tenant_code ON campus (tenant_id, code);
CREATE INDEX     IF NOT EXISTS idx_campus_tenant      ON campus (tenant_id);
