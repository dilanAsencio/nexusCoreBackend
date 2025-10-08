package com.nexuscore.common.repository;

import com.nexuscore.common.model.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StatusRepository extends JpaRepository<StatusEntity, UUID> {
    Optional<StatusEntity> findByCode(String code);
}
