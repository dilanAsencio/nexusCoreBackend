package com.nexuscore.common.repository;

import com.nexuscore.common.model.EntityTypeDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EntityTypeDict entity.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Repository
public interface EntityTypeDictRepository extends JpaRepository<EntityTypeDict, UUID> {

    /**
     * Finds an entity type by its code
     */
    Optional<EntityTypeDict> findByCode(String code);

    /**
     * Finds all active entity types (is_active = true and not deleted)
     * Also validates that status.deletedAt IS NULL
     */
    @Query("SELECT e FROM EntityTypeDict e WHERE e.isActive = true AND e.deletedAt IS NULL " +
           "AND (e.status IS NULL OR e.status.deletedAt IS NULL) ORDER BY e.name ASC")
    List<EntityTypeDict> findAllActive();

    /**
     * Finds an active entity type by code
     */
    @Query("SELECT e FROM EntityTypeDict e WHERE e.code = :code AND e.isActive = true " +
           "AND e.deletedAt IS NULL AND (e.status IS NULL OR e.status.deletedAt IS NULL)")
    Optional<EntityTypeDict> findByCodeAndActive(@Param("code") String code);

    /**
     * Finds an active entity type by ID
     */
    @Query("SELECT e FROM EntityTypeDict e WHERE e.id = :id AND e.isActive = true " +
           "AND e.deletedAt IS NULL AND (e.status IS NULL OR e.status.deletedAt IS NULL)")
    Optional<EntityTypeDict> findByIdAndActive(@Param("id") UUID id);

    /**
     * Checks if an entity type with the given code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if an entity type with the given code exists and is not the specified ID
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}

