package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.common.model.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository para gestionar documentos de admisión.
 * 
 * Proporciona operaciones CRUD y consultas personalizadas para
 * los documentos asociados a solicitudes de admisión.
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10-21
 */
@Repository
public interface AdmissionDocumentRepository extends JpaRepository<AdmissionDocument, UUID> {
    
    /**
     * Encuentra todos los documentos asociados a una solicitud de admisión.
     * 
     * @param applicationId ID de la solicitud de admisión
     * @return Lista de documentos de la solicitud
     */
    List<AdmissionDocument> findByApplication_Id(UUID applicationId);
    
    /**
     * Cuenta documentos requeridos de una solicitud con un status específico.
     * 
     * @param applicationId ID de la solicitud
     * @param isRequired Si el documento es requerido
     * @param statusId ID del status
     * @return Cantidad de documentos que cumplen los criterios
     */
    long countByApplication_IdAndIsRequiredAndStatus_Id(UUID applicationId, Boolean isRequired, UUID statusId);

    List<AdmissionDocument> findByApplication_IdAndStatus(UUID applicationId, StatusEntity status);
}
