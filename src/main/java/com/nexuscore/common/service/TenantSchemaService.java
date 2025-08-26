package com.nexuscore.common.service;

import com.nexuscore.common.util.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for handling tenant-specific schema operations.
 * 
 * This service provides methods to work with tenant-specific data by dynamically
 * resolving the correct schema based on the current tenant context.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
public class TenantSchemaService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Gets the current tenant's schema name.
     * 
     * @return The schema name in format "tenant_{subdomain}"
     * @throws IllegalStateException if no tenant context is available
     */
    public String getCurrentTenantSchema() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("No tenant context available");
        }
        
        String subdomain = getTenantSubdomain(tenantId);
        if (subdomain == null) {
            throw new IllegalStateException("Could not resolve subdomain for tenant: " + tenantId);
        }
        
        String schemaName = "tenant_" + subdomain;
        log.debug("Resolved schema: {} for tenant: {}", schemaName, tenantId);
        
        return schemaName;
    }
    
    /**
     * Gets the tenant subdomain from the database.
     * 
     * @param tenantId The tenant UUID
     * @return The subdomain or null if not found
     */
    private String getTenantSubdomain(UUID tenantId) {
        try {
            String sql = "SELECT subdomain FROM public.tenants WHERE id = ?";
            return jdbcTemplate.queryForObject(sql, String.class, tenantId);
        } catch (Exception e) {
            log.error("Error getting subdomain for tenant {}: {}", tenantId, e.getMessage());
            return null;
        }
    }
    
    /**
     * Sets the search path to the current tenant's schema.
     * This ensures all subsequent queries use the correct schema.
     */
    public void setCurrentTenantSchema() {
        String schema = getCurrentTenantSchema();
        String sql = "SET search_path TO " + schema + ", public";
        jdbcTemplate.execute(sql);
        log.debug("Set search path to: {}", schema);
    }
    
    /**
     * Executes a query in the current tenant's schema context.
     * 
     * @param sql The SQL query to execute
     * @param args Query parameters
     * @return The result
     */
    public <T> T executeInTenantSchema(String sql, Class<T> requiredType, Object... args) {
        setCurrentTenantSchema();
        return jdbcTemplate.queryForObject(sql, requiredType, args);
    }
    
    /**
     * Checks if a tenant schema exists.
     * 
     * @param schemaName The schema name to check
     * @return true if the schema exists
     */
    public boolean schemaExists(String schemaName) {
        try {
            String sql = "SELECT EXISTS(SELECT 1 FROM information_schema.schemata WHERE schema_name = ?)";
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, schemaName));
        } catch (Exception e) {
            log.error("Error checking if schema exists {}: {}", schemaName, e.getMessage());
            return false;
        }
    }
    
    /**
     * Creates a tenant schema if it doesn't exist.
     * 
     * @param schemaName The schema name to create
     */
    @Transactional
    public void createSchemaIfNotExists(String schemaName) {
        if (!schemaExists(schemaName)) {
            String sql = "CREATE SCHEMA IF NOT EXISTS " + schemaName;
            jdbcTemplate.execute(sql);
            log.info("Created schema: {}", schemaName);
        }
    }

    /**
     * Creates a complete tenant schema with all necessary tables.
     * This method should be called when a new tenant is created.
     * 
     * @param tenantId The tenant UUID
     * @param subdomain The tenant subdomain
     */
    @Transactional
    public void createTenantSchema(UUID tenantId, String subdomain) {
        String schemaName = "tenant_" + subdomain;
        
        log.info("Creating tenant schema: {} for tenant: {}", schemaName, tenantId);
        
        createSchemaIfNotExists(schemaName);
        
        createTenantTables(schemaName);
        
        log.info("Successfully created tenant schema: {} with all tables", schemaName);
    }

    /**
     * Creates all necessary tables in the tenant schema.
     * 
     * @param schemaName The schema name where tables should be created
     */
    private void createTenantTables(String schemaName) {
        try {
            String campusTable = """
                CREATE TABLE IF NOT EXISTS %s.campus (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    code VARCHAR(50) NOT NULL,
                    name VARCHAR(255) NOT NULL,
                    legal_name VARCHAR(255),
                    address TEXT,
                    max_students INTEGER NOT NULL,
                    branch_count INTEGER DEFAULT 0,
                    description TEXT,
                    foundation_year INTEGER,
                    gender VARCHAR(50),
                    languages TEXT[],
                    religion VARCHAR(100),
                    calendar_type VARCHAR(50),
                    mission TEXT,
                    vision TEXT,
                    logo_url VARCHAR(512),
                    custom_fields JSONB,
                    is_active BOOLEAN DEFAULT true,
                    created_at TIMESTAMP NOT NULL,
                    updated_at TIMESTAMP NOT NULL,
                    CONSTRAINT ux_campus_tenant_code UNIQUE (tenant_id, code)
                )
                """.formatted(schemaName);
            
            jdbcTemplate.execute(campusTable);
            
            String campusBranchTable = """
                CREATE TABLE IF NOT EXISTS %s.campus_branch (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    campus_id UUID NOT NULL,
                    code VARCHAR(50) NOT NULL,
                    name VARCHAR(255) NOT NULL,
                    address TEXT,
                    phone VARCHAR(50),
                    email VARCHAR(255),
                    principal_name VARCHAR(255),
                    max_students INTEGER NOT NULL,
                    current_students INTEGER DEFAULT 0,
                    description TEXT,
                    is_active BOOLEAN DEFAULT true,
                    created_at TIMESTAMP NOT NULL,
                    updated_at TIMESTAMP NOT NULL,
                    CONSTRAINT ux_branch_tenant_code UNIQUE (tenant_id, code),
                    CONSTRAINT fk_branch_campus FOREIGN KEY (campus_id) REFERENCES %s.campus(id)
                )
                """.formatted(schemaName, schemaName);
            
            jdbcTemplate.execute(campusBranchTable);

            String academicLevelTable = """
                CREATE TABLE IF NOT EXISTS %s.academic_level (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    code VARCHAR(50) NOT NULL,
                    name VARCHAR(255) NOT NULL,
                    description TEXT,
                    min_age INTEGER,
                    max_age INTEGER,
                    grade_order INTEGER NOT NULL,
                    is_active BOOLEAN DEFAULT true,
                    created_at TIMESTAMP NOT NULL,
                    updated_at TIMESTAMP NOT NULL,
                    CONSTRAINT ux_level_tenant_code UNIQUE (tenant_id, code)
                )
                """.formatted(schemaName);
            
            jdbcTemplate.execute(academicLevelTable);
            
            // TODO Need to add more tables as needed for other modules.
            
            log.info("Created all tables in schema: {}", schemaName);
            
        } catch (Exception e) {
            log.error("Error creating tables in schema {}: {}", schemaName, e.getMessage());
            throw new RuntimeException("Failed to create tenant tables", e);
        }
    }

    /**
     * Drops a tenant schema and all its data.
     * Use with caution!
     * 
     * @param schemaName The schema name to drop
     */
    @Transactional
    public void dropTenantSchema(String schemaName) {
        if (schemaExists(schemaName)) {
            String sql = "DROP SCHEMA IF EXISTS " + schemaName + " CASCADE";
            jdbcTemplate.execute(sql);
            log.warn("Dropped schema: {} and all its data", schemaName);
        }
    }

    /**
     * Validates that a tenant schema is properly set up.
     * 
     * @param schemaName The schema name to validate
     * @return true if the schema is valid
     */
    public boolean validateTenantSchema(String schemaName) {
        if (!schemaExists(schemaName)) {
            return false;
        }
        
        String[] essentialTables = {"campus", "campus_branch", "academic_level"};
        
        for (String table : essentialTables) {
            try {
                String sql = "SELECT EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema = ? AND table_name = ?)";
                Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, schemaName, table);
                if (!Boolean.TRUE.equals(exists)) {
                    log.warn("Essential table {} missing in schema {}", table, schemaName);
                    return false;
                }
            } catch (Exception e) {
                log.error("Error checking table {} in schema {}: {}", table, schemaName, e.getMessage());
                return false;
            }
        }
        
        return true;
    }
}
