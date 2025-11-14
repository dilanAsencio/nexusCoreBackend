package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdmissionProcessDocumentRepository extends JpaRepository<AdmissionProcessDocument, UUID> {
    
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);

    /**
     * Finds all documents for a specific admission process.
     * 
     * This method is used to retrieve the required documents that parents need to
     * upload as part of the admission process.
     * 
     * Historia de Usuario: HU-ADM-014 - Ver Detalle de Proceso de Admisión (Padre)
     * 
     * @param admissionProcessId UUID of the admission process
     * @return List of AdmissionProcessDocument entities
     */
    List<AdmissionProcessDocument> findByAdmissionProcess_Id(UUID admissionProcessId);

    List<AdmissionProcessDocument> findByAdmissionProcess_IdAndIsRequiredTrue(UUID admissionProcessId);
}
