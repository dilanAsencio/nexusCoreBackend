package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.ProgramTypeDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ProgramTypeDict entity.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Repository
public interface ProgramTypeDictRepository extends JpaRepository<ProgramTypeDict, UUID> {

    /**
     * Finds a program type by its code
     */
    Optional<ProgramTypeDict> findByCode(String code);

    /**
     * Finds all active program types (not deleted)
     */
    @Query("SELECT p FROM ProgramTypeDict p WHERE p.deletedAt IS NULL ORDER BY p.name ASC")
    List<ProgramTypeDict> findAllActive();

    /**
     * Finds all active program types by isActive flag
     */
    List<ProgramTypeDict> findByIsActiveTrueAndDeletedAtIsNullOrderByNameAsc();

    /**
     * Checks if a program type with the given code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a program type with the given code exists and is not the specified ID
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}

