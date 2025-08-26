-- =================================================================
-- PostgreSQL Database Initialization Script
-- Description: Creates application user for NexusCore with appropriate permissions
-- Author: NexusCore Development Team
-- Date: 2025-06-03
-- =================================================================

-- Create application user for NexusCore
CREATE USER nexuscore_user WITH PASSWORD 'nexuscore_password';

-- Grant basic connection permissions
GRANT CONNECT ON DATABASE nexuscore TO nexuscore_user;
GRANT USAGE ON SCHEMA public TO nexuscore_user;
GRANT CREATE ON SCHEMA public TO nexuscore_user;

-- Grant comprehensive permissions for application operations
GRANT ALL PRIVILEGES ON SCHEMA public TO nexuscore_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO nexuscore_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO nexuscore_user;

-- Grant permissions for future tables and sequences (created by Flyway)
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO nexuscore_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO nexuscore_user;

-- Grant function execution permissions
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA public TO nexuscore_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON FUNCTIONS TO nexuscore_user;

-- Enable database creation for multi-tenant support (creating tenant schemas)
ALTER USER nexuscore_user CREATEDB;

-- Grant permissions on system catalogs for better compatibility
GRANT SELECT ON ALL TABLES IN SCHEMA information_schema TO nexuscore_user;
GRANT SELECT ON ALL TABLES IN SCHEMA pg_catalog TO nexuscore_user;

-- Ensure Flyway can manage its schema history table
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO nexuscore_user;

GRANT CREATE ON DATABASE nexuscore TO nexuscore_user;
ALTER DEFAULT PRIVILEGES FOR ROLE nexuscore_user IN SCHEMA public
  GRANT ALL ON TABLES TO nexuscore_user;

-- Log successful user creation
DO $$
BEGIN
    RAISE NOTICE 'NexusCore database user created successfully';
    RAISE NOTICE 'Username: nexuscore_user';
    RAISE NOTICE 'Database: nexuscore';
    RAISE NOTICE 'Permissions: Full access to public schema and multi-tenant support';
END $$;