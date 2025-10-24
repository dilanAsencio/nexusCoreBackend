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
                c.id AS campus_id,
                c.code AS campus_code,
                c.name AS campus_name,
                c.legal_name AS campus_legal_name,
                c.description AS campus_description,
                c.logo_url AS campus_logo_url,
                c.foundation_year AS campus_foundation_year,
                c.gender AS campus_gender,
                c.languages AS campus_languages,
                c.religion AS campus_religion,
                c.calendar_type AS campus_calendar_type,
                c.max_students AS campus_max_students,
                c.branch_count AS campus_branch_count,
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
                c.id AS campus_id,
                c.code AS campus_code,
                c.name AS campus_name,
                c.legal_name AS campus_legal_name,
                c.description AS campus_description,
                c.logo_url AS campus_logo_url,
                c.foundation_year AS campus_foundation_year,
                c.gender AS campus_gender,
                c.languages AS campus_languages,
                c.religion AS campus_religion,
                c.calendar_type AS campus_calendar_type,
                c.max_students AS campus_max_students,
                c.branch_count AS campus_branch_count,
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
                c.id AS campus_id,
                c.code AS campus_code,
                c.name AS campus_name,
                c.legal_name AS campus_legal_name,
                c.description AS campus_description,
                c.logo_url AS campus_logo_url,
                c.foundation_year AS campus_foundation_year,
                c.gender AS campus_gender,
                c.languages AS campus_languages,
                c.religion AS campus_religion,
                c.calendar_type AS campus_calendar_type,
                c.max_students AS campus_max_students,
                c.branch_count AS campus_branch_count,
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
     * Map ResultSet row to PublicBranchDto with structured data.
     * 
     * This method constructs the new structured DTOs (AddressInfo, FacilitiesInfo,
     * enriched CampusBasicInfo) from the ResultSet.
     *
     * @param rs the result set
     * @param rowNum row number
     * @return mapped PublicBranchDto
     * @throws SQLException if database access fails
     */
    private PublicBranchDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        List<String> photos = extractPhotosArray(rs, "photos");
        
        PublicBranchDto.AddressInfo addressInfo = buildAddressInfo(rs);
        
        PublicBranchDto.FacilitiesInfo facilities = PublicBranchDto.FacilitiesInfo.builder()
                .hasGreenZones(getBoolean(rs, "has_green_zones"))
                .hasLaboratory(getBoolean(rs, "has_laboratory"))
                .hasSportsZones(getBoolean(rs, "has_sports_zones"))
                .build();
        
        UUID campusId = toUuid(rs, "campus_id");
        PublicBranchDto.CampusBasicInfo campusInfo = null;
        
        if (campusId != null) {
            campusInfo = buildEnrichedCampusInfo(rs, campusId);
        }
        
        int academicLevelCount = rs.getInt("academic_level_count");
        int academicGradeCount = rs.getInt("academic_grade_count");
        
        return PublicBranchDto.builder()
                .id(toUuid(rs, "id"))
                .name(rs.getString("name"))
                .code(rs.getString("campus_code"))
                .phone(null)
                .email(null)
                .latitude(null)
                .longitude(null)
                .main(campusId != null)
                .isActive(getBoolean(rs, "is_active"))
                .addressInfo(addressInfo)
                .facilities(facilities)
                .campusId(campusId)
                .photos(photos)
                .hasAcademicLevels(academicLevelCount > 0)
                .hasAcademicGrades(academicGradeCount > 0)
                .academicLevelCount(academicLevelCount)
                .academicGradeCount(academicGradeCount)
                .campusInfo(campusInfo)
                .build();
    }

    /**
     * Builds AddressInfo DTO from ResultSet with formatted full address.
     *
     * @param rs the result set
     * @return structured AddressInfo DTO
     * @throws SQLException if database access fails
     */
    private PublicBranchDto.AddressInfo buildAddressInfo(ResultSet rs) throws SQLException {
        String streetType = rs.getString("street_type");
        String streetName = rs.getString("street_name");
        String numberPrimary = rs.getString("number_primary");
        String complementPrimary = rs.getString("complement_primary");
        String numberSecondary = rs.getString("number_secondary");
        String complementSecondary = rs.getString("complement_secondary");
        String neighborhood = rs.getString("neighborhood");
        String city = rs.getString("city");
        String department = rs.getString("department");
        
        String fullAddress = buildFullAddress(
            streetType, streetName, 
            numberPrimary, complementPrimary,
            numberSecondary, complementSecondary,
            neighborhood, city, department
        );
        
        return PublicBranchDto.AddressInfo.builder()
                .streetType(streetType)
                .streetName(streetName)
                .numberPrimary(numberPrimary)
                .complementPrimary(complementPrimary)
                .numberSecondary(numberSecondary)
                .complementSecondary(complementSecondary)
                .neighborhood(neighborhood)
                .city(city)
                .department(department)
                .fullAddress(fullAddress)
                .build();
    }

    /**
     * Builds a formatted full address string from components.
     * Format: "Calle 72 #10A-45 Piso 3, Chapinero, Bogotá, Cundinamarca"
     *
     * @param streetType type of street
     * @param streetName street name
     * @param numberPrimary primary number
     * @param complementPrimary primary complement
     * @param numberSecondary secondary number
     * @param complementSecondary secondary complement
     * @param neighborhood neighborhood name
     * @param city city name
     * @param department department name
     * @return formatted full address
     */
    private String buildFullAddress(
            String streetType, String streetName,
            String numberPrimary, String complementPrimary,
            String numberSecondary, String complementSecondary,
            String neighborhood, String city, String department) {
        
        StringBuilder address = new StringBuilder();
        
        // Street portion
        if (streetType != null && !streetType.isBlank()) {
            address.append(streetType).append(" ");
        }
        if (streetName != null && !streetName.isBlank()) {
            address.append(streetName).append(" ");
        }
        if (numberPrimary != null && !numberPrimary.isBlank()) {
            address.append("#").append(numberPrimary);
            if (complementPrimary != null && !complementPrimary.isBlank()) {
                address.append(complementPrimary);
            }
        }
        if (numberSecondary != null && !numberSecondary.isBlank()) {
            address.append("-").append(numberSecondary);
            if (complementSecondary != null && !complementSecondary.isBlank()) {
                address.append(" ").append(complementSecondary);
            }
        }
        
        // Locality portion
        if (neighborhood != null && !neighborhood.isBlank()) {
            if (address.length() > 0) address.append(", ");
            address.append(neighborhood);
        }
        if (city != null && !city.isBlank()) {
            if (address.length() > 0) address.append(", ");
            address.append(city);
        }
        if (department != null && !department.isBlank()) {
            if (address.length() > 0) address.append(", ");
            address.append(department);
        }
        
        return address.toString().trim();
    }

    /**
     * Builds enriched CampusBasicInfo from ResultSet.
     * Extracts all campus-related fields including languages array.
     *
     * @param rs the result set
     * @param campusId the campus UUID
     * @return enriched CampusBasicInfo DTO
     * @throws SQLException if database access fails
     */
    private PublicBranchDto.CampusBasicInfo buildEnrichedCampusInfo(
            ResultSet rs, 
            UUID campusId) throws SQLException {
        
        List<String> languages = extractLanguagesArray(rs, "campus_languages");
        
        return PublicBranchDto.CampusBasicInfo.builder()
                .id(campusId)
                .code(rs.getString("campus_code"))
                .name(rs.getString("campus_name"))
                .legalName(rs.getString("campus_legal_name"))
                .description(rs.getString("campus_description"))
                .logoUrl(rs.getString("campus_logo_url"))
                .foundationYear(getNullableInteger(rs, "campus_foundation_year"))
                .gender(rs.getString("campus_gender"))
                .languages(languages)
                .religion(rs.getString("campus_religion"))
                .calendarType(rs.getString("campus_calendar_type"))
                .maxStudents(getNullableInteger(rs, "campus_max_students"))
                .branchCount(getNullableInteger(rs, "campus_branch_count"))
                .build();
    }

    /**
     * Extract languages array from PostgreSQL array column.
     *
     * @param rs the result set
     * @param columnName column name
     * @return list of language strings
     * @throws SQLException if database access fails
     */
    private List<String> extractLanguagesArray(ResultSet rs, String columnName) throws SQLException {
        try {
            java.sql.Array languagesArray = rs.getArray(columnName);
            if (languagesArray != null) {
                Object[] languagesObj = (Object[]) languagesArray.getArray();
                if (languagesObj != null && languagesObj.length > 0) {
                    List<String> languages = new ArrayList<>();
                    for (Object lang : languagesObj) {
                        if (lang != null) {
                            languages.add(lang.toString());
                        }
                    }
                    return languages;
                }
            }
        } catch (Exception e) {
            log.debug("Could not extract languages array from column '{}': {}", columnName, e.getMessage());
        }
        return List.of();
    }

    /**
     * Safely gets a boolean value from ResultSet, handling nulls.
     *
     * @param rs the result set
     * @param columnName column name
     * @return boolean value or false if null
     * @throws SQLException if database access fails
     */
    private Boolean getBoolean(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) return false;
        return rs.getBoolean(columnName);
    }

    /**
     * Safely gets an integer value from ResultSet, handling nulls.
     *
     * @param rs the result set
     * @param columnName column name
     * @return Integer value or null if null
     * @throws SQLException if database access fails
     */
    private Integer getNullableInteger(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) return null;
        return rs.getInt(columnName);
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