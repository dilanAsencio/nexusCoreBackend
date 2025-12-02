package com.nexuscore.common.repository;

import com.nexuscore.common.model.ImageCategoryDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ImageCategoryDict entity.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Repository
public interface ImageCategoryDictRepository extends JpaRepository<ImageCategoryDict, UUID> {

    /**
     * Finds an image category by its code
     */
    Optional<ImageCategoryDict> findByCode(String code);

    /**
     * Finds all active image categories (is_active = true and not deleted)
     * Also validates that status.deletedAt IS NULL
     */
    @Query("SELECT c FROM ImageCategoryDict c WHERE c.isActive = true AND c.deletedAt IS NULL " +
           "AND (c.status IS NULL OR c.status.deletedAt IS NULL) ORDER BY c.name ASC")
    List<ImageCategoryDict> findAllActive();

    /**
     * Finds an active image category by code
     */
    @Query("SELECT c FROM ImageCategoryDict c WHERE c.code = :code AND c.isActive = true " +
           "AND c.deletedAt IS NULL AND (c.status IS NULL OR c.status.deletedAt IS NULL)")
    Optional<ImageCategoryDict> findByCodeAndActive(@Param("code") String code);

    /**
     * Finds an active image category by ID
     */
    @Query("SELECT c FROM ImageCategoryDict c WHERE c.id = :id AND c.isActive = true " +
           "AND c.deletedAt IS NULL AND (c.status IS NULL OR c.status.deletedAt IS NULL)")
    Optional<ImageCategoryDict> findByIdAndActive(@Param("id") UUID id);

    /**
     * Checks if an image category with the given code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if an image category with the given code exists and is not the specified ID
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}

