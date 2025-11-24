package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.CertificationLevelDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CertificationLevelDict entity.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Repository
public interface CertificationLevelDictRepository extends JpaRepository<CertificationLevelDict, UUID> {

    /**
     * Finds a certification level by its code
     */
    Optional<CertificationLevelDict> findByCode(String code);

    /**
     * Finds all certification levels for a specific program type
     */
    List<CertificationLevelDict> findByProgramTypeId(UUID programTypeId);

    /**
     * Finds all active certification levels for a specific program type
     */
    @Query("SELECT c FROM CertificationLevelDict c WHERE c.programTypeId = :programTypeId " +
           "AND c.deletedAt IS NULL ORDER BY c.name ASC")
    List<CertificationLevelDict> findByProgramTypeIdAndDeletedAtIsNullOrderByNameAsc(UUID programTypeId);

    /**
     * Finds all active certification levels by isActive flag for a program type
     */
    List<CertificationLevelDict> findByProgramTypeIdAndIsActiveTrueAndDeletedAtIsNullOrderByNameAsc(UUID programTypeId);

    /**
     * Finds all active certification levels (not deleted)
     */
    @Query("SELECT c FROM CertificationLevelDict c WHERE c.deletedAt IS NULL ORDER BY c.programTypeId, c.name ASC")
    List<CertificationLevelDict> findAllActive();

    /**
     * Checks if a certification level with the given code exists for a program type
     */
    boolean existsByCodeAndProgramTypeId(String code, UUID programTypeId);

    /**
     * Checks if a certification level with the given code exists for a program type and is not the specified ID
     */
    boolean existsByCodeAndProgramTypeIdAndIdNot(String code, UUID programTypeId, UUID id);

    /**
     * Finds a certification level by code and program type
     */
    Optional<CertificationLevelDict> findByCodeAndProgramTypeId(String code, UUID programTypeId);
}

