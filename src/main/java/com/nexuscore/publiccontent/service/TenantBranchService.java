package com.nexuscore.publiccontent.service;

import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import com.nexuscore.common.db.SchemaUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Cross-schema branch (campus) service.
 * <p>
 * Resolves tenant schema and queries schema.campus_branch (read-only).
 * Provides access to branch/campus information from tenant-specific schemas
 * for public consumption.
 * </p>
 *
 * <ul>
 *   <li>Schema resolution from tenant ID</li>
 *   <li>Cross-schema queries for branch data</li>
 *   <li>Safe schema name validation</li>
 *   <li>Error handling for missing schemas</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantBranchService {

    private final JdbcTemplate jdbcTemplate;
    private final PublicTenantSearchRepository tenantSearchRepository;

    /**
     * Resolve schema from tenant_configs table.
     * <p>
     * Queries the public.tenant_configs table to get the schema_name
     * for the given tenant ID.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @return the validated schema name
     * @throws SchemaNotFoundException if tenant or schema not found
     */
    private String resolveSchemaFromTenantConfigs(UUID tenantId) {
        String sql = "SELECT schema_name FROM public.tenant_configs " +
                    "WHERE tenant_id = ? AND is_active = true";
        String schema = jdbcTemplate.query(sql, rs -> rs.next() ? rs.getString(1) : null, tenantId);
        if (schema == null) throw new SchemaNotFoundException("tenantId=" + tenantId);
        return SchemaUtils.requireSafeSchema(schema);
    }

    /**
     * List public branches for a tenant.
     * <p>
     * Selects schema via Route A (tenant_configs) and falls back to Route B (tenants) if needed.
     * Queries the campus_branch table in the tenant's schema for active branches.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @return list of public branch DTOs
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public List<PublicBranchDto> listBranches(UUID tenantId) {
        // Validate that tenant is public/visible before querying branches
        tenantSearchRepository.findByIdAndPublic(tenantId)
            .orElseThrow(() -> new SchemaNotFoundException("tenantId=" + tenantId));

        String schema = resolveSchemaFromTenantConfigs(tenantId);

        String sql = """
            SELECT 
                id,
                name,
                campus_id AS code,
                NULL AS phone,
                NULL AS email,
                CONCAT(
                    COALESCE(street_type || ' ', ''),
                    COALESCE(street_name, ''),
                    CASE WHEN number_primary IS NOT NULL THEN ' #' || number_primary ELSE '' END,
                    CASE WHEN complement_primary IS NOT NULL THEN ' - ' || complement_primary ELSE '' END,
                    CASE WHEN neighborhood IS NOT NULL THEN ', ' || neighborhood ELSE '' END
                ) AS address,
                city,
                department,
                NULL AS latitude,
                NULL AS longitude,
                CASE WHEN campus_id IS NOT NULL THEN true ELSE false END AS main
            FROM %s.campus_branch
            WHERE is_active = true
            ORDER BY 
                CASE WHEN campus_id IS NOT NULL THEN 0 ELSE 1 END,
                name ASC
        """.formatted(schema);

        try {
            List<PublicBranchDto> branches = jdbcTemplate.query(sql, TenantBranchService::mapRow);
            log.info("Found {} branches for tenant {} in schema '{}'", branches.size(), tenantId, schema);
            return branches;
            
        } catch (DataAccessException ex) {
            log.error("Cross-schema query failed for schema '{}', tenantId: {}, cause: {}", 
                     schema, tenantId, ex.getMessage());
            throw new SchemaNotFoundException(schema, ex);
        }
    }

    /**
     * Get a specific branch by ID for a tenant.
     *
     * @param tenantId the tenant UUID
     * @param branchId the branch UUID
     * @return the branch DTO if found
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    public PublicBranchDto getBranchById(UUID tenantId, UUID branchId) {
        log.info("Getting branch {} for tenant: {}", branchId, tenantId);
        
        String schema = resolveSchemaFromTenantConfigs(tenantId);

        String sql = """
            SELECT 
                id,
                name,
                campus_id AS code,
                NULL AS phone,
                NULL AS email,
                CONCAT(
                    COALESCE(street_type || ' ', ''),
                    COALESCE(street_name, ''),
                    CASE WHEN number_primary IS NOT NULL THEN ' #' || number_primary ELSE '' END,
                    CASE WHEN complement_primary IS NOT NULL THEN ' - ' || complement_primary ELSE '' END,
                    CASE WHEN neighborhood IS NOT NULL THEN ', ' || neighborhood ELSE '' END
                ) AS address,
                city,
                department,
                NULL AS latitude,
                NULL AS longitude,
                CASE WHEN campus_id IS NOT NULL THEN true ELSE false END AS main
            FROM %s.campus_branch
            WHERE id = ? AND is_active = true
        """.formatted(schema);

        try {
            List<PublicBranchDto> branches = jdbcTemplate.query(sql, TenantBranchService::mapRow, branchId);
            if (branches.isEmpty()) {
                log.warn("Branch {} not found for tenant {} in schema '{}'", branchId, tenantId, schema);
                return null;
            }
            
            log.info("Found branch {} for tenant {} in schema '{}'", branchId, tenantId, schema);
            return branches.get(0);
            
        } catch (DataAccessException ex) {
            log.error("Cross-schema query failed for branch {} in schema '{}', tenantId: {}, cause: {}", 
                     branchId, schema, tenantId, ex.getMessage());
            throw new SchemaNotFoundException(schema, ex);
        }
    }

    /**
     * Map ResultSet row to PublicBranchDto.
     *
     * @param rs the ResultSet
     * @param rowNum the row number
     * @return mapped PublicBranchDto
     * @throws SQLException if SQL error occurs
     */
    private static PublicBranchDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return PublicBranchDto.builder()
                .id(toUuid(rs, "id"))
                .name(rs.getString("name"))
                .code(rs.getString("code"))
                .phone(rs.getString("phone"))
                .email(rs.getString("email"))
                .address(rs.getString("address"))
                .city(rs.getString("city"))
                .department(rs.getString("department"))
                .latitude(getNullableDouble(rs, "latitude"))
                .longitude(getNullableDouble(rs, "longitude"))
                .main(rs.getObject("main") != null ? rs.getBoolean("main") : null)
                .build();
    }

    /**
     * Safely convert ResultSet value to UUID.
     *
     * @param rs the ResultSet
     * @param columnName the column name
     * @return the UUID or null
     * @throws SQLException if SQL error occurs
     */
    private static UUID toUuid(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) {
            return null;
        }
        if (obj instanceof UUID uuid) {
            return uuid;
        }
        return UUID.fromString(obj.toString());
    }

    /**
     * Safely get nullable Double from ResultSet.
     *
     * @param rs the ResultSet
     * @param columnName the column name
     * @return the Double or null
     * @throws SQLException if SQL error occurs
     */
    private static Double getNullableDouble(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        return obj == null ? null : rs.getDouble(columnName);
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
}
