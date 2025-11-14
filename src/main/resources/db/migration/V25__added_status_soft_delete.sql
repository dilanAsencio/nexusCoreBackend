-- =================================================================
-- Migration V25: Added status, foreign key relation & is_active
-- Description: Added status, foreign key relation & is_active
-- Author: Stephano Hernandez
-- Date: 2025-11-07
-- =================================================================
DO
$$
DECLARE
r RECORD;
    sql_text TEXT;
BEGIN
FOR r IN
SELECT table_schema, table_name
FROM information_schema.tables
WHERE table_type = 'BASE TABLE'
  AND table_schema NOT IN ('pg_catalog', 'information_schema')
  AND table_name <> 'status'
    LOOP
        sql_text := format($sql$
            DO
            $inner$
            BEGIN
                IF NOT EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = '%1$I'
                      AND table_name = '%2$I'
                      AND column_name = 'is_active'
                ) THEN
                    EXECUTE format('ALTER TABLE %1$I.%2$I ADD COLUMN is_active BOOLEAN DEFAULT TRUE', '%1$I', '%2$I');
                END IF;

                IF NOT EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_schema = '%1$I'
                      AND table_name = '%2$I'
                      AND column_name = 'status_id'
                ) THEN
                    EXECUTE format('ALTER TABLE %1$I.%2$I ADD COLUMN status_id UUID', '%1$I', '%2$I');
                END IF;

                IF NOT EXISTS (
                    SELECT 1
                    FROM information_schema.table_constraints
                    WHERE table_schema = '%1$I'
                      AND table_name = '%2$I'
                      AND constraint_type = 'FOREIGN KEY'
                      AND constraint_name = 'fk_%2$I_status'
                ) THEN
                    EXECUTE format('
                        ALTER TABLE %1$I.%2$I
                        ADD CONSTRAINT fk_%2$I_status
                        FOREIGN KEY (status_id)
                        REFERENCES public.status(id)
                        ON UPDATE CASCADE ON DELETE SET NULL;
                    ', '%1$I', '%2$I');
                END IF;

                IF NOT EXISTS (
                    SELECT 1 FROM pg_indexes
                    WHERE schemaname = '%1$I'
                      AND tablename = '%2$I'
                      AND indexname = '%2$I_status_id_idx'
                ) THEN
                    EXECUTE format('CREATE INDEX %2$I_status_id_idx ON %1$I.%2$I(status_id)', '%1$I', '%2$I');
                END IF;

                IF NOT EXISTS (
                    SELECT 1 FROM pg_indexes
                    WHERE schemaname = '%1$I'
                      AND tablename = '%2$I'
                      AND indexname = '%2$I_is_active_idx'
                ) THEN
                    EXECUTE format('CREATE INDEX %2$I_is_active_idx ON %1$I.%2$I(is_active)', '%1$I', '%2$I');
                END IF;
            END
            $inner$;
        $sql$, r.table_schema, r.table_name);

RAISE NOTICE 'Ejecutando en %.%: columnas y FK creadas/validadas', r.table_schema, r.table_name;
EXECUTE sql_text;
END LOOP;
END
$$;
