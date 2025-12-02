package com.nexuscore.common.repository;

import com.nexuscore.common.model.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Image entity.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Repository
public interface ImageRepository extends JpaRepository<Image, UUID>, JpaSpecificationExecutor<Image> {

    /**
     * Finds an active image by ID and tenant
     * Also validates that status.deletedAt IS NULL
     */
    @Query("SELECT i FROM Image i WHERE i.id = :id AND i.tenantId = :tenantId AND i.isActive = true " +
           "AND (i.status IS NULL OR i.status.deletedAt IS NULL)")
    Optional<Image> findByIdAndTenantIdAndActive(@Param("id") UUID id, @Param("tenantId") UUID tenantId);

    /**
     * Counts active images by entity ID and category ID.
     */
    @Query("SELECT COUNT(i) FROM Image i WHERE i.entityId = :entityId " +
           "AND i.categoryId = :categoryId AND i.isActive = true " +
           "AND (i.status IS NULL OR i.status.deletedAt IS NULL)")
    int countByEntityIdAndCategoryIdAndIsActive(
        @Param("entityId") UUID entityId,
        @Param("categoryId") UUID categoryId
    );
}

