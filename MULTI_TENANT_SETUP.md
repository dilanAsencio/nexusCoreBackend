# Multi-Tenant Setup Documentation

## Overview

NexusCore implements **schema-based multi-tenancy** where each tenant (school/institution) has its own database schema. This provides complete data isolation and allows for tenant-specific customizations.

## Architecture

### Schema Structure
- **Public Schema**: Contains system-wide tables (tenants, users, roles, permissions)
- **Tenant Schemas**: Each tenant gets a schema named `tenant_{subdomain}` (e.g., `tenant_democolegio`)

### Key Components

1. **TenantContext**: Thread-local storage for current tenant information
2. **TenantResolutionFilter**: Resolves tenant from HTTP requests (subdomain, headers)
3. **JpaConfig**: Configures Hibernate for multi-tenant schema switching
4. **TenantSchemaService**: Manages tenant schema creation and validation
5. **TenantProvisioningService**: Handles new tenant onboarding

## How It Works

### 1. Tenant Resolution
When a request comes in, the `TenantResolutionFilter` extracts tenant information from:
- **Host header**: `demo-colegio.localhost:8080` → subdomain: `demo-colegio`
- **X-Subdomain header**: Explicit subdomain specification
- **X-Tenant-ID header**: Direct tenant ID specification

### 2. Schema Switching
Hibernate automatically switches to the correct schema based on `TenantContext.getSchemaName()`:
- If tenant context is set: Uses `tenant_{subdomain}` schema
- If no tenant context: Falls back to `public` schema

### 3. Data Isolation
All entity operations (CRUD) automatically target the correct tenant schema:
- Campus creation → `tenant_democolegio.campus`
- User queries → `tenant_democolegio.users`
- etc.

## Usage Examples

### Creating a New Tenant

```bash
# Provision a new tenant
curl -X POST http://localhost:8080/api/admin/tenants/provision \
  -H "Content-Type: application/json" \
  -d '{
    "tenantName": "Demo School",
    "subdomain": "demo-colegio",
    "planType": "SILVER",
    "adminUsername": "admin",
    "adminEmail": "admin@demo-colegio.com",
    "adminPassword": "admin123"
  }'
```

### Accessing Tenant-Specific Data

```bash
# Access via subdomain
curl -H "Host: demo-colegio.localhost:8080" \
  http://localhost:8080/api/academic/campuses

# Access via header
curl -H "X-Subdomain: demo-colegio" \
  http://localhost:8080/api/academic/campuses

# Access via tenant ID
curl -H "X-Tenant-ID: 123e4567-e89b-12d3-a456-426614174000" \
  http://localhost:8080/api/academic/campuses
```

### Debug Endpoints

```bash
# Check current tenant context
curl http://localhost:8080/api/debug/tenant/context

# Test schema switching
curl http://localhost:8080/api/debug/tenant/schema-test

# Manually set tenant context
curl -X POST "http://localhost:8080/api/debug/tenant/set-context?tenantId=123e4567-e89b-12d3-a456-426614174000&subdomain=demo-colegio&schemaName=tenant_democolegio"
```

## Database Structure

### Public Schema Tables
```
public.tenants          # Tenant registry
public.users           # System users
public.roles           # System roles
public.permissions     # System permissions
public.user_roles      # User-role assignments
public.role_permissions # Role-permission assignments
```

### Tenant Schema Tables
```
tenant_{subdomain}.campus           # School campuses
tenant_{subdomain}.campus_branch    # Campus branches
tenant_{subdomain}.academic_level   # Academic levels
tenant_{subdomain}.custom_attribute # Custom fields
# ... other tenant-specific tables
```

## Configuration

### Application Properties
```yaml
spring:
  jpa:
    properties:
      hibernate:
        multiTenancy: SCHEMA
        default_schema: public

nexuscore:
  multi-tenant:
    enabled: true
    default-schema: public
    create-schema-if-not-exists: true
```

