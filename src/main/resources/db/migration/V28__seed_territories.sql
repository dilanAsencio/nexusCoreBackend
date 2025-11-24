-- =================================================================
-- Migration V28: Seed territories data
-- Description: Populates territories table with Colombia departments and Mexico states
-- Author: Stephano Hernandez
-- Date: 2025-11-20
-- =================================================================

-- Get ACTIVE status ID
DO $$
DECLARE
    active_status_id UUID;
BEGIN
    SELECT id INTO active_status_id
    FROM public.status
    WHERE code = 'ACTIVE'
    LIMIT 1;

    IF active_status_id IS NULL THEN
        RAISE EXCEPTION 'ACTIVE status not found in public.status table';
    END IF;

    -- Insert Colombia departments (33 departments)
    INSERT INTO public.territories (id, country_code, territory_code, territory_name, territory_type, status_id, is_active, created_at, updated_at) VALUES
-- Colombia Departments
(gen_random_uuid(), 'CO', 'AMA', 'Amazonas', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'ANT', 'Antioquia', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'ARA', 'Arauca', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'ATL', 'Atlántico', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'BOL', 'Bolívar', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'BOY', 'Boyacá', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CAL', 'Caldas', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CAQ', 'Caquetá', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CAS', 'Casanare', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CAU', 'Cauca', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CES', 'Cesar', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'COR', 'Córdoba', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CUN', 'Cundinamarca', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'CHO', 'Chocó', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'LAG', 'La Guajira', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'GUV', 'Guaviare', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'GUA', 'Guainía', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'HUI', 'Huila', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'MAG', 'Magdalena', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'MET', 'Meta', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'NAR', 'Nariño', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'NSA', 'Norte de Santander', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'PUT', 'Putumayo', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'QUI', 'Quindío', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'RIS', 'Risaralda', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'SAN', 'Santander', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'SAP', 'San Andrés y Providencia', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'SUC', 'Sucre', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'TOL', 'Tolima', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'VAC', 'Valle del Cauca', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'VAU', 'Vaupés', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'VID', 'Vichada', 'DEPARTMENT', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'CO', 'DC', 'Bogotá D.C.', 'DEPARTMENT', active_status_id, TRUE, now(), now())
ON CONFLICT (country_code, territory_code) DO NOTHING;

    -- Insert Mexico states (32 states)
    INSERT INTO public.territories (id, country_code, territory_code, territory_name, territory_type, status_id, is_active, created_at, updated_at) VALUES
-- Mexico States
(gen_random_uuid(), 'MX', 'AGU', 'Aguascalientes', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'BCN', 'Baja California', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'BCS', 'Baja California Sur', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'CAM', 'Campeche', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'CHP', 'Chiapas', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'CHH', 'Chihuahua', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'COA', 'Coahuila', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'COL', 'Colima', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'DIF', 'Ciudad de México', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'DUR', 'Durango', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'GUA', 'Guanajuato', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'GRO', 'Guerrero', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'HID', 'Hidalgo', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'JAL', 'Jalisco', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'MEX', 'Estado de México', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'MIC', 'Michoacán', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'MOR', 'Morelos', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'NAY', 'Nayarit', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'NLE', 'Nuevo León', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'OAX', 'Oaxaca', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'PUE', 'Puebla', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'QUE', 'Querétaro', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'ROO', 'Quintana Roo', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'SLP', 'San Luis Potosí', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'SIN', 'Sinaloa', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'SON', 'Sonora', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'TAB', 'Tabasco', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'TAM', 'Tamaulipas', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'TLA', 'Tlaxcala', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'VER', 'Veracruz', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'YUC', 'Yucatán', 'STATE', active_status_id, TRUE, now(), now()),
(gen_random_uuid(), 'MX', 'ZAC', 'Zacatecas', 'STATE', active_status_id, TRUE, now(), now())
ON CONFLICT (country_code, territory_code) DO NOTHING;

END $$;

-- Comments
COMMENT ON TABLE public.territories IS 'Territories seeded: 33 Colombia departments + 32 Mexico states = 65 territories';

