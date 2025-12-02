package com.nexuscore.common.repository;

import com.nexuscore.common.model.ImageVersionDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ImageVersionDict entity.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Repository
public interface ImageVersionDictRepository extends JpaRepository<ImageVersionDict, UUID> {

    /**
     * Finds an image version by its code
     */
    Optional<ImageVersionDict> findByCode(String code);

    /**
     * Finds all active image versions (is_active = true and not deleted)
     * Also validates that status.deletedAt IS NULL
     */
    @Query("SELECT v FROM ImageVersionDict v WHERE v.isActive = true AND v.deletedAt IS NULL " +
           "AND (v.status IS NULL OR v.status.deletedAt IS NULL) ORDER BY v.name ASC")
    List<ImageVersionDict> findAllActive();

    /**
     * Finds an active image version by code
     */
    @Query("SELECT v FROM ImageVersionDict v WHERE v.code = :code AND v.isActive = true " +
           "AND v.deletedAt IS NULL AND (v.status IS NULL OR v.status.deletedAt IS NULL)")
    Optional<ImageVersionDict> findByCodeAndActive(@Param("code") String code);

    /**
     * Finds an active image version by ID
     */
    @Query("SELECT v FROM ImageVersionDict v WHERE v.id = :id AND v.isActive = true " +
           "AND v.deletedAt IS NULL AND (v.status IS NULL OR v.status.deletedAt IS NULL)")
    Optional<ImageVersionDict> findByIdAndActive(@Param("id") UUID id);

    /**
     * Checks if an image version with the given code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if an image version with the given code exists and is not the specified ID
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}

