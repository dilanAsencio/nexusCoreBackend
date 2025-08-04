-- ================================================================
-- Migration V11: Create campus_branch (branch) table in tenant schema
-- Description: Physical branches associated with each "school" (campus)
-- ================================================================

CREATE TABLE IF NOT EXISTS campus_branch (
    id                   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id            UUID        NOT NULL,
    name                 VARCHAR(255) NOT NULL,

    -- Structured address
    street_type          VARCHAR(20),
    street_name          VARCHAR(255),
    number_primary       VARCHAR(20),
    complement_primary   VARCHAR(50),
    number_secondary     VARCHAR(20),
    complement_secondary VARCHAR(50),
    department           VARCHAR(100),
    city                 VARCHAR(100),
    neighborhood         VARCHAR(100),

    -- Branch photos (array of URLs or IDs)
    photos               JSONB       NOT NULL DEFAULT '[]',

    -- Optional
    has_green_zones      BOOLEAN     NOT NULL DEFAULT FALSE,
    has_laboratory       BOOLEAN     NOT NULL DEFAULT FALSE,
    has_sports_zones     BOOLEAN     NOT NULL DEFAULT FALSE,

    is_active            BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT fk_branch_campus
      FOREIGN KEY (campus_id)
      REFERENCES campus(id)
      ON DELETE CASCADE
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_branch_by_campus ON campus_branch(campus_id);
CREATE INDEX IF NOT EXISTS idx_branch_active    ON campus_branch(is_active);
