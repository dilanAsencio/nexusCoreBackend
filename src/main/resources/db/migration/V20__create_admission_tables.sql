-- =================================================================
-- Migration V20: Created admission tables
-- Description: Create admission tables in all tenant schemas
-- Author: Stephano Hernandez
-- Date: 2025-10-09
-- =================================================================
DO $$
    DECLARE
        tenant_schema TEXT;
        active_status UUID;
        tenant_id UUID;
    BEGIN
        SELECT id INTO active_status FROM public.status WHERE code = 'ACTIVE';

        FOR tenant_schema IN
            SELECT schema_name
            FROM information_schema.schemata
            WHERE schema_name LIKE 'tenant_%'
            LOOP
                SELECT id INTO tenant_id FROM public.tenants t WHERE t.schema_name = tenant_schema;

                ------------------------------------------------------------------------
                -- admission_processes
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_processes (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                tenant_id UUID NOT NULL,
                campus_id UUID NOT NULL REFERENCES %I.campus(id) ON DELETE CASCADE,
                name VARCHAR(200) NOT NULL,
                description TEXT,
                status_id UUID NOT NULL REFERENCES public.status(id),
                academic_year INTEGER NOT NULL,
                start_date DATE NOT NULL,
                end_date DATE NOT NULL,
                requires_interview BOOLEAN DEFAULT FALSE,
                requires_evaluation BOOLEAN DEFAULT FALSE,
                max_applications INTEGER,
                notification_settings JSONB,
                is_active BOOLEAN DEFAULT TRUE,
                created_at TIMESTAMPTZ DEFAULT now(),
                updated_at TIMESTAMPTZ DEFAULT now(),
                deleted_at TIMESTAMPTZ,
                created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                CONSTRAINT check_dates CHECK (end_date > start_date)
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_tenant_id ON %1$I.admission_processes(tenant_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_campus_id ON %1$I.admission_processes(campus_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_status_id ON %1$I.admission_processes(status_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_dates ON %1$I.admission_processes(start_date, end_date);
        $sql$, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_process_campuses
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_process_campuses (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                admission_process_id UUID NOT NULL REFERENCES %I.admission_processes(id) ON DELETE CASCADE,
                campus_id UUID NOT NULL REFERENCES %I.campus(id) ON DELETE CASCADE,
                created_at TIMESTAMPTZ DEFAULT now(),
                CONSTRAINT unique_proc_campus UNIQUE (admission_process_id, campus_id)
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_campuses_proc_id ON %1$I.admission_process_campuses(admission_process_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_campuses_campus_id ON %1$I.admission_process_campuses(campus_id);
        $sql$, tenant_schema, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_process_grades
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_process_grades (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                admission_process_id UUID NOT NULL REFERENCES %I.admission_processes(id) ON DELETE CASCADE,
                academic_grade_id UUID NOT NULL REFERENCES %I.academic_grade(id) ON DELETE CASCADE,
                created_at TIMESTAMPTZ DEFAULT now(),
                CONSTRAINT unique_proc_grade UNIQUE (admission_process_id, academic_grade_id)
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_grades_proc_id ON %1$I.admission_process_grades(admission_process_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_grades_grade_id ON %1$I.admission_process_grades(academic_grade_id);
        $sql$, tenant_schema, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_process_documents
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_process_documents (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                admission_process_id UUID NOT NULL REFERENCES %I.admission_processes(id) ON DELETE CASCADE,
                document_type_id UUID NOT NULL REFERENCES %I.document_type(id),
                name VARCHAR(200) NOT NULL,
                description TEXT,
                is_required BOOLEAN DEFAULT TRUE,
                allowed_formats JSONB,
                max_size_mb INTEGER DEFAULT 5,
                display_order INTEGER DEFAULT 0,
                created_at TIMESTAMPTZ DEFAULT now()
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_docs_proc_id ON %1$I.admission_process_documents(admission_process_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_proc_docs_doc_type_id ON %1$I.admission_process_documents(document_type_id);
        $sql$, tenant_schema, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_applications
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_applications (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                tenant_id UUID NOT NULL,
                application_number VARCHAR(50) NOT NULL,
                admission_process_id UUID NOT NULL REFERENCES %I.admission_processes(id) ON DELETE CASCADE,
                parent_user_id UUID REFERENCES public.users(id) ON DELETE SET NULL,
                campus_id UUID REFERENCES %I.campus(id) ON DELETE CASCADE,
                academic_grade_id UUID REFERENCES %I.academic_grade(id) ON DELETE CASCADE,
                academic_year INTEGER NOT NULL,
                status_id UUID NOT NULL REFERENCES public.status(id),

                aspirant_first_name VARCHAR(100) NOT NULL,
                aspirant_last_name VARCHAR(100) NOT NULL,
                aspirant_document_type_id UUID REFERENCES %I.document_type(id),
                aspirant_document_number VARCHAR(50) NOT NULL,
                aspirant_date_of_birth DATE NOT NULL,
                aspirant_gender VARCHAR(10),

                parent_first_name VARCHAR(100) NOT NULL,
                parent_last_name VARCHAR(100) NOT NULL,
                parent_relationship VARCHAR(20) NOT NULL,
                parent_document_type_id UUID REFERENCES %I.document_type(id),
                parent_document_number VARCHAR(50) NOT NULL,
                parent_phone VARCHAR(50) NOT NULL,
                parent_email VARCHAR(255) NOT NULL,
                parent_address JSONB,

                emergency_contact_name VARCHAR(200),
                emergency_contact_relationship VARCHAR(50),
                emergency_contact_phone VARCHAR(50),
                special_conditions TEXT,
                how_did_you_know VARCHAR(200),
                observations TEXT,

                completion_percentage INTEGER DEFAULT 0,
                submitted_at TIMESTAMPTZ,
                approved_at TIMESTAMPTZ,
                approved_by UUID REFERENCES public.users(id),
                rejected_at TIMESTAMPTZ,
                rejected_by UUID REFERENCES public.users(id),
                rejection_reason TEXT,
                rejection_comments TEXT,
                cancelled_at TIMESTAMPTZ,
                cancellation_reason TEXT,
                is_active BOOLEAN DEFAULT TRUE,

                created_at TIMESTAMPTZ DEFAULT now(),
                updated_at TIMESTAMPTZ DEFAULT now(),
                deleted_at TIMESTAMPTZ,
                created_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                updated_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                deleted_by UUID REFERENCES public.users(id) ON DELETE SET NULL,
                CONSTRAINT unique_app_number UNIQUE (tenant_id, application_number)
            );

            -- indices recomendados
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_tenant_id ON %1$I.admission_applications(tenant_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_proc_id ON %1$I.admission_applications(admission_process_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_campus_id ON %1$I.admission_applications(campus_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_grade_id ON %1$I.admission_applications(academic_grade_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_status_id ON %1$I.admission_applications(status_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_app_created_at ON %1$I.admission_applications(created_at);
        $sql$, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_documents
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_documents (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                application_id UUID NOT NULL REFERENCES %I.admission_applications(id) ON DELETE CASCADE,
                document_type_id UUID NOT NULL REFERENCES %I.document_type(id),
                name VARCHAR(200) NOT NULL,
                file_name VARCHAR(255) NOT NULL,
                file_url TEXT NOT NULL,
                file_size_bytes BIGINT,
                mime_type VARCHAR(100),
                status_id UUID NOT NULL REFERENCES public.status(id),
                is_required BOOLEAN DEFAULT TRUE,
                uploaded_at TIMESTAMPTZ DEFAULT now(),
                uploaded_by UUID REFERENCES public.users(id)
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_docs_app_id ON %1$I.admission_documents(application_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_docs_doc_type_id ON %1$I.admission_documents(document_type_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_docs_status_id ON %1$I.admission_documents(status_id);
        $sql$, tenant_schema, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_status_history
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_status_history (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                application_id UUID NOT NULL REFERENCES %I.admission_applications(id) ON DELETE CASCADE,
                status_id UUID NOT NULL REFERENCES public.status(id),
                comments TEXT,
                changed_by UUID REFERENCES public.users(id),
                changed_at TIMESTAMPTZ DEFAULT now()
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_status_hist_app_id ON %1$I.admission_status_history(application_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_status_hist_status_id ON %1$I.admission_status_history(status_id);
        $sql$, tenant_schema, tenant_schema);

                ------------------------------------------------------------------------
                -- admission_comments
                ------------------------------------------------------------------------
                EXECUTE format($sql$
            CREATE TABLE IF NOT EXISTS %I.admission_comments (
                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                application_id UUID NOT NULL REFERENCES %I.admission_applications(id) ON DELETE CASCADE,
                user_id UUID NOT NULL REFERENCES public.users(id),
                comment TEXT NOT NULL,
                is_internal BOOLEAN DEFAULT TRUE,
                created_at TIMESTAMPTZ DEFAULT now(),
                updated_at TIMESTAMPTZ DEFAULT now(),
                deleted_at TIMESTAMPTZ,
                created_by UUID REFERENCES public.users(id),
                updated_by UUID REFERENCES public.users(id),
                deleted_by UUID REFERENCES public.users(id)
            );
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_comments_app_id ON %1$I.admission_comments(application_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_comments_user_id ON %1$I.admission_comments(user_id);
            CREATE INDEX IF NOT EXISTS idx_%1$I_adm_comments_created_at ON %1$I.admission_comments(created_at);
        $sql$, tenant_schema, tenant_schema);
            END LOOP;
    END;
$$;
