package com.nexuscore.publiccontent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.nexuscore.publiccontent.model.SystemConfiguration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing SystemConfiguration entities in public schema.
 * 
 * Handles both public and private system configurations.
 * Public configurations (is_public=true) are exposed via public APIs.
 * Provides comprehensive query methods for configuration management and public
 * endpoints.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration, UUID>,
              JpaSpecificationExecutor<SystemConfiguration> {

       /*
        * PUBLIC CONFIGURATION QUERIES
        */

       /**
        * Find all public and active configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findAllPublicConfigurations();

       /**
        * Find public configurations with pagination
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       Page<SystemConfiguration> findAllPublicConfigurations(Pageable pageable);

       /**
        * Find public configurations as key-value map
        */
       @Query("SELECT new map(sc.configKey as key, sc.configValue as value) " +
                     "FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true")
       List<Map<String, Object>> findPublicConfigurationsAsMap();

       /**
        * Find public configurations by type
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "AND sc.configType = :configType " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicConfigurationsByType(@Param("configType") String configType);

       /**
        * Check if a configuration is public
        */
       @Query("SELECT sc.isPublic FROM SystemConfiguration sc " +
                     "WHERE sc.configKey = :configKey AND sc.isActive = true")
       Optional<Boolean> isConfigurationPublic(@Param("configKey") String configKey);

       /*
        * CONFIGURATION KEY QUERIES
        */

       /**
        * Find configuration by key (public endpoint)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey = :configKey AND sc.isPublic = true AND sc.isActive = true")
       Optional<SystemConfiguration> findPublicConfigurationByKey(@Param("configKey") String configKey);

       /**
        * Find configuration by key (admin access - any visibility)
        */
       Optional<SystemConfiguration> findByConfigKeyAndIsActive(String configKey, Boolean isActive);

       /**
        * Find configuration value by key (public)
        */
       @Query("SELECT sc.configValue FROM SystemConfiguration sc " +
                     "WHERE sc.configKey = :configKey AND sc.isPublic = true AND sc.isActive = true")
       Optional<String> findPublicConfigurationValue(@Param("configKey") String configKey);

       /**
        * Find multiple configurations by keys (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey IN :configKeys AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicConfigurationsByKeys(@Param("configKeys") List<String> configKeys);

       /**
        * Find configurations with key pattern (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE :keyPattern AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicConfigurationsByKeyPattern(@Param("keyPattern") String keyPattern);

       /**
        * Check if configuration key exists
        */
       boolean existsByConfigKey(String configKey);

       /**
        * Check if public configuration key exists
        */
       @Query("SELECT COUNT(sc) > 0 FROM SystemConfiguration sc " +
                     "WHERE sc.configKey = :configKey AND sc.isPublic = true AND sc.isActive = true")
       boolean existsPublicConfigurationByKey(@Param("configKey") String configKey);

       /*
        * CONFIGURATION TYPE QUERIES
        */

       /**
        * Find configurations by type (all)
        */
       List<SystemConfiguration> findByConfigTypeAndIsActive(String configType, Boolean isActive);

       /**
        * Find string configurations (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configType = 'string' AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicStringConfigurations();

       /**
        * Find boolean configurations (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configType = 'boolean' AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicBooleanConfigurations();

       /**
        * Find integer configurations (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configType = 'integer' AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicIntegerConfigurations();

       /**
        * Find JSON configurations (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configType = 'json' AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicJsonConfigurations();

       /**
        * Find URL configurations (public)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configType = 'url' AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicUrlConfigurations();

       /**
        * Get distinct configuration types
        */
       @Query("SELECT DISTINCT sc.configType FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = true ORDER BY sc.configType ASC")
       List<String> findDistinctConfigTypes();

       /**
        * Get distinct public configuration types
        */
       @Query("SELECT DISTINCT sc.configType FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true ORDER BY sc.configType ASC")
       List<String> findDistinctPublicConfigTypes();

       /*
        * SPECIALIZED ENDPOINT QUERIES
        */

       /**
        * Find system information configurations (for /api/public/system-info)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'system.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findSystemInfoConfigurations();

       /**
        * Find contact information configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'contact.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findContactConfigurations();

       /**
        * Find URL configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'urls.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findUrlConfigurations();

       /**
        * Find organization configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'organization.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findOrganizationConfigurations();

       /**
        * Find technical configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'technical.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findTechnicalConfigurations();

       /**
        * Find feature flags
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'features.%' " +
                     "AND sc.configType = 'boolean' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findFeatureFlags();

       /**
        * Find rate limit configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.configKey LIKE 'rate_limits.%' " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findRateLimitConfigurations();

       /*
        * QUERIES WITH DEFAULT VALUES
        */

       /**
        * Find configuration value with default fallback
        */
       @Query("SELECT COALESCE(sc.configValue, :defaultValue) " +
                     "FROM SystemConfiguration sc " +
                     "WHERE sc.configKey = :configKey AND sc.isPublic = true AND sc.isActive = true")
       Optional<String> findConfigurationValueWithDefault(
                     @Param("configKey") String configKey,
                     @Param("defaultValue") String defaultValue);

       /**
        * Find configurations with non-null values only
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "AND sc.configValue IS NOT NULL " +
                     "AND TRIM(sc.configValue) <> '' " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicConfigurationsWithValues();

       /**
        * Find configurations missing values (null or empty)
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = true " +
                     "AND (sc.configValue IS NULL OR TRIM(sc.configValue) = '') " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findConfigurationsMissingValues();

       /**
        * Find configurations by value pattern
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "AND sc.configValue LIKE :valuePattern " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findPublicConfigurationsByValuePattern(@Param("valuePattern") String valuePattern);

       /*
        * UPDATE OPERATIONS
        */

       /**
        * Update configuration value
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.configValue = :value, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey = :configKey")
       int updateConfigurationValue(@Param("configKey") String configKey, @Param("value") String value);

       /**
        * Update configuration visibility (public/private)
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.isPublic = :isPublic, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey = :configKey")
       int updateConfigurationVisibility(@Param("configKey") String configKey, @Param("isPublic") Boolean isPublic);

       /**
        * Update configuration type
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.configType = :configType, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey = :configKey")
       int updateConfigurationType(@Param("configKey") String configKey, @Param("configType") String configType);

       /**
        * Activate/deactivate configuration
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.isActive = :isActive, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey = :configKey")
       int updateConfigurationStatus(@Param("configKey") String configKey, @Param("isActive") Boolean isActive);

       /**
        * Bulk update configurations visibility
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.isPublic = :isPublic, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey IN :configKeys")
       int updateConfigurationsVisibility(@Param("configKeys") List<String> configKeys,
                     @Param("isPublic") Boolean isPublic);

       /**
        * Clear configuration value (set to null)
        */
       @Modifying
       @Transactional
       @Query("UPDATE SystemConfiguration sc SET sc.configValue = NULL, sc.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE sc.configKey = :configKey")
       int clearConfigurationValue(@Param("configKey") String configKey);

       /*
        * SEARCH QUERIES
        */

       /**
        * Search configurations by key
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE LOWER(sc.configKey) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       Page<SystemConfiguration> searchConfigurationsByKey(@Param("query") String query, Pageable pageable);

       /**
        * Search public configurations by key
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE LOWER(sc.configKey) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "AND sc.isPublic = true AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       Page<SystemConfiguration> searchPublicConfigurationsByKey(@Param("query") String query, Pageable pageable);

       /**
        * Search configurations by description
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE LOWER(sc.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       Page<SystemConfiguration> searchConfigurationsByDescription(@Param("query") String query, Pageable pageable);

       /**
        * Full text search in key, value, and description
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE (LOWER(sc.configKey) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "       OR LOWER(sc.configValue) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "       OR LOWER(sc.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "AND sc.isActive = true " +
                     "ORDER BY " +
                     "  CASE WHEN LOWER(sc.configKey) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 " +
                     "       WHEN LOWER(sc.configValue) LIKE LOWER(CONCAT('%', :query, '%')) THEN 2 " +
                     "       ELSE 3 END, " +
                     "  sc.configKey ASC")
       Page<SystemConfiguration> fullTextSearchConfigurations(@Param("query") String query, Pageable pageable);

       /*
        * STATISTICS QUERIES
        */

       /**
        * Count total configurations
        */
       Long countByIsActive(Boolean isActive);

       /**
        * Count public configurations
        */
       @Query("SELECT COUNT(sc) FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true")
       Long countPublicConfigurations();

       /**
        * Count configurations by type
        */
       Long countByConfigTypeAndIsActive(String configType, Boolean isActive);

       /**
        * Count public configurations by type
        */
       @Query("SELECT COUNT(sc) FROM SystemConfiguration sc " +
                     "WHERE sc.configType = :configType AND sc.isPublic = true AND sc.isActive = true")
       Long countPublicConfigurationsByType(@Param("configType") String configType);

       /**
        * Get configuration type statistics
        */
       @Query("SELECT sc.configType, COUNT(sc) " +
                     "FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = true " +
                     "GROUP BY sc.configType " +
                     "ORDER BY COUNT(sc) DESC")
       List<Object[]> getConfigurationTypeStatistics();

       /**
        * Get public configuration type statistics
        */
       @Query("SELECT sc.configType, COUNT(sc) " +
                     "FROM SystemConfiguration sc " +
                     "WHERE sc.isPublic = true AND sc.isActive = true " +
                     "GROUP BY sc.configType " +
                     "ORDER BY COUNT(sc) DESC")
       List<Object[]> getPublicConfigurationTypeStatistics();

       /**
        * Count configurations with missing values
        */
       @Query("SELECT COUNT(sc) FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = true " +
                     "AND (sc.configValue IS NULL OR TRIM(sc.configValue) = '')")
       Long countConfigurationsMissingValues();

       /**
        * Count public vs private configurations
        */
       @Query("SELECT sc.isPublic, COUNT(sc) " +
                     "FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = true " +
                     "GROUP BY sc.isPublic")
       List<Object[]> getPublicPrivateDistribution();

       /*
        * ADMIN QUERIES
        */

       /**
        * Find all configurations for admin (including private)
        */
       @Query("SELECT sc FROM SystemConfiguration sc ORDER BY sc.configKey ASC")
       Page<SystemConfiguration> findAllForAdmin(Pageable pageable);

       /**
        * Find configurations by visibility status
        */
       Page<SystemConfiguration> findByIsPublicAndIsActive(Boolean isPublic, Boolean isActive, Pageable pageable);

       /**
        * Find inactive configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.isActive = false " +
                     "ORDER BY sc.updatedAt DESC")
       Page<SystemConfiguration> findInactiveConfigurations(Pageable pageable);

       /**
        * Find recently updated configurations
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE sc.updatedAt >= :sinceDate " +
                     "ORDER BY sc.updatedAt DESC")
       List<SystemConfiguration> findRecentlyUpdatedConfigurations(@Param("sinceDate") LocalDateTime sinceDate);

       /**
        * Find configurations without description
        */
       @Query("SELECT sc FROM SystemConfiguration sc " +
                     "WHERE (sc.description IS NULL OR TRIM(sc.description) = '') " +
                     "AND sc.isActive = true " +
                     "ORDER BY sc.configKey ASC")
       List<SystemConfiguration> findConfigurationsWithoutDescription();

       /**
        * Find duplicate configuration keys (should not happen with unique constraint)
        */
       @Query("SELECT sc.configKey, COUNT(sc) " +
                     "FROM SystemConfiguration sc " +
                     "GROUP BY sc.configKey " +
                     "HAVING COUNT(sc) > 1")
       List<Object[]> findDuplicateConfigurationKeys();

       /*
        * NATIVE QUERIES FOR SPECIAL CASES
        */

       /**
        * Get configurations as JSON object (for bulk export)
        */
       @Query(value = "SELECT json_object_agg(config_key, config_value) " +
                     "FROM public.system_configurations " +
                     "WHERE is_public = true AND is_active = true " +
                     "AND config_value IS NOT NULL", nativeQuery = true)
       String getPublicConfigurationsAsJson();

       /**
        * Get configuration hierarchy (key patterns)
        */
       @Query(value = "SELECT " +
                     "substring(config_key from '^[^.]+') as prefix, " +
                     "COUNT(*) as count " +
                     "FROM public.system_configurations " +
                     "WHERE is_public = true AND is_active = true " +
                     "GROUP BY substring(config_key from '^[^.]+') " +
                     "ORDER BY count DESC", nativeQuery = true)
       List<Object[]> getConfigurationHierarchy();

       /**
        * Full-text search using PostgreSQL features
        */
       @Query(value = "SELECT * FROM public.system_configurations sc " +
                     "WHERE sc.is_active = true " +
                     "AND (to_tsvector('english', sc.config_key || ' ' || COALESCE(sc.description, '') || ' ' || COALESCE(sc.config_value, '')) "
                     +
                     "     @@ plainto_tsquery('english', :query)) " +
                     "ORDER BY ts_rank(to_tsvector('english', sc.config_key || ' ' || COALESCE(sc.description, '')), plainto_tsquery('english', :query)) DESC", nativeQuery = true)
       List<SystemConfiguration> fullTextSearchNative(@Param("query") String query, Pageable pageable);

       /**
        * Get configuration usage analytics
        */
       @Query(value = "SELECT " +
                     "config_type, " +
                     "is_public, " +
                     "COUNT(*) as total, " +
                     "COUNT(CASE WHEN config_value IS NOT NULL AND config_value <> '' THEN 1 END) as with_values, " +
                     "COUNT(CASE WHEN config_value IS NULL OR config_value = '' THEN 1 END) as without_values " +
                     "FROM public.system_configurations " +
                     "WHERE is_active = true " +
                     "GROUP BY config_type, is_public " +
                     "ORDER BY config_type, is_public", nativeQuery = true)
       List<Object[]> getConfigurationAnalytics();

       /**
        * Spring Data derived query methods
        */
       List<SystemConfiguration> findByIsPublicTrueAndIsActiveTrueOrderByConfigKeyAsc();

       List<SystemConfiguration> findByConfigTypeAndIsPublicTrueAndIsActiveTrueOrderByConfigKeyAsc(String configType);

       List<SystemConfiguration> findByConfigKeyStartingWithAndIsPublicTrueAndIsActiveTrueOrderByConfigKeyAsc(
                     String prefix);

       List<SystemConfiguration> findByConfigKeyContainingAndIsPublicTrueAndIsActiveTrueOrderByConfigKeyAsc(
                     String substring);

       boolean existsByConfigKeyAndIsActiveTrue(String configKey);

       boolean existsByConfigKeyAndIsPublicTrueAndIsActiveTrue(String configKey);

       List<SystemConfiguration> findByConfigValueAndIsActiveTrueOrderByConfigKeyAsc(String configValue);

       List<SystemConfiguration> findByConfigValueIsNullAndIsActiveTrueOrderByConfigKeyAsc();

       List<SystemConfiguration> findByConfigValueIsNotNullAndIsActiveTrueOrderByConfigKeyAsc();

       List<SystemConfiguration> findByConfigTypeInAndIsPublicTrueAndIsActiveTrueOrderByConfigKeyAsc(
                     List<String> configTypes);

       List<SystemConfiguration> findByCreatedAtAfterAndIsActiveTrueOrderByCreatedAtDesc(LocalDateTime afterDate);

       List<SystemConfiguration> findByUpdatedAtAfterAndIsActiveTrueOrderByUpdatedAtDesc(LocalDateTime afterDate);

       List<SystemConfiguration> findTop10ByIsPublicTrueAndIsActiveTrueOrderByUpdatedAtDesc();

       List<SystemConfiguration> findFirst20ByConfigKeyStartingWithAndIsActiveTrueOrderByConfigKeyAsc(String prefix);

       long countByConfigKeyStartingWithAndIsActiveTrue(String prefix);

       long countByConfigTypeAndIsPublicTrueAndIsActiveTrue(String configType);

       long countByIsPublicTrueAndIsActiveTrueAndConfigValueIsNotNull();
}
