-- ================================================================
-- Migration V12: Create custom_attribute table in tenant schema
-- Description: Defines custom attributes per entity_type for each tenant
-- Author: NexusCore Development Team
-- Date: 2025-07-30
-- ================================================================

CREATE TABLE IF NOT EXISTS custom_attribute (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    entity_type VARCHAR(50) NOT NULL,
    data_type VARCHAR(20) NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    is_searchable BOOLEAN NOT NULL DEFAULT FALSE,
    is_sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    default_value TEXT,
    validation_rules JSONB NOT NULL DEFAULT '{}',
    options JSONB NOT NULL DEFAULT '[]',
    category VARCHAR(100),
    help_text TEXT,
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID
);

-- Indexes to speed up searches and filters
CREATE INDEX idx_custom_attribute_tenant            ON custom_attribute (tenant_id);
CREATE INDEX idx_custom_attribute_entity_type       ON custom_attribute (entity_type);
CREATE INDEX idx_custom_attribute_tenant_entity     ON custom_attribute (tenant_id, entity_type);
CREATE INDEX idx_custom_attribute_active            ON custom_attribute (tenant_id, entity_type, is_active);
CREATE INDEX idx_custom_attribute_searchable        ON custom_attribute (tenant_id, is_searchable);

-- Trigger to always keep updated_at up to date
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_custom_attribute_updated_at
  BEFORE UPDATE ON custom_attribute
  FOR EACH ROW
  EXECUTE FUNCTION update_updated_at_column();

-- Check constraints for data_type and entity_type
ALTER TABLE custom_attribute
  ADD CONSTRAINT chk_custom_attr_data_type
  CHECK (data_type IN ('text','number','decimal','boolean','date','datetime','timestamp','select','enum','email','url','json'));

ALTER TABLE custom_attribute
  ADD CONSTRAINT chk_custom_attr_entity_type
  CHECK (entity_type IN ('person','campus','academic_level','academic_grade','asset','schedule'));

-- Documentation
COMMENT ON TABLE custom_attribute IS 'Templates of custom attributes per entity and tenant';
COMMENT ON COLUMN custom_attribute.entity_type IS 'Entity to which it applies (person, campus, academic_level, etc.)';
COMMENT ON COLUMN custom_attribute.data_type IS 'Supported data type (text, number, date, etc.)';
