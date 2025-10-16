package com.nexuscore.common.repository;

import com.nexuscore.common.model.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StatusRepository extends JpaRepository<StatusEntity, UUID> {
    Optional<StatusEntity> findByCode(String code);

    @Query("SELECT s FROM StatusEntity s WHERE s.deletedAt IS NULL ORDER BY s.name ASC")
    List<StatusEntity> findAllActive();
}
