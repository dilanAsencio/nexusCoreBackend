package com.nexuscore.publiccontent.service;

import com.nexuscore.common.db.SchemaUtils;
import com.nexuscore.common.dto.CacheablePage;
import com.nexuscore.publiccontent.dto.TenantWithCampusesDto;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dedicated caching service for tenant-campus operations.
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
public class TenantCampusCacheService {

    private final JdbcTemplate jdbcTemplate;
    private final PublicTenantSearchRepository publicTenantSearchRepository;

    /**
     * Cached method that retrieves all active tenants with their campuses.
     * <p>
     * This method is in a separate service to ensure Spring's caching
     * proxy can properly intercept it. Returns CacheablePage for
     * proper Redis serialization.
     * </p>
     *
     * @param pageable pagination and sorting parameters
     * @return cacheable page of tenants with their campuses
     */
    @Cacheable(
        value = "tenants-with-campuses", 
        key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort.toString()"
    )
    public CacheablePage<TenantWithCampusesDto> getAllTenantsWithCampusesCached(Pageable pageable) {
        log.info("🔴 CACHE MISS - Fetching tenants with campuses from database");
        
        Page<PublicTenantSearch> tenantsPage = publicTenantSearchRepository.findAllPublicTenants(pageable);
        
        if (tenantsPage.isEmpty()) {
            log.info("No public tenants found");
            return CacheablePage.of(new PageImpl<>(List.of(), pageable, 0));
        }

        log.debug("Found {} tenants to process", tenantsPage.getContent().size());

        List<TenantWithCampusesDto> result = new ArrayList<>();
        int totalCampuses = 0;

        for (PublicTenantSearch tenant : tenantsPage.getContent()) {
            try {
                String schemaName = resolveSchemaFromTenantConfigs(tenant.getId());
                
                List<TenantWithCampusesDto.CampusDto> campuses = getCampusesForTenantEnriched(
                    tenant.getId(), 
                    schemaName
                );
                
                TenantWithCampusesDto tenantDto = mapToTenantWithCampusesDto(tenant, campuses);
                result.add(tenantDto);
                
                totalCampuses += campuses.size();
                log.debug("Tenant {} has {} campuses", tenant.getSearchName(), campuses.size());
                
            } catch (SchemaNotFoundException e) {
                log.warn("Schema not found for tenant {}: {}", tenant.getId(), e.getMessage());
            } catch (DataAccessException e) {
                log.error("Error querying campuses for tenant {}: {}", tenant.getId(), e.getMessage());
            }
        }

        log.info("Retrieved {} tenants with {} total campuses - SAVED TO CACHE", result.size(), totalCampuses);

        Page<TenantWithCampusesDto> page = new PageImpl<>(result, pageable, tenantsPage.getTotalElements());
        return CacheablePage.of(page);
    }

    private String resolveSchemaFromTenantConfigs(UUID tenantId) {
        log.debug("Resolving schema name for tenant {}", tenantId);
        
        String sql = "SELECT schema_name FROM public.tenant_configs " +
                    "WHERE tenant_id = ? AND is_active = true";
        
        try {
            String schema = jdbcTemplate.query(sql, rs -> rs.next() ? rs.getString(1) : null, tenantId);
            
            if (schema == null) {
                throw new SchemaNotFoundException("Schema not found for tenantId=" + tenantId);
            }
            
            return SchemaUtils.requireSafeSchema(schema);
            
        } catch (DataAccessException ex) {
            log.error("Failed to resolve schema for tenant {}: {}", tenantId, ex.getMessage());
            throw new SchemaNotFoundException("Failed to resolve schema for tenantId=" + tenantId, ex);
        }
    }

