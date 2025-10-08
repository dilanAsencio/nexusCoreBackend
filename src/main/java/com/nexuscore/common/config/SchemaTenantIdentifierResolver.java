package com.nexuscore.common.config;

import com.nexuscore.common.util.TenantContext;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class SchemaTenantIdentifierResolver implements CurrentTenantIdentifierResolver {

    private final String defaultTenant;

    public SchemaTenantIdentifierResolver(
            org.springframework.core.env.Environment env
    ) {
        this.defaultTenant = env.getProperty("DB_DEFAULT_TENANT", "public");
    }

    @Override
    public String resolveCurrentTenantIdentifier() {
        String schema = TenantContext.getSchemaName();
        return (schema != null && !schema.isEmpty()) ? schema : defaultTenant;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}