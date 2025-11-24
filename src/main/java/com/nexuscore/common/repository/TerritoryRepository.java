package com.nexuscore.common.repository;

import com.nexuscore.common.model.Territory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Territory entity.
 * Provides access to geographic territories stored in public schema.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-15
 */
@Repository
public interface TerritoryRepository extends JpaRepository<Territory, UUID> {

    /**
     * Finds all active territories by country code, ordered by name
     */
    List<Territory> findByCountryCodeAndIsActiveTrueOrderByTerritoryName(String countryCode);

    /**
     * Finds a territory by territory code and verifies it's active
     */
    Optional<Territory> findByTerritoryCodeAndIsActiveTrue(String territoryCode);

    /**
     * Finds a territory by country code and territory code
     */
    Optional<Territory> findByCountryCodeAndTerritoryCode(String countryCode, String territoryCode);

    /**
     * Finds a territory by country code and territory code, and verifies it's active
     */
    Optional<Territory> findByCountryCodeAndTerritoryCodeAndIsActiveTrue(
            String countryCode, String territoryCode);

    /**
     * Finds all active territories, ordered by country code and name
     */
    @Query("SELECT t FROM Territory t WHERE t.isActive = true ORDER BY t.countryCode, t.territoryName")
    List<Territory> findAllActiveTerritories();

    /**
     * Checks if a territory exists and is active by territory code
     */
    boolean existsByTerritoryCodeAndIsActiveTrue(String territoryCode);

    /**
     * Finds territories by territory codes (for multiple territory filtering)
     */
    @Query("SELECT t FROM Territory t WHERE t.territoryCode IN :codes AND t.isActive = true ORDER BY t.territoryName")
    List<Territory> findByTerritoryCodesInAndIsActiveTrue(@Param("codes") List<String> codes);

    /**
     * Finds a territory by ID and verifies it's active
     */
    Optional<Territory> findByIdAndIsActiveTrue(UUID id);

    /**
     * Checks if a territory exists and is active by ID
     */
    boolean existsByIdAndIsActiveTrue(UUID id);
}

