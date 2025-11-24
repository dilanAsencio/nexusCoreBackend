-- =================================================================
-- Migration V31: Remove periodo_academico from academic_level
-- Description: Removes obsolete campo periodo_academico from academic_level table
-- Author: NexusCore Development Team
-- Date: 2025-01-21
-- =================================================================

-- ================================================================
-- BACKUP: Create temporary table with current data
-- ================================================================
CREATE TABLE IF NOT EXISTS academic_level_periodo_academico_backup AS
SELECT 
    id,
    periodo_academico,
    created_at AS backup_created_at
FROM academic_level
WHERE periodo_academico IS NOT NULL;

-- Add comment to backup table
COMMENT ON TABLE academic_level_periodo_academico_backup IS 
    'Backup table for periodo_academico field before removal. Created by migration V31. Can be dropped after verification.';

-- ================================================================
-- STEP 1: Drop index idx_academic_level_periodo_academico
-- ================================================================
DROP INDEX IF EXISTS idx_academic_level_periodo_academico;

-- ================================================================
-- STEP 2: Remove column periodo_academico from academic_level table
-- ================================================================
-- Note: This operation will work on all tenant schemas
-- The column will be removed from the public schema and all tenant-specific schemas
ALTER TABLE academic_level DROP COLUMN IF EXISTS periodo_academico;

-- ================================================================
-- ROLLBACK SCRIPT (for reference - DO NOT EXECUTE unless rollback needed)
-- ================================================================
-- To rollback this migration, execute the following:
--
-- -- Restore column
-- ALTER TABLE academic_level ADD COLUMN periodo_academico VARCHAR(100);
--
-- -- Restore index
-- CREATE INDEX idx_academic_level_periodo_academico ON academic_level(periodo_academico);
--
-- -- Restore data from backup (if needed)
-- UPDATE academic_level al
-- SET periodo_academico = backup.periodo_academico
-- FROM academic_level_periodo_academico_backup backup
-- WHERE al.id = backup.id;
--
-- -- Drop backup table after rollback verification
-- DROP TABLE IF EXISTS academic_level_periodo_academico_backup;

