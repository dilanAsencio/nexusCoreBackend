package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {
    @Query("SELECT d FROM DocumentType d WHERE d.status.code = :statusCode AND d.deletedAt IS NULL")
    List<DocumentType> findAllByStatusCode(String statusCode);
}
