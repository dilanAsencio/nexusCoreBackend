package com.nexuscore.publiccontent.service;

import com.nexuscore.common.db.SchemaUtils;
import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Cross-schema branch (campus) service.
 * <p>
 * Resolves tenant schema and queries schema.campus_branch (read-only).
 * Provides access to branch/campus information from tenant-specific schemas
 * for public consumption. Delegates to TenantBranchCacheService for cached operations.
 * </p>
 *
 * <ul>
 *   <li>Schema resolution from tenant ID</li>
 *   <li>Cross-schema queries for branch data</li>
 *   <li>Safe schema name validation</li>
 *   <li>Error handling for missing schemas</li>
 *   <li>Caching support through delegation</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.1
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantBranchService {

    private final JdbcTemplate jdbcTemplate;
    private final TenantBranchCacheService cacheService;

    /**
     * List public branches for a tenant.
     * <p>
     * Delegates to cache service to ensure proper cache interception.
     * Results are cached for 10 minutes.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @return list of public branch DTOs
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public List<PublicBranchDto> listBranches(UUID tenantId) {
        log.info("🔵 Listing branches for tenant: {}", tenantId);
        
        long startTime = System.currentTimeMillis();
        List<PublicBranchDto> branches = cacheService.listBranchesCached(tenantId);
        long duration = System.currentTimeMillis() - startTime;
        
        String cacheStatus = duration < 50 ? "✅ CACHE HIT" : "🔴 CACHE MISS";
        log.info("{} - Listed {} branches for tenant {} in {}ms", 
                 cacheStatus, branches.size(), tenantId, duration);
        
        return branches;
    }

    /**
     * Get a specific branch by ID for a tenant.
     * <p>
     * Delegates to cache service to ensure proper cache interception.
     * Results are cached for 10 minutes.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @param branchId the branch UUID
     * @return the branch DTO if found, null otherwise
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public PublicBranchDto getBranchById(UUID tenantId, UUID branchId) {
        log.info("🔵 Getting branch {} for tenant: {}", branchId, tenantId);
        
        long startTime = System.currentTimeMillis();
        PublicBranchDto branch = cacheService.getBranchByIdCached(tenantId, branchId).orElse(null);
        long duration = System.currentTimeMillis() - startTime;
        
        String cacheStatus = duration < 50 ? "✅ CACHE HIT" : "🔴 CACHE MISS";
        log.info("{} - Retrieved branch {} for tenant {} in {}ms", 
                 cacheStatus, branchId, tenantId, duration);
        
        return branch;
    }

    /**
     * List branches for a specific campus of a tenant.
     * <p>
     * Delegates to cache service to ensure proper cache interception.
     * Results are cached for 10 minutes.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @param campusId the campus UUID
     * @return list of public branch DTOs for the specified campus
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public List<PublicBranchDto> listBranchesByCampus(UUID tenantId, UUID campusId) {
        log.info("🔵 Listing branches for campus {} of tenant: {}", campusId, tenantId);
        
        long startTime = System.currentTimeMillis();
        List<PublicBranchDto> branches = cacheService.listBranchesByCampusCached(tenantId, campusId);
        long duration = System.currentTimeMillis() - startTime;
        
        String cacheStatus = duration < 50 ? "✅ CACHE HIT" : "🔴 CACHE MISS";
        log.info("{} - Listed {} branches for campus {} of tenant {} in {}ms", 
                 cacheStatus, branches.size(), campusId, tenantId, duration);
        
        return branches;
    }

    /**
     * Check if a tenant schema exists and is accessible.
     *
     * @param tenantId the tenant UUID
     * @return true if schema exists and is accessible
     */
    public boolean isTenantSchemaAccessible(UUID tenantId) {
        try {
            String schema = resolveSchemaFromTenantConfigs(tenantId);
            
            // Check if the schema exists in the database
            String checkSql = "SELECT EXISTS(SELECT 1 FROM information_schema.schemata WHERE schema_name = ?)";
            Boolean exists = jdbcTemplate.queryForObject(checkSql, Boolean.class, schema);
            
            return Boolean.TRUE.equals(exists);
            
        } catch (Exception e) {
            log.debug("Tenant schema not accessible for tenant {}: {}", tenantId, e.getMessage());
            return false;
        }
    }

    /**
     * Get tenant schema name for a given tenant ID.
     *
     * @param tenantId the tenant UUID
     * @return the schema name
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public String getTenantSchemaName(UUID tenantId) {
        return resolveSchemaFromTenantConfigs(tenantId);
    }

    /**
     * Resolve schema from tenant_configs table.
     *
     * @param tenantId the tenant UUID
     * @return the validated schema name
     * @throws SchemaNotFoundException if tenant or schema not found
     */
    private String resolveSchemaFromTenantConfigs(UUID tenantId) {
        String sql = "SELECT schema_name FROM public.tenant_configs " +
                    "WHERE tenant_id = ? AND is_active = true";
        String schema = jdbcTemplate.query(sql, rs -> rs.next() ? rs.getString(1) : null, tenantId);
        if (schema == null) {
            throw new SchemaNotFoundException("tenantId=" + tenantId);
        }
        return SchemaUtils.requireSafeSchema(schema);
    }
}