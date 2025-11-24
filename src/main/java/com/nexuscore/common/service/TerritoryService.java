package com.nexuscore.common.service;

import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.model.Territory;
import com.nexuscore.common.repository.TerritoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing geographic territories.
 * Provides methods to retrieve and validate territories for campus and branch management.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TerritoryService {

    private final TerritoryRepository territoryRepository;

    /**
     * Gets all active territories filtered by country code, ordered by name.
     * 
     * @param countryCode ISO country code (e.g., "CO", "MX")
     * @return List of active territories for the country
     */
    public List<Territory> getTerritoriesByCountryCode(String countryCode) {
        if (!StringUtils.hasText(countryCode)) {
            log.warn("Empty country code provided");
            return List.of();
        }

        log.debug("Fetching territories for country: {}", countryCode);
        List<Territory> territories = territoryRepository
                .findByCountryCodeAndIsActiveTrueOrderByTerritoryName(countryCode.toUpperCase());
        
        log.debug("Found {} active territories for country: {}", territories.size(), countryCode);
        return territories;
    }

    /**
     * Gets all active territories.
     * 
     * @return List of all active territories, ordered by country code and name
     */
    public List<Territory> getAllActiveTerritories() {
        log.debug("Fetching all active territories");
        List<Territory> territories = territoryRepository.findAllActiveTerritories();
        log.debug("Found {} active territories", territories.size());
        return territories;
    }

    /**
     * Validates that a territory exists and is active.
     * Throws BusinessException if territory is invalid or inactive.
     * 
     * @param territoryCode Territory code to validate
     * @throws BusinessException if territory doesn't exist or is inactive
     */
    public void validateTerritoryExistsAndActive(String territoryCode) {
        if (!StringUtils.hasText(territoryCode)) {
            // Territory is optional, so null/empty is valid
            return;
        }

        log.debug("Validating territory code: {}", territoryCode);
        
        boolean exists = territoryRepository.existsByTerritoryCodeAndIsActiveTrue(territoryCode);
        
        if (!exists) {
            log.warn("Territory code '{}' does not exist or is not active", territoryCode);
            throw new BusinessException(
                String.format("Territory code '%s' does not exist or is not active", territoryCode)
            );
        }
        
        log.debug("Territory code '{}' is valid and active", territoryCode);
    }

    /**
     * Finds a territory by its code and verifies it's active.
     * 
     * @param territoryCode Territory code
     * @return Territory if found and active, empty otherwise
     */
    public Territory findActiveTerritoryByCode(String territoryCode) {
        if (!StringUtils.hasText(territoryCode)) {
            return null;
        }

        log.debug("Finding active territory by code: {}", territoryCode);
        return territoryRepository
                .findByTerritoryCodeAndIsActiveTrue(territoryCode)
                .orElse(null);
    }

    /**
     * Finds territories by multiple territory codes (for filtering).
     * 
     * @param territoryCodes List of territory codes
     * @return List of active territories matching the codes
     */
    public List<Territory> findTerritoriesByCodes(List<String> territoryCodes) {
        if (territoryCodes == null || territoryCodes.isEmpty()) {
            return List.of();
        }

        log.debug("Finding territories by codes: {}", territoryCodes);
        List<String> upperCaseCodes = territoryCodes.stream()
                .filter(StringUtils::hasText)
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        if (upperCaseCodes.isEmpty()) {
            return List.of();
        }

        List<Territory> territories = territoryRepository
                .findByTerritoryCodesInAndIsActiveTrue(upperCaseCodes);
        
        log.debug("Found {} territories matching codes", territories.size());
        return territories;
    }

    /**
     * Validates that a territory exists and is active by ID.
     * Also validates that the territory's status is active.
     * Throws BusinessException if territory is invalid, inactive, or has inactive status.
     * 
     * @param territoryId Territory ID to validate
     * @throws BusinessException if territory doesn't exist, is inactive, or has inactive status
     */
    public void validateTerritoryExistsAndActiveById(UUID territoryId) {
        if (territoryId == null) {
            // Territory is optional, so null is valid
            return;
        }

        log.debug("Validating territory ID: {}", territoryId);
        
        Territory territory = territoryRepository.findByIdAndIsActiveTrue(territoryId)
                .orElse(null);
        
        if (territory == null) {
            log.warn("Territory with ID '{}' does not exist or is not active", territoryId);
            throw new BusinessException(
                String.format("Territory with ID '%s' does not exist or is not active", territoryId)
            );
        }

        // Validate that territory's status is active
        if (territory.getStatus() != null && territory.getStatus().getDeletedAt() != null) {
            log.warn("Territory with ID '{}' has inactive status", territoryId);
            throw new BusinessException(
                String.format("Territory with ID '%s' has inactive status", territoryId)
            );
        }
        
        log.debug("Territory ID '{}' is valid and active", territoryId);
    }

    /**
     * Finds an active territory by ID.
     * 
     * @param territoryId Territory ID
     * @return Territory if found and active, null otherwise
     */
    public Territory findActiveTerritoryById(UUID territoryId) {
        if (territoryId == null) {
            return null;
        }

        log.debug("Finding active territory by ID: {}", territoryId);
        return territoryRepository
                .findByIdAndIsActiveTrue(territoryId)
                .orElse(null);
    }
}