    /**
     * Retrieves campuses for a tenant WITH their branches and enriched data.
     * This includes aggregated facilities, locations, contact info, etc.
     *
     * @param tenantId the tenant identifier
     * @param schemaName the schema where data is stored
     * @return list of enriched campus DTOs
     */
    private List<TenantWithCampusesDto.CampusDto> getCampusesForTenantEnriched(
            UUID tenantId, 
            String schemaName) {
        
        log.debug("Fetching ENRICHED campuses for tenant {} from schema '{}'", tenantId, schemaName);

        String safeSchema = SchemaUtils.requireSafeSchema(schemaName);

        String sql = """
            SELECT 
                id, code, name, legal_name, address, max_students,
                branch_count, foundation_year, gender, languages,
                calendar_type, religion, description, mission, vision, logo_url,
                is_active
            FROM %s.campus
            WHERE is_active = true
            ORDER BY name ASC
        """.formatted(safeSchema);

        try {
            List<TenantWithCampusesDto.CampusDto> campuses = jdbcTemplate.query(
                sql, 
                (rs, rowNum) -> {
                    UUID campusId = toUuid(rs, "id");
                    
                    List<TenantWithCampusesDto.BranchDto> branches = getBranchesForCampus(
                        campusId, 
                        schemaName
                    );
                    
                    TenantWithCampusesDto.FacilitiesDto facilities = aggregateFacilities(branches);
                    List<TenantWithCampusesDto.LocationDto> locations = extractUniqueLocations(branches);
                    String featuredPhotoUrl = findFeaturedPhoto(branches);
                    
                    TenantWithCampusesDto.ContactInfoDto contactInfo = getContactInfo(tenantId);
                    
                    List<String> languages = extractLanguages(rs);
                    
                    return mapCampusRowEnriched(
                        rs, 
                        branches, 
                        contactInfo, 
                        featuredPhotoUrl, 
                        facilities, 
                        locations,
                        languages
                    );
                }
            );
            
            log.debug("Found {} active ENRICHED campuses in schema '{}'", campuses.size(), safeSchema);
            return campuses;
            
        } catch (DataAccessException ex) {
            log.error("Failed to query ENRICHED campuses from schema '{}': {}", safeSchema, ex.getMessage());
            throw new SchemaNotFoundException("Failed to access schema: " + schemaName, ex);
        }
    }

    /**
     * Maps a ResultSet row to an enriched CampusDto with all nested data.
     *
     * @param rs the result set
     * @param branches list of branches
     * @param contactInfo contact information
     * @param featuredPhotoUrl featured photo URL
     * @param facilities aggregated facilities
     * @param locations unique locations
     * @param languages list of languages
     * @return enriched CampusDto
     * @throws SQLException if database access fails
     */
    private TenantWithCampusesDto.CampusDto mapCampusRowEnriched(
            ResultSet rs,
            List<TenantWithCampusesDto.BranchDto> branches,
            TenantWithCampusesDto.ContactInfoDto contactInfo,
            String featuredPhotoUrl,
            TenantWithCampusesDto.FacilitiesDto facilities,
            List<TenantWithCampusesDto.LocationDto> locations,
            List<String> languages) throws SQLException {
        
        return new TenantWithCampusesDto.CampusDto(
            toUuid(rs, "id"),
            rs.getString("code"),
            rs.getString("name"),
            rs.getString("legal_name"),
            rs.getString("address"),
            getNullableInteger(rs, "max_students"),
            getNullableInteger(rs, "branch_count"),
            getNullableInteger(rs, "foundation_year"),
            rs.getString("gender"),
            languages,
            rs.getString("calendar_type"),
            rs.getString("religion"),
            rs.getString("description"),
            rs.getString("mission"),
            rs.getString("vision"),
            rs.getString("logo_url"),
            contactInfo,
            featuredPhotoUrl,
            facilities,
            branches,
            locations,
            getBoolean(rs, "is_active")
        );
    }

    /**
     * Retrieves all active branches for a specific campus.
     *
     * @param campusId the campus identifier
     * @param schemaName the schema where branches are stored
     * @return list of branch DTOs
     */
    private List<TenantWithCampusesDto.BranchDto> getBranchesForCampus(UUID campusId, String schemaName) {
        log.debug("Fetching branches for campus {} from schema '{}'", campusId, schemaName);

        String safeSchema = SchemaUtils.requireSafeSchema(schemaName);

        String sql = """
            SELECT 
                id, name, street_type, street_name, number_primary,
                complement_primary, number_secondary, complement_secondary,
                department, city, neighborhood, photos,
                has_green_zones, has_laboratory, has_sports_zones,
                is_active
            FROM %s.campus_branch
            WHERE campus_id = ? AND is_active = true
            ORDER BY name ASC
        """.formatted(safeSchema);

        try {
            List<TenantWithCampusesDto.BranchDto> branches = jdbcTemplate.query(
                sql, 
                this::mapBranchRow, 
                campusId
            );
            
            log.debug("Found {} active branches for campus {} in schema '{}'", 
                branches.size(), campusId, safeSchema);
            return branches;
            
        } catch (DataAccessException ex) {
            log.error("Failed to query branches for campus {} from schema '{}': {}", 
                campusId, safeSchema, ex.getMessage());
            return List.of(); // Return empty list on error instead of throwing
        }
    }

