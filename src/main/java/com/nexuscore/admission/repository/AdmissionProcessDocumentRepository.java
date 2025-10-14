package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AdmissionProcessDocumentRepository extends JpaRepository<AdmissionProcessDocument, UUID> {
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);
}
