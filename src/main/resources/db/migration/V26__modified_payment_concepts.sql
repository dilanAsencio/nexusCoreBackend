-- =================================================================
-- Migration V26: Added campus & campus branch
-- Description: Added campus & campus branch
-- Author: Stephano Hernandez
-- Date: 2025-11-13
-- =================================================================
DO $$
    DECLARE
        tenant_schema TEXT;
        tenant_id UUID;
    BEGIN
        FOR tenant_schema IN
            SELECT schema_name
            FROM information_schema.schemata
            WHERE schema_name LIKE 'tenant_%'
            LOOP
                SELECT id INTO tenant_id
                FROM public.tenants t
                WHERE t.schema_name = tenant_schema;

                ----------------------------------------------------------------------
                -- 1. AÑADIR COLUMNA campus_id (UUID) A payment_concept_amounts
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format($sql$
                DO $inner$
                BEGIN
                    IF NOT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = %L
                          AND table_name = 'payment_concept_amounts'
                          AND column_name = 'campus_id'
                    ) THEN
                        EXECUTE format(
                            'ALTER TABLE %I.payment_concept_amounts ADD COLUMN campus_id UUID NULL;',
                            %L
                        );
                    END IF;
                END;
                $inner$;
            $sql$, tenant_schema, tenant_schema, tenant_schema);
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar campus_id en %.payment_concept_amounts: %', tenant_schema, SQLERRM;
                END;

                ----------------------------------------------------------------------
                -- 2. AÑADIR COLUMNA campus_branch_id (UUID)
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format($sql$
                DO $inner$
                BEGIN
                    IF NOT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = %L
                          AND table_name = 'payment_concept_amounts'
                          AND column_name = 'campus_branch_id'
                    ) THEN
                        EXECUTE format(
                            'ALTER TABLE %I.payment_concept_amounts ADD COLUMN campus_branch_id UUID NULL;',
                            %L
                        );
                    END IF;
                END;
                $inner$;
            $sql$, tenant_schema, tenant_schema, tenant_schema);
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar campus_branch_id en %.payment_concept_amounts: %', tenant_schema, SQLERRM;
                END;

                ----------------------------------------------------------------------
                -- 3. AGREGAR FK campus_id → campus(id)
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format($sql$
                DO $inner$
                BEGIN
                    IF NOT EXISTS (
                        SELECT 1
                        FROM information_schema.table_constraints tc
                        JOIN information_schema.key_column_usage kcu
                            ON tc.constraint_name = kcu.constraint_name
                        WHERE tc.constraint_type = 'FOREIGN KEY'
                          AND tc.table_schema = %L
                          AND tc.table_name = 'payment_concept_amounts'
                          AND kcu.column_name = 'campus_id'
                    ) THEN
                        EXECUTE format(
                            'ALTER TABLE %I.payment_concept_amounts
                             ADD CONSTRAINT fk_%I_pca_campus
                             FOREIGN KEY (campus_id)
                             REFERENCES %I.campus(id);',
                            %L, %L, %L
                        );
                    END IF;
                END;
                $inner$;
            $sql$, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema);
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar FK campus_id → campus.id en schema %: %', tenant_schema, SQLERRM;
                END;

                ----------------------------------------------------------------------
                -- 4. AGREGAR FK campus_branch_id → campus_branch(id)
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format($sql$
                DO $inner$
                BEGIN
                    IF NOT EXISTS (
                        SELECT 1
                        FROM information_schema.table_constraints tc
                        JOIN information_schema.key_column_usage kcu
                            ON tc.constraint_name = kcu.constraint_name
                        WHERE tc.constraint_type = 'FOREIGN KEY'
                          AND tc.table_schema = %L
                          AND tc.table_name = 'payment_concept_amounts'
                          AND kcu.column_name = 'campus_branch_id'
                    ) THEN
                        EXECUTE format(
                            'ALTER TABLE %I.payment_concept_amounts
                             ADD CONSTRAINT fk_%I_pca_branch
                             FOREIGN KEY (campus_branch_id)
                             REFERENCES %I.campus_branch(id);',
                            %L, %L, %L
                        );
                    END IF;
                END;
                $inner$;
            $sql$, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema);
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al agregar FK campus_branch_id → campus_branch.id en schema %: %', tenant_schema, SQLERRM;
                END;

                ----------------------------------------------------------------------
                -- 5. CREAR ÍNDICE PARA campus_id
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format(
                            'DO $inner$
                             BEGIN
                                 IF NOT EXISTS (
                                     SELECT 1
                                     FROM pg_indexes
                                     WHERE schemaname = %L
                                       AND tablename = ''payment_concept_amounts''
                                       AND indexname = ''idx_%s_pca_campus_id''
                                 ) THEN
                                     EXECUTE format(
                                         ''CREATE INDEX idx_%I_pca_campus_id
                                           ON %I.payment_concept_amounts(campus_id);'',
                                         %I, %I
                                     );
                                 END IF;
                             END;
                             $inner$;',
                            tenant_schema,
                            tenant_schema,
                            tenant_schema, tenant_schema
                            );
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al crear índice campus_id en %.payment_concept_amounts: %',
                        tenant_schema, SQLERRM;
                END;

                ----------------------------------------------------------------------
                -- 6. CREAR ÍNDICE PARA campus_branch_id
                ----------------------------------------------------------------------
                BEGIN
                    EXECUTE format(
                            'DO $inner$
                             BEGIN
                                 IF NOT EXISTS (
                                     SELECT 1
                                     FROM pg_indexes
                                     WHERE schemaname = %L
                                       AND tablename = ''payment_concept_amounts''
                                       AND indexname = ''idx_%s_pca_campus_branch_id''
                                 ) THEN
                                     EXECUTE format(
                                         ''CREATE INDEX idx_%I_pca_campus_branch_id
                                           ON %I.payment_concept_amounts(campus_branch_id);'',
                                         %I, %I
                                     );
                                 END IF;
                             END;
                             $inner$;',
                            tenant_schema,
                            tenant_schema,
                            tenant_schema, tenant_schema
                            );
                EXCEPTION WHEN OTHERS THEN
                    RAISE NOTICE 'Error al crear índice campus_branch_id en %.payment_concept_amounts: %',
                        tenant_schema, SQLERRM;
                END;

            END LOOP;
    END;
$$;