### JPA Configuration
The `JpaConfig` class configures:
- Multi-tenant connection provider
- Tenant identifier resolver
- Schema-based isolation

## Development Workflow

### 1. Local Development
For local development, you can:
- Use `localhost` as subdomain (handled by `TenantResolutionFilter`)
- Manually set tenant context using debug endpoints
- Use different ports for different tenants

### 2. Testing Multi-Tenancy
```bash
# Test with different subdomains
curl -H "Host: colegio1.localhost:8080" http://localhost:8080/api/academic/campuses
curl -H "Host: colegio2.localhost:8080" http://localhost:8080/api/academic/campuses

# Verify data isolation
# Each request should return data from different schemas
```

### 3. Database Inspection
```sql
-- Check tenant schemas
SELECT schema_name FROM information_schema.schemata WHERE schema_name LIKE 'tenant_%';

-- Check tenant data
SELECT * FROM tenant_democolegio.campus;
SELECT * FROM tenant_colegio1.campus;
```

## Troubleshooting

### Common Issues

1. **Data going to public schema instead of tenant schema**
   - Check if `TenantContext` is properly set
   - Verify `TenantResolutionFilter` is working
   - Ensure JPA multi-tenant configuration is correct

2. **Schema not found errors**
   - Verify tenant schema exists: `SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'tenant_democolegio';`
   - Check if schema was created during tenant provisioning

3. **Tenant context not resolving**
   - Check request headers (Host, X-Subdomain, X-Tenant-ID)
   - Verify tenant exists in `public.tenants` table
   - Check application logs for tenant resolution errors

### Debug Steps

1. **Check tenant context**:
   ```bash
   curl http://localhost:8080/api/debug/tenant/context
   ```

2. **Verify schema exists**:
   ```sql
   SELECT EXISTS(SELECT 1 FROM information_schema.schemata WHERE schema_name = 'tenant_democolegio');
   ```

3. **Check tenant registry**:
   ```sql
   SELECT * FROM public.tenants WHERE subdomain = 'democolegio';
   ```

4. **Test schema switching**:
   ```bash
   curl http://localhost:8080/api/debug/tenant/schema-test
   ```

## Best Practices

1. **Always use tenant context**: Never hardcode schema names in queries
2. **Validate tenant existence**: Check if tenant is active before operations
3. **Handle missing context**: Provide fallback behavior when tenant context is not set
4. **Log tenant operations**: Include tenant information in log messages
5. **Test data isolation**: Verify that tenant data is properly isolated

## Security Considerations

1. **Tenant isolation**: Ensure no cross-tenant data access
2. **Schema validation**: Validate schema names to prevent SQL injection
3. **Access control**: Implement proper authorization for tenant operations
4. **Audit logging**: Log all tenant-related operations for compliance

## Migration from Single-Tenant

If migrating from a single-tenant setup:

1. **Backup existing data**
2. **Create tenant schemas** for existing data
3. **Migrate data** to appropriate tenant schemas
4. **Update application** to use multi-tenant configuration
5. **Test thoroughly** to ensure data isolation

## API Endpoints

### Admin Endpoints
- `POST /api/admin/tenants/provision` - Create new tenant
- `POST /api/admin/tenants/{id}/deactivate` - Deactivate tenant
- `POST /api/admin/tenants/{id}/reactivate` - Reactivate tenant
- `GET /api/admin/tenants/stats` - Get provisioning statistics

### Debug Endpoints
- `GET /api/debug/tenant/context` - Get current tenant context
- `GET /api/debug/tenant/schema-test` - Test schema switching
- `POST /api/debug/tenant/set-context` - Manually set tenant context
- `POST /api/debug/tenant/clear-context` - Clear tenant context

### Tenant-Specific Endpoints
All existing endpoints automatically work with tenant context:
- `GET /api/academic/campuses` - Get campuses for current tenant
- `POST /api/academic/campuses` - Create campus for current tenant
- etc.
