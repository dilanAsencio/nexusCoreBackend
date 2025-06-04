package com.nexuscore.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Context handler for multi-tenant operations
 * Manages tenant-specific information within the current thread context
 */
@Component
@Slf4j
public class TenantContext {

    private static final ThreadLocal<UUID> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<String> currentSubdomain = new ThreadLocal<>();
    private static final ThreadLocal<String> currentSchemaName = new ThreadLocal<>();

    /**
     * Sets the tenant ID for the current thread
     * 
     * @param tenantId UUID of the tenant
     */
    public static void setTenantId(UUID tenantId) {
        log.debug("Setting tenant ID: {}", tenantId);
        currentTenant.set(tenantId);
    }

    /**
     * Gets the tenant ID for the current thread
     * 
     * @return UUID of the current tenant or null if not set
     */
    public static UUID getTenantId() {
        UUID tenantId = currentTenant.get();
        log.debug("Getting tenant ID: {}", tenantId);
        return tenantId;
    }

    /**
     * Sets the subdomain for the current tenant thread
     * 
     * @param subdomain Tenant subdomain (e.g., "school-demo")
     */
    public static void setSubdomain(String subdomain) {
        log.debug("Setting subdomain: {}", subdomain);
        currentSubdomain.set(subdomain);
    }

    /**
     * Gets the subdomain for the current tenant thread
     * 
     * @return Current tenant subdomain or null if not set
     */
    public static String getSubdomain() {
        String subdomain = currentSubdomain.get();
        log.debug("Getting subdomain: {}", subdomain);
        return subdomain;
    }

    /**
     * Sets the schema name for the current tenant thread
     * 
     * @param schemaName Schema name (e.g., "tenant_school_demo")
     */
    public static void setSchemaName(String schemaName) {
        log.debug("Setting schema name: {}", schemaName);
        currentSchemaName.set(schemaName);
    }

    /**
     * Gets the schema name for the current tenant thread
     * 
     * @return Current tenant schema name or null if not set
     */
    public static String getSchemaName() {
        String schemaName = currentSchemaName.get();
        log.debug("Getting schema name: {}", schemaName);
        return schemaName;
    }

    /**
     * Clears all tenant context data for the current thread
     * 
     * This method should be called at the end of each request to
     * prevent memory leaks and cross-request contamination.
     */
    public static void clear() {
        log.debug("Clearing tenant context");
        currentTenant.remove();
        currentSubdomain.remove();
        currentSchemaName.remove();
    }

    /**
     * Checks if the tenant context is set
     * 
     * @return true if tenant ID is set, false otherwise
     */
    public static boolean isSet() {
        boolean isSet = currentTenant.get() != null;
        log.debug("Tenant context is set: {}", isSet);
        return isSet;
    }

    /**
     * Executes a code block with a specific tenant context
     * 
     * Useful for operations that need to run in the context of a specific tenant,
     * restoring the original context upon completion.
     * 
     * @param tenantId Tenant ID
     * @param subdomain Tenant subdomain
     * @param schemaName Tenant schema name
     * @param callback Function to execute within the context
     * @param <T> Return type of the callback function
     * @return Result of the callback execution
     */
    public static <T> T executeWithTenant(UUID tenantId, String subdomain, String schemaName, 
                                          TenantContextCallback<T> callback) {
        UUID previousTenantId = getTenantId();
        String previousSubdomain = getSubdomain();
        String previousSchemaName = getSchemaName();
        
        try {
            setTenantId(tenantId);
            setSubdomain(subdomain);
            setSchemaName(schemaName);
            return callback.execute();
        } finally {
            if (previousTenantId != null) {
                setTenantId(previousTenantId);
                setSubdomain(previousSubdomain);
                setSchemaName(previousSchemaName);
            } else {
                clear();
            }
        }
    }

    /**
     * Functional interface for tenant context callbacks
     */
    @FunctionalInterface
    public interface TenantContextCallback<T> {
        T execute();
    }

    /**
     * Validates that the tenant context is properly set
     * 
     * @throws IllegalStateException if the context is not set
     */
    public static void validateContext() {
        if (!isSet()) {
            throw new IllegalStateException(
                "Tenant context is not set. Please ensure tenant identification is properly configured."
            );
        }
    }

    /**
     * Gets a summary of the current tenant context
     * 
     * @return String containing current context information
     */
    public static String getContextSummary() {
        return String.format("TenantContext{tenantId=%s, subdomain='%s', schemaName='%s'}", 
                            getTenantId(), getSubdomain(), getSchemaName());
    }

    /**
     * Checks if the current tenant has a specific ID
     * 
     * @param tenantId Tenant ID to check
     * @return true if the current tenant matches the provided ID
     */
    public static boolean isCurrentTenant(UUID tenantId) {
        UUID currentTenantId = getTenantId();
        return currentTenantId != null && currentTenantId.equals(tenantId);
    }

    /**
     * Gets the complete context for the current tenant
     * 
     * @return TenantInfo containing all context information
     */
    public static TenantInfo getCurrentTenantInfo() {
        return TenantInfo.builder()
                .tenantId(getTenantId())
                .subdomain(getSubdomain())
                .schemaName(getSchemaName())
                .build();
    }

    /**
     * Class to encapsulate complete tenant information
     */
    @lombok.Builder
    @lombok.Data
    public static class TenantInfo {
        private UUID tenantId;
        private String subdomain;
        private String schemaName;

        public boolean isComplete() {
            return tenantId != null && subdomain != null && schemaName != null;
        }
    }
}