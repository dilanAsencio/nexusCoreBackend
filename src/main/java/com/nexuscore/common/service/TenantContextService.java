package com.nexuscore.common.service;

import java.util.UUID;

/**
 * Service to manage the current tenant context in multi-tenant requests.
 * Extracts and exposes the current tenantId from the security context.
 */
public interface TenantContextService {
    
    /**
     * Returns the UUID of the current tenant.
     * @return UUID of the current tenant
     * @throws IllegalStateException if there is no tenant in the context
     */
    UUID getCurrentTenantId();
    
    /**
     * Sets the current tenant in the request context.
     * Used by security filters and middleware.
     * @param tenantId UUID of the tenant to set
     */
    void setCurrentTenantId(UUID tenantId);
    
    /**
     * Clears the current tenant context.
     * Should be called at the end of each request to avoid context leaks.
     */
    void clear();
    
    /**
     * Checks if there is a tenant set in the current context.
     * @return true if there is a tenant, false otherwise
     */
    boolean hasTenantInContext();
    
    /**
     * Gets the current tenant optionally (does not throw exception).
     * @return UUID of the tenant or null if not present
     */
    UUID getCurrentTenantIdOptional();
}
