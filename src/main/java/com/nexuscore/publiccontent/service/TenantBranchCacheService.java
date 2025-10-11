package com.nexuscore.publiccontent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexuscore.common.db.SchemaUtils;
import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Dedicated caching service for tenant branch operations.
 * <p>
 * This service is separated to avoid Spring's self-invocation problem
 * where @Cacheable annotations don't work when called from the same class.
 * </p>
 *
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantBranchCacheService {

    private final JdbcTemplate jdbcTemplate;
    private final PublicTenantSearchRepository tenantSearchRepository;

    /**
     * List public branches for a tenant with caching.
     * <p>
     * Cached for 10 minutes since branch data changes less frequently.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @return list of public branch DTOs
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    @Cacheable(
        value = "tenant-branches",
        key = "#tenantId.toString()"
    )
    public List<PublicBranchDto> listBranchesCached(UUID tenantId) {
        log.info("🔴 CACHE MISS - Fetching branches for tenant {} from database", tenantId);
        
        tenantSearchRepository.findByIdAndPublic(tenantId)
            .orElseThrow(() -> new SchemaNotFoundException("tenantId=" + tenantId));

        String schema = resolveSchemaFromTenantConfigs(tenantId);

        String sql = """
            SELECT 
                cb.id,
                cb.name,
                cb.campus_id,
                cb.street_type,
                cb.street_name,
                cb.number_primary,
                cb.complement_primary,
                cb.number_secondary,
                cb.complement_secondary,
                cb.department,
                cb.city,
                cb.neighborhood,
                cb.photos,
                cb.has_green_zones,
                cb.has_laboratory,
                cb.has_sports_zones,
                cb.is_active,
                c.code AS campus_code,
                c.name AS campus_name,
                c.logo_url AS campus_logo_url,
                CONCAT(
                    COALESCE(cb.street_type || ' ', ''),
                    COALESCE(cb.street_name, ''),
                    CASE WHEN cb.number_primary IS NOT NULL THEN ' #' || cb.number_primary ELSE '' END,
                    CASE WHEN cb.complement_primary IS NOT NULL THEN cb.complement_primary ELSE '' END,
                    CASE WHEN cb.number_secondary IS NOT NULL THEN '-' || cb.number_secondary ELSE '' END,
                    CASE WHEN cb.complement_secondary IS NOT NULL THEN ' ' || cb.complement_secondary ELSE '' END,
                    CASE WHEN cb.neighborhood IS NOT NULL THEN ', ' || cb.neighborhood ELSE '' END
                ) AS full_address,
                CASE 
                    WHEN cb.photos IS NOT NULL AND jsonb_typeof(cb.photos) = 'array' 
                    THEN jsonb_array_length(cb.photos)
                    ELSE 0
                END AS photo_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT al.id) 
                     FROM %s.academic_level al 
                     WHERE al.campus_branch_id = cb.id AND al.is_active = true),
                    0
                ) AS academic_level_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT ag.id) 
                     FROM %s.academic_grade ag 
                     INNER JOIN %s.academic_level al ON ag.academic_level_id = al.id
                     WHERE al.campus_branch_id = cb.id AND ag.is_active = true),
                    0
                ) AS academic_grade_count
            FROM %s.campus_branch cb
            LEFT JOIN %s.campus c ON cb.campus_id = c.id
            WHERE cb.is_active = true
            ORDER BY 
                CASE WHEN cb.campus_id IS NOT NULL THEN 0 ELSE 1 END,
                cb.name ASC
        """.formatted(schema, schema, schema, schema, schema);

        try {
            List<PublicBranchDto> branches = jdbcTemplate.query(sql, this::mapRow);
            log.info("Found {} branches for tenant {} in schema '{}' - SAVED TO CACHE", 
                     branches.size(), tenantId, schema);
            return branches;
            
        } catch (DataAccessException ex) {
            log.error("❌ FULL SQL ERROR for schema '{}', tenantId: {}", schema, tenantId);
            log.error("❌ Exception type: {}", ex.getClass().getName());
            log.error("❌ Error message: {}", ex.getMessage());
            log.error("❌ Root cause: {}", ex.getRootCause() != null ? ex.getRootCause().getMessage() : "null");
            log.error("❌ Full stack trace:", ex);
            throw new SchemaNotFoundException(schema, ex);
        }
    }

    /**
     * Get a specific branch by ID for a tenant with caching.
     * <p>
     * Cached for 10 minutes. Uses compound key for tenant+branch.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @param branchId the branch UUID
     * @return optional containing the branch DTO if found
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    @Cacheable(
        value = "tenant-branch-by-id",
        key = "#tenantId.toString() + '-' + #branchId.toString()"
    )
    public Optional<PublicBranchDto> getBranchByIdCached(UUID tenantId, UUID branchId) {
        log.info("🔴 CACHE MISS - Fetching branch {} for tenant {} from database", branchId, tenantId);
        
        String schema = resolveSchemaFromTenantConfigs(tenantId);

        String sql = """
            SELECT 
                cb.id,
                cb.name,
                cb.campus_id,
                cb.street_type,
                cb.street_name,
                cb.number_primary,
                cb.complement_primary,
                cb.number_secondary,
                cb.complement_secondary,
                cb.department,
                cb.city,
                cb.neighborhood,
                cb.photos,
                cb.has_green_zones,
                cb.has_laboratory,
                cb.has_sports_zones,
                cb.is_active,
                c.code AS campus_code,
                c.name AS campus_name,
                c.logo_url AS campus_logo_url,
                CONCAT(
                    COALESCE(cb.street_type || ' ', ''),
                    COALESCE(cb.street_name, ''),
                    CASE WHEN cb.number_primary IS NOT NULL THEN ' #' || cb.number_primary ELSE '' END,
                    CASE WHEN cb.complement_primary IS NOT NULL THEN cb.complement_primary ELSE '' END,
                    CASE WHEN cb.number_secondary IS NOT NULL THEN '-' || cb.number_secondary ELSE '' END,
                    CASE WHEN cb.complement_secondary IS NOT NULL THEN ' ' || cb.complement_secondary ELSE '' END,
                    CASE WHEN cb.neighborhood IS NOT NULL THEN ', ' || cb.neighborhood ELSE '' END
                ) AS full_address,
                CASE 
                    WHEN cb.photos IS NOT NULL AND jsonb_typeof(cb.photos) = 'array' 
                    THEN jsonb_array_length(cb.photos)
                    ELSE 0
                END AS photo_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT al.id) 
                     FROM %s.academic_level al 
                     WHERE al.campus_branch_id = cb.id AND al.is_active = true),
                    0
                ) AS academic_level_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT ag.id) 
                     FROM %s.academic_grade ag 
                     INNER JOIN %s.academic_level al ON ag.academic_level_id = al.id
                     WHERE al.campus_branch_id = cb.id AND ag.is_active = true),
                    0
                ) AS academic_grade_count
            FROM %s.campus_branch cb
            LEFT JOIN %s.campus c ON cb.campus_id = c.id
            WHERE cb.id = ? AND cb.is_active = true
        """.formatted(schema, schema, schema, schema, schema);

        try {
            List<PublicBranchDto> branches = jdbcTemplate.query(sql, this::mapRow, branchId);
            if (branches.isEmpty()) {
                log.warn("Branch {} not found for tenant {} in schema '{}'", branchId, tenantId, schema);
                return Optional.empty();
            }
            
            log.info("Found branch {} for tenant {} in schema '{}' - SAVED TO CACHE", 
                     branchId, tenantId, schema);
            return Optional.of(branches.get(0));
            
        } catch (DataAccessException ex) {
            log.error("❌ FULL SQL ERROR for branch {} in schema '{}', tenantId: {}", branchId, schema, tenantId);
            log.error("❌ Exception type: {}", ex.getClass().getName());
            log.error("❌ Error message: {}", ex.getMessage());
            log.error("❌ Root cause: {}", ex.getRootCause() != null ? ex.getRootCause().getMessage() : "null");
            log.error("❌ Full stack trace:", ex);
            throw new SchemaNotFoundException(schema, ex);
        }
    }

    /**
     * List branches for a specific campus of a tenant with caching.
     * <p>
     * Cached for 10 minutes. Uses compound key for tenant+campus.
     * </p>
     *
     * @param tenantId the tenant UUID
     * @param campusId the campus UUID
     * @return list of branch DTOs for the specified campus
     * @throws SchemaNotFoundException if schema cannot be resolved
     */
    @Cacheable(
        value = "tenant-campus-branches",
        key = "#tenantId.toString() + '-' + #campusId.toString()"
    )
    public List<PublicBranchDto> listBranchesByCampusCached(UUID tenantId, UUID campusId) {
        log.info("🔴 CACHE MISS - Fetching branches for campus {} of tenant {} from database", campusId, tenantId);
        
        tenantSearchRepository.findByIdAndPublic(tenantId)
            .orElseThrow(() -> new SchemaNotFoundException("tenantId=" + tenantId));

        String schema = resolveSchemaFromTenantConfigs(tenantId);

        String sql = """
            SELECT 
                cb.id,
                cb.name,
                cb.campus_id,
                cb.street_type,
                cb.street_name,
                cb.number_primary,
                cb.complement_primary,
                cb.number_secondary,
                cb.complement_secondary,
                cb.department,
                cb.city,
                cb.neighborhood,
                cb.photos,
                cb.has_green_zones,
                cb.has_laboratory,
                cb.has_sports_zones,
                cb.is_active,
                c.code AS campus_code,
                c.name AS campus_name,
                c.logo_url AS campus_logo_url,
                CONCAT(
                    COALESCE(cb.street_type || ' ', ''),
                    COALESCE(cb.street_name, ''),
                    CASE WHEN cb.number_primary IS NOT NULL THEN ' #' || cb.number_primary ELSE '' END,
                    CASE WHEN cb.complement_primary IS NOT NULL THEN cb.complement_primary ELSE '' END,
                    CASE WHEN cb.number_secondary IS NOT NULL THEN '-' || cb.number_secondary ELSE '' END,
                    CASE WHEN cb.complement_secondary IS NOT NULL THEN ' ' || cb.complement_secondary ELSE '' END,
                    CASE WHEN cb.neighborhood IS NOT NULL THEN ', ' || cb.neighborhood ELSE '' END
                ) AS full_address,
                CASE 
                    WHEN cb.photos IS NOT NULL AND jsonb_typeof(cb.photos) = 'array' 
                    THEN jsonb_array_length(cb.photos)
                    ELSE 0
                END AS photo_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT al.id) 
                     FROM %s.academic_level al 
                     WHERE al.campus_branch_id = cb.id AND al.is_active = true),
                    0
                ) AS academic_level_count,
                COALESCE(
                    (SELECT COUNT(DISTINCT ag.id) 
                     FROM %s.academic_grade ag 
                     INNER JOIN %s.academic_level al ON ag.academic_level_id = al.id
                     WHERE al.campus_branch_id = cb.id AND ag.is_active = true),
                    0
                ) AS academic_grade_count
            FROM %s.campus_branch cb
            LEFT JOIN %s.campus c ON cb.campus_id = c.id
            WHERE cb.campus_id = ? AND cb.is_active = true
            ORDER BY cb.name ASC
        """.formatted(schema, schema, schema, schema, schema);

        try {
            List<PublicBranchDto> branches = jdbcTemplate.query(sql, this::mapRow, campusId);
            log.info("Found {} branches for campus {} of tenant {} in schema '{}' - SAVED TO CACHE", 
                     branches.size(), campusId, tenantId, schema);
            return branches;
            
        } catch (DataAccessException ex) {
            log.error("❌ FULL SQL ERROR for campus {} in schema '{}', tenantId: {}", campusId, schema, tenantId);
            log.error("❌ Exception type: {}", ex.getClass().getName());
            log.error("❌ Error message: {}", ex.getMessage());
            log.error("❌ Root cause: {}", ex.getRootCause() != null ? ex.getRootCause().getMessage() : "null");
            log.error("❌ Full stack trace:", ex);
            throw new SchemaNotFoundException(schema, ex);
        }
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

    /**
     * Map ResultSet row to PublicBranchDto.
     */
    private PublicBranchDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        List<String> photos = extractPhotosArray(rs, "photos");
        
        List<String> features = new ArrayList<>();
        if (Boolean.TRUE.equals(rs.getObject("has_green_zones") != null ? rs.getBoolean("has_green_zones") : false)) {
            features.add("Green Zones");
        }
        if (Boolean.TRUE.equals(rs.getObject("has_laboratory") != null ? rs.getBoolean("has_laboratory") : false)) {
            features.add("Laboratory");
        }
        if (Boolean.TRUE.equals(rs.getObject("has_sports_zones") != null ? rs.getBoolean("has_sports_zones") : false)) {
            features.add("Sports Zones");
        }
        
        UUID campusId = toUuid(rs, "campus_id");
        PublicBranchDto.CampusBasicInfo campusInfo = null;
        if (campusId != null) {
            campusInfo = PublicBranchDto.CampusBasicInfo.builder()
                    .id(campusId)
                    .code(rs.getString("campus_code"))
                    .name(rs.getString("campus_name"))
                    .logoUrl(rs.getString("campus_logo_url"))
                    .build();
        }
        
        int academicLevelCount = rs.getInt("academic_level_count");
        int academicGradeCount = rs.getInt("academic_grade_count");
        
        return PublicBranchDto.builder()
                .id(toUuid(rs, "id"))
                .name(rs.getString("name"))
                .code(rs.getString("campus_id"))
                .phone(null)
                .email(null)
                .address(rs.getString("full_address"))
                .city(rs.getString("city"))
                .department(rs.getString("department"))
                .latitude(null)
                .longitude(null)
                .main(campusId != null)
                .isActive(rs.getObject("is_active") != null ? rs.getBoolean("is_active") : null)
                .campusId(campusId)
                .streetType(rs.getString("street_type"))
                .streetName(rs.getString("street_name"))
                .numberPrimary(rs.getString("number_primary"))
                .complementPrimary(rs.getString("complement_primary"))
                .numberSecondary(rs.getString("number_secondary"))
                .complementSecondary(rs.getString("complement_secondary"))
                .neighborhood(rs.getString("neighborhood"))
                .photos(photos)
                .hasGreenZones(rs.getObject("has_green_zones") != null ? rs.getBoolean("has_green_zones") : null)
                .hasLaboratory(rs.getObject("has_laboratory") != null ? rs.getBoolean("has_laboratory") : null)
                .hasSportsZones(rs.getObject("has_sports_zones") != null ? rs.getBoolean("has_sports_zones") : null)
                .fullAddress(rs.getString("full_address"))
                .photoCount(rs.getInt("photo_count"))
                .features(features)
                .hasAcademicLevels(academicLevelCount > 0)
                .hasAcademicGrades(academicGradeCount > 0)
                .academicLevelCount(academicLevelCount)
                .academicGradeCount(academicGradeCount)
                .campusInfo(campusInfo)
                .build();
    }

    /**
     * Safely convert ResultSet value to UUID.
     */
    private UUID toUuid(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) return null;
        if (obj instanceof UUID uuid) return uuid;
        return UUID.fromString(obj.toString());
    }

    /**
     * Safely get nullable Double from ResultSet.
     */
    private Double getNullableDouble(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        return obj == null ? null : rs.getDouble(columnName);
    }

    /**
     * Extract photos array from PostgreSQL JSONB column.
     */
    private List<String> extractPhotosArray(ResultSet rs, String columnName) throws SQLException {
        String photosJson = rs.getString(columnName);
        
        if (photosJson == null || photosJson.trim().isEmpty() || photosJson.equals("null")) {
            return new ArrayList<>();
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(photosJson);
            
            if (!jsonNode.isArray()) {
                return new ArrayList<>();
            }
            
            List<String> photos = new ArrayList<>();
            for (JsonNode photo : jsonNode) {
                if (photo != null && !photo.isNull()) {
                    photos.add(photo.asText());
                }
            }
            return photos;
            
        } catch (Exception e) {
            log.debug("Could not parse photos JSONB: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}