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
                
                List<TenantWithCampusesDto.CampusDto> campuses = getCampusesForTenant(tenant.getId(), schemaName);
                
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

    private List<TenantWithCampusesDto.CampusDto> getCampusesForTenant(UUID tenantId, String schemaName) {
        log.debug("Fetching campuses for tenant {} from schema '{}'", tenantId, schemaName);

        String safeSchema = SchemaUtils.requireSafeSchema(schemaName);

        String sql = """
            SELECT 
                id, code, name, legal_name, address, max_students,
                branch_count, foundation_year, gender, languages,
                calendar_type, is_active
            FROM %s.campus
            WHERE is_active = true
            ORDER BY name ASC
        """.formatted(safeSchema);

        try {
            List<TenantWithCampusesDto.CampusDto> campuses = jdbcTemplate.query(sql, this::mapCampusRow);
            log.debug("Found {} active campuses in schema '{}'", campuses.size(), safeSchema);
            return campuses;
            
        } catch (DataAccessException ex) {
            log.error("Failed to query campuses from schema '{}': {}", safeSchema, ex.getMessage());
            throw new SchemaNotFoundException("Failed to access schema: " + schemaName, ex);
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

    private TenantWithCampusesDto.CampusDto mapCampusRow(ResultSet rs, int rowNum) throws SQLException {
        List<String> languages = null;
        try {
            java.sql.Array languagesArray = rs.getArray("languages");
            if (languagesArray != null) {
                Object[] languagesObj = (Object[]) languagesArray.getArray();
                if (languagesObj != null && languagesObj.length > 0) {
                    languages = new ArrayList<>();
                    for (Object lang : languagesObj) {
                        if (lang != null) {
                            languages.add(lang.toString());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Could not extract languages array: {}", e.getMessage());
        }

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
            rs.getObject("is_active") != null ? rs.getBoolean("is_active") : true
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
}