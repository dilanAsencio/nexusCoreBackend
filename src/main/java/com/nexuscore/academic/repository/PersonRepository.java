package com.nexuscore.academic.repository;

import com.nexuscore.academic.model.PersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PersonRepository extends JpaRepository<PersonEntity, UUID> {
    PersonEntity findByUserId(UUID userId);

    boolean existsByTenantIdAndDocumentTypeAndDocumentNumber(UUID tenantId, String documentType, String documentNumber);
}
