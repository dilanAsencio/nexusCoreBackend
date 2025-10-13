package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdmissionProcessDocumentRepository extends JpaRepository<AdmissionProcessDocument, UUID> {
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);
}
