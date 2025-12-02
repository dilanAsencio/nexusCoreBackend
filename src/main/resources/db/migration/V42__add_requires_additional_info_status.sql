-- =================================================================
-- Migration V42: Add REQUIRES_ADDITIONAL_INFO status
-- Description: Insert new status for admission applications that require additional information
-- Author: NexusCore Development Team
-- Date: 2025-11-28
-- =================================================================

INSERT INTO public.status (code, name, description, created_by) VALUES
    ('REQUIRES_ADDITIONAL_INFO', 'Requiere Información Adicional', 'Solicitud de admisión que requiere información adicional del padre de familia', NULL)
ON CONFLICT (code) DO NOTHING;

