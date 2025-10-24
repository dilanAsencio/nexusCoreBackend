package com.nexuscore.publiccontent.service;

import com.nexuscore.common.dto.CacheablePage;
import com.nexuscore.publiccontent.dto.TenantWithBranchesDto;
import com.nexuscore.publiccontent.dto.response.PublicBranchDto;
import com.nexuscore.publiccontent.model.PublicTenantSearch;
import com.nexuscore.publiccontent.repository.PublicTenantSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dedicated caching service for public content operations.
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
public class PublicContentCacheService {

    private final PublicTenantSearchRepository tenantSearchRepository;
    private final TenantBranchService tenantBranchService;

    /**
     * Get all public tenants with their branches - CACHED VERSION.
     * <p>
     * Returns CacheablePage for proper Redis serialization.
     * Cached for 5 minutes.
     * </p>
     *
     * @param page Page number (0-based)
     * @param size Page size
     * @param sort Sort specification
     * @return CacheablePage with tenants and their branches
     */
    @Cacheable(
        value = "tenants-with-branches", 
        key = "'page:' + #page + ':size:' + #size + ':sort:' + #sort",
        unless = "#result == null || #result.content.isEmpty()"
    )
    public CacheablePage<TenantWithBranchesDto> getTenantsWithBranchesCached(
            int page, int size, String sort) {
        
        log.info("🔴 CACHE MISS - Fetching tenants with branches from database - page: {}, size: {}, sort: {}", 
                 page, size, sort);

        Sort sortObj = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicTenantSearch> tenantsPage = tenantSearchRepository.findAllPublicTenants(pageable);

        log.info("Found {} tenants for page {}", tenantsPage.getTotalElements(), page);

        List<TenantWithBranchesDto> tenantsWithBranches = tenantsPage.getContent().stream()
                .map(tenant -> {
                    List<PublicBranchDto> publicBranches;

                    try {
                        publicBranches = tenantBranchService.listBranches(tenant.getId());
                    } catch (Exception e) {
                        log.warn("Could not load branches for tenant {}: {}", tenant.getId(), e.getMessage());
                        publicBranches = List.of();
                    }

                    List<TenantWithBranchesDto.BranchDto> branches = publicBranches.stream()
                            .map(branch -> {
                                TenantWithBranchesDto.BranchDto.CampusBasicInfoDto campusInfoDto = null;
                                if (branch.getCampusInfo() != null) {
                                    PublicBranchDto.CampusBasicInfo campusInfo = branch.getCampusInfo();
                                    campusInfoDto = new TenantWithBranchesDto.BranchDto.CampusBasicInfoDto(
                                        campusInfo.getId(),
                                        campusInfo.getCode(),
                                        campusInfo.getName(),
                                        campusInfo.getLegalName(),
                                        campusInfo.getDescription(),
                                        campusInfo.getLogoUrl(),
                                        campusInfo.getFoundationYear(),
                                        campusInfo.getGender(),
                                        campusInfo.getLanguages(),
                                        campusInfo.getReligion(),
                                        campusInfo.getCalendarType(),
                                        campusInfo.getMaxStudents(),
                                        campusInfo.getBranchCount()
                                    );
                                }
                                
                                TenantWithBranchesDto.AddressDto addressDto = null;
                                if (branch.getAddressInfo() != null) {
                                    PublicBranchDto.AddressInfo addr = branch.getAddressInfo();
                                    addressDto = new TenantWithBranchesDto.AddressDto(
                                        addr.getStreetType(),
                                        addr.getStreetName(),
                                        addr.getNumberPrimary(),
                                        addr.getComplementPrimary(),
                                        addr.getNumberSecondary(),
                                        addr.getComplementSecondary(),
                                        addr.getNeighborhood(),
                                        addr.getCity(),
                                        addr.getDepartment(),
                                        addr.getFullAddress()
                                    );
                                }
                                
                                TenantWithBranchesDto.FacilitiesDto facilitiesDto = null;
                                if (branch.getFacilities() != null) {
                                    PublicBranchDto.FacilitiesInfo facilities = branch.getFacilities();
                                    facilitiesDto = new TenantWithBranchesDto.FacilitiesDto(
                                        facilities.getHasGreenZones(),
                                        facilities.getHasLaboratory(),
                                        facilities.getHasSportsZones()
                                    );
                                }
                                
                                return new TenantWithBranchesDto.BranchDto(
                                    branch.getId(),
                                    branch.getName(),
                                    branch.getIsActive(),
                                    addressDto,
                                    branch.getPhotos(),
                                    facilitiesDto,
                                    branch.getCampusId(),
                                    branch.getHasAcademicLevels(),
                                    branch.getHasAcademicGrades(),
                                    branch.getAcademicLevelCount(),
                                    branch.getAcademicGradeCount(),
                                    campusInfoDto
                                );
                            })
                            .toList();

                    return new TenantWithBranchesDto(
                            tenant.getId(),
                            tenant.getName(),
                            tenant.getSubdomain(),
                            tenant.getLogoUrl(),
                            tenant.getCity(),
                            tenant.getDepartment(),
                            tenant.getPublicDescription(),
                            tenant.getIsActive(),
                            branches);
                })
                .toList();

        log.info("Mapped {} tenants with their branches - SAVED TO CACHE", tenantsWithBranches.size());

        Page<TenantWithBranchesDto> resultPage = new PageImpl<>(
            tenantsWithBranches, 
            pageable, 
            tenantsPage.getTotalElements()
        );
        
        return CacheablePage.of(resultPage);
    }

    /**
     * Parse sort string to Sort object.
     */
    private Sort parseSort(String sort) {
        if (sort == null || sort.trim().isEmpty()) {
            return Sort.by(Sort.Direction.ASC, "name");
        }

        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = Sort.Direction.ASC;

        if (parts.length > 1) {
            String dirStr = parts[1].trim().toUpperCase();
            if ("DESC".equals(dirStr)) {
                direction = Sort.Direction.DESC;
            }
        }

        log.debug("Parsed sort: property={}, direction={}", property, direction);
        return Sort.by(direction, property);
    }
}