    /**
     * Maps a ResultSet row to a BranchDto with structured address and facilities.
     *
     * @param rs the result set
     * @param rowNum the row number
     * @return mapped BranchDto
     * @throws SQLException if database access fails
     */
    private TenantWithCampusesDto.BranchDto mapBranchRow(ResultSet rs, int rowNum) throws SQLException {
        List<String> photos = extractPhotosFromJsonb(rs, "photos");
        
        TenantWithCampusesDto.AddressDto address = buildAddressDto(rs);
        
        TenantWithCampusesDto.FacilitiesDto facilities = new TenantWithCampusesDto.FacilitiesDto(
            getBoolean(rs, "has_green_zones"),
            getBoolean(rs, "has_laboratory"),
            getBoolean(rs, "has_sports_zones")
        );
        
        return new TenantWithCampusesDto.BranchDto(
            toUuid(rs, "id"),
            rs.getString("name"),
            address,
            photos,
            facilities,
            getBoolean(rs, "is_active")
        );
    }

    /**
     * Builds an AddressDto from ResultSet with full address formatting.
     *
     * @param rs the result set containing address fields
     * @return structured AddressDto with formatted full address
     * @throws SQLException if database access fails
     */
    private TenantWithCampusesDto.AddressDto buildAddressDto(ResultSet rs) throws SQLException {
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
            streetType, streetName, numberPrimary, complementPrimary,
            numberSecondary, complementSecondary, neighborhood, city, department
        );
        
        return new TenantWithCampusesDto.AddressDto(
            streetType,
            streetName,
            numberPrimary,
            complementPrimary,
            numberSecondary,
            complementSecondary,
            neighborhood,
            city,
            department,
            fullAddress
        );
    }

    /**
     * Builds a formatted full address string from individual components.
     * Format: "Calle 72 #10A-45 Piso 3, Chapinero, Bogotá, Cundinamarca"
     *
     * @param streetType type of street (Calle, Carrera, etc.)
     * @param streetName name of the street
     * @param numberPrimary primary address number
     * @param complementPrimary primary complement
     * @param numberSecondary secondary address number
     * @param complementSecondary secondary complement
     * @param neighborhood neighborhood name
     * @param city city name
     * @param department department/state name
     * @return formatted full address string
     */
    private String buildFullAddress(
            String streetType, String streetName,
            String numberPrimary, String complementPrimary,
            String numberSecondary, String complementSecondary,
            String neighborhood, String city, String department) {
        
        StringBuilder address = new StringBuilder();
        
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
     * Aggregates facilities from all branches using OR logic.
     * If ANY branch has a facility, it's considered available.
     *
     * @param branches list of branches
     * @return aggregated facilities DTO
     */
    private TenantWithCampusesDto.FacilitiesDto aggregateFacilities(
            List<TenantWithCampusesDto.BranchDto> branches) {
        
        if (branches == null || branches.isEmpty()) {
            return new TenantWithCampusesDto.FacilitiesDto(false, false, false);
        }
        
        boolean hasGreenZones = branches.stream()
            .map(TenantWithCampusesDto.BranchDto::facilities)
            .filter(f -> f != null)
            .map(TenantWithCampusesDto.FacilitiesDto::hasGreenZones)
            .filter(Boolean.TRUE::equals)
            .findAny()
            .orElse(false);
        
        boolean hasLaboratory = branches.stream()
            .map(TenantWithCampusesDto.BranchDto::facilities)
            .filter(f -> f != null)
            .map(TenantWithCampusesDto.FacilitiesDto::hasLaboratory)
            .filter(Boolean.TRUE::equals)
            .findAny()
            .orElse(false);
        
        boolean hasSportsZones = branches.stream()
            .map(TenantWithCampusesDto.BranchDto::facilities)
            .filter(f -> f != null)
            .map(TenantWithCampusesDto.FacilitiesDto::hasSportsZones)
            .filter(Boolean.TRUE::equals)
            .findAny()
            .orElse(false);
        
        return new TenantWithCampusesDto.FacilitiesDto(
            hasGreenZones, 
            hasLaboratory, 
            hasSportsZones
        );
    }

    /**
     * Extracts unique locations (city, department, neighborhood) from branches.
     *
     * @param branches list of branches
     * @return list of unique locations
     */
    private List<TenantWithCampusesDto.LocationDto> extractUniqueLocations(
            List<TenantWithCampusesDto.BranchDto> branches) {
        
        if (branches == null || branches.isEmpty()) {
            return List.of();
        }
        
        return branches.stream()
            .map(TenantWithCampusesDto.BranchDto::address)
            .filter(addr -> addr != null)
            .map(addr -> new TenantWithCampusesDto.LocationDto(
                addr.city(),
                addr.department(),
                addr.neighborhood()
            ))
            .distinct()
            .toList();
    }

    /**
     * Finds the first available photo URL from any branch.
     *
     * @param branches list of branches
     * @return first photo URL found, or null if none available
     */
    private String findFeaturedPhoto(List<TenantWithCampusesDto.BranchDto> branches) {
        if (branches == null || branches.isEmpty()) {
            return null;
        }
        
        return branches.stream()
            .map(TenantWithCampusesDto.BranchDto::photos)
            .filter(photos -> photos != null && !photos.isEmpty())
            .flatMap(List::stream)
            .filter(photo -> photo != null && !photo.isBlank())
            .findFirst()
            .orElse(null);
    }

    /**
     * Retrieves contact information for a tenant from tenant_configs.
     * Falls back to null values if not available.
     *
     * @param tenantId the tenant identifier
     * @return contact info DTO
     */
    private TenantWithCampusesDto.ContactInfoDto getContactInfo(UUID tenantId) {
        String sql = """
            SELECT contact_phone, contact_email, website_url
            FROM public.tenant_configs
            WHERE tenant_id = ? AND is_active = true
        """;
        
        try {
            return jdbcTemplate.query(sql, rs -> {
                if (rs.next()) {
                    return new TenantWithCampusesDto.ContactInfoDto(
                        rs.getString("contact_phone"),
                        rs.getString("contact_email"),
                        rs.getString("website_url")
                    );
                }
                return new TenantWithCampusesDto.ContactInfoDto(null, null, null);
            }, tenantId);
        } catch (DataAccessException ex) {
            log.debug("Could not retrieve contact info for tenant {}: {}", tenantId, ex.getMessage());
            return new TenantWithCampusesDto.ContactInfoDto(null, null, null);
        }
    }

    private TenantWithCampusesDto mapToTenantWithCampusesDto(
            PublicTenantSearch tenant, 
            List<TenantWithCampusesDto.CampusDto> campuses) {
        
        return new TenantWithCampusesDto(
            tenant.getId(),
            tenant.getSearchName(),
            tenant.getSubdomain(),
            tenant.getLogoUrl(),
            tenant.getCity(),
            tenant.getDepartment(),
            tenant.getPublicDescription(),
            tenant.getIsActive(),
            campuses
        );
    }

    private UUID toUuid(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) return null;
        if (obj instanceof UUID uuid) return uuid;
        return UUID.fromString(obj.toString());
    }

    private Integer getNullableInteger(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        if (obj == null) return null;
        return rs.getInt(columnName);
    }

    /**
     * Extracts photos from a JSONB array column.
     *
     * @param rs the result set
     * @param columnName name of the JSONB column
     * @return list of photo URLs
     * @throws SQLException if database access fails
     */
    private List<String> extractPhotosFromJsonb(ResultSet rs, String columnName) throws SQLException {
        try {
            String photosJson = rs.getString(columnName);
            if (photosJson == null || photosJson.isBlank() || "[]".equals(photosJson)) {
                return List.of();
            }
            

            photosJson = photosJson.replaceAll("[\\[\\]\"]", "");
            if (photosJson.isBlank()) {
                return List.of();
            }
            
            String[] urls = photosJson.split(",");
            List<String> result = new ArrayList<>();
            for (String url : urls) {
                String trimmed = url.trim();
                if (!trimmed.isBlank()) {
                    result.add(trimmed);
                }
            }
            return result;
            
        } catch (Exception e) {
            log.debug("Could not extract photos from JSONB: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Extracts languages array from ResultSet.
     *
     * @param rs the result set
     * @return list of language strings
     */
    private List<String> extractLanguages(ResultSet rs) {
        try {
            java.sql.Array languagesArray = rs.getArray("languages");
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
            log.debug("Could not extract languages array: {}", e.getMessage());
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
}