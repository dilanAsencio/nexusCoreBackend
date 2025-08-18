package com.nexuscore.common.service;

import com.nexuscore.common.model.TenantEntity;
import com.nexuscore.common.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for handling tenant provisioning operations.
 * 
 * This service is responsible for creating new tenants, setting up their schemas,
 * and initializing their basic data. It's the main entry point for tenant onboarding.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TenantProvisioningService {

    private final TenantRepository tenantRepository;
    private final TenantSchemaService tenantSchemaService;

    /**
     * Creates a new tenant with complete setup including schema and initial data.
     * 
     * @param tenantName The name of the tenant (school/institution)
     * @param subdomain The subdomain for the tenant (e.g., "colegio1", "school-demo")
     * @param planType The subscription plan type
     * @param adminUsername The admin username for the tenant
     * @param adminEmail The admin email
     * @param adminPassword The admin password
     * @return The created tenant entity
     */
    @Transactional
    public TenantEntity provisionNewTenant(String tenantName, String subdomain, TenantEntity.PlanType planType,
                                          String adminUsername, String adminEmail, String adminPassword) {
        
        log.info("Starting tenant provisioning for: {} (subdomain: {})", tenantName, subdomain);
        
        validateSubdomainUniqueness(subdomain);
        
        TenantEntity tenant = createTenantEntity(tenantName, subdomain, planType);
        
        tenantSchemaService.createTenantSchema(tenant.getId(), subdomain);
        
        initializeTenantData(tenant, adminUsername, adminEmail, adminPassword);
        
        log.info("Successfully provisioned tenant: {} with schema: {}", tenantName, tenant.getSchemaName());
        
        return tenant;
    }

    /**
     * Validates that the subdomain is unique across all tenants.
     * 
     * @param subdomain The subdomain to validate
     * @throws IllegalArgumentException if subdomain already exists
     */
    private void validateSubdomainUniqueness(String subdomain) {
        if (tenantRepository.existsBySubdomain(subdomain)) {
            throw new IllegalArgumentException("Subdomain '" + subdomain + "' is already in use");
        }
    }

    /**
     * Creates the tenant entity in the public schema.
     * 
     * @param tenantName The tenant name
     * @param subdomain The tenant subdomain
     * @param planType The subscription plan type
     * @return The created tenant entity
     */
    private TenantEntity createTenantEntity(String tenantName, String subdomain, TenantEntity.PlanType planType) {
        TenantEntity tenant = TenantEntity.builder()
                .id(UUID.randomUUID())
                .name(tenantName)
                .subdomain(subdomain)
                .schemaName("tenant_" + subdomain)
                .planType(planType)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        TenantEntity savedTenant = tenantRepository.save(tenant);
        log.info("Created tenant entity: {} with ID: {}", tenantName, savedTenant.getId());
        
        return savedTenant;
    }

    /**
     * Initializes the tenant with basic data including admin user and default configurations.
     * 
     * @param tenant The tenant entity
     * @param adminUsername The admin username
     * @param adminEmail The admin email
     * @param adminPassword The admin password
     */
    private void initializeTenantData(TenantEntity tenant, String adminUsername, 
                                    String adminEmail, String adminPassword) {
        
        log.info("Initializing tenant data for: {}", tenant.getName());
        
        try {
            createTenantAdminUser(tenant, adminUsername, adminEmail, adminPassword);
            
            createDefaultAcademicLevels(tenant);
            
            createDefaultCampus(tenant);
            
            log.info("Successfully initialized tenant data for: {}", tenant.getName());
            
        } catch (Exception e) {
            log.error("Error initializing tenant data for {}: {}", tenant.getName(), e.getMessage());
            throw new RuntimeException("Failed to initialize tenant data", e);
        }
    }

    /**
     * Creates the admin user for the tenant.
     * 
     * @param tenant The tenant entity
     * @param username The admin username
     * @param email The admin email
     * @param password The admin password
     */
    private void createTenantAdminUser(TenantEntity tenant, String username, 
                                     String email, String password) {
        
        log.info("Creating admin user: {} for tenant: {}", username, tenant.getName());
        
        // TODO: Integrate with AuthService to create the actual user
        // This should create the user in the public.users table with proper roles
    }

    /**
     * Creates default academic levels for the tenant.
     * 
     * @param tenant The tenant entity
     */
    private void createDefaultAcademicLevels(TenantEntity tenant) {
        log.info("Creating default academic levels for tenant: {}", tenant.getName());
        
        // This would create basic academic levels like:
        // - Pre-Kinder
        // - Kinder
        // - Primaria (1-6)
        // - Secundaria (7-12)
        
        // TODO: Implement academic level creation
    }

    /**
     * Creates a default campus for the tenant.
     * 
     * @param tenant The tenant entity
     */
    private void createDefaultCampus(TenantEntity tenant) {
        log.info("Creating default campus for tenant: {}", tenant.getName());
        
        // This would create a default campus with basic information
        
        // TODO: Implement campus creation
    }

    /**
     * Deactivates a tenant and optionally drops its schema.
     * 
     * @param tenantId The tenant ID to deactivate
     * @param dropSchema Whether to drop the tenant schema
     */
    @Transactional
    public void deactivateTenant(UUID tenantId, boolean dropSchema) {
        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        
        log.info("Deactivating tenant: {} (dropSchema: {})", tenant.getName(), dropSchema);
        
        tenant.setIsActive(false);
        tenant.setUpdatedAt(LocalDateTime.now());
        tenantRepository.save(tenant);
        
        if (dropSchema) {
            tenantSchemaService.dropTenantSchema(tenant.getSchemaName());
        }
        
        log.info("Successfully deactivated tenant: {}", tenant.getName());
    }

    /**
     * Reactivates a deactivated tenant.
     * 
     * @param tenantId The tenant ID to reactivate
     */
    @Transactional
    public void reactivateTenant(UUID tenantId) {
        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        
        log.info("Reactivating tenant: {}", tenant.getName());
        
        if (!tenantSchemaService.validateTenantSchema(tenant.getSchemaName())) {
            throw new IllegalStateException("Tenant schema is not valid: " + tenant.getSchemaName());
        }
        
        tenant.setIsActive(true);
        tenant.setUpdatedAt(LocalDateTime.now());
        tenantRepository.save(tenant);
        
        log.info("Successfully reactivated tenant: {}", tenant.getName());
    }

    /**
     * Gets tenant provisioning statistics.
     * 
     * @return Map containing provisioning statistics
     */
    public java.util.Map<String, Object> getProvisioningStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        long totalTenants = tenantRepository.count();
        long activeTenants = tenantRepository.countActiveTenants();
        long inactiveTenants = totalTenants - activeTenants;
        
        stats.put("totalTenants", totalTenants);
        stats.put("activeTenants", activeTenants);
        stats.put("inactiveTenants", inactiveTenants);
        
        return stats;
    }
}
