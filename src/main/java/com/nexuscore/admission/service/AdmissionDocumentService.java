package com.nexuscore.admission.service;

import com.nexuscore.admission.dto.DeleteDocumentResponseDTO;
import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionDocument;
import com.nexuscore.admission.model.AdmissionProcessDocument;
import com.nexuscore.admission.repository.AdmissionApplicationRepository;
import com.nexuscore.admission.repository.AdmissionDocumentRepository;
import com.nexuscore.admission.repository.AdmissionProcessDocumentRepository;
import com.nexuscore.admission.repository.DocumentTypeRepository;
import com.nexuscore.admissions.parent.validation.FormCompletionValidator;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.common.dto.DocumentUploadResponseDTO;
import com.nexuscore.common.dto.FileStorageResultDTO;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.service.GenericFileStorageService;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionDocumentService {

    private final GenericFileStorageService fileStorageService;
    private final AdmissionApplicationRepository applicationRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final AdmissionDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final StatusRepository  statusRepository;
    private final AdmissionProcessDocumentRepository admissionProcessDocumentRepository;

    public DocumentUploadResponseDTO uploadDocument(UUID applicationId, MultipartFile file, UUID documentTypeId) throws IOException, IOException {
        var application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada"));
        var documentType = documentTypeRepository.findById(documentTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de documento no válido"));
        var status = statusRepository.findByCode(StatusConstants.UPLOADED)
                .orElseThrow(() -> new IllegalArgumentException("Estado no encontrado"));

        UUID tenantId = TenantContext.getTenantId();
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        var user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        FileStorageResultDTO fileStored = fileStorageService.storeFile(file, tenantId, applicationId, documentType.getName());

        AdmissionDocument document = AdmissionDocument.builder()
                .application(application)
                .documentType(documentType)
                .status(status)
                .name(file.getOriginalFilename())
                .fileName(Paths.get(fileStored.getFilePath()).getFileName().toString())
                .fileUrl(fileStored.getFileUrl())
                .fileSizeBytes(fileStored.getSize())
                .mimeType(fileStored.getMimeType())
                .uploadedAt(java.time.OffsetDateTime.now())
                .uploadedBy(user)
                .isRequired(true)
                .build();
        documentRepository.save(document);

        List<AdmissionDocument> uploadedDocumentTypes = documentRepository.findByApplication_Id(application.getId());
        List<AdmissionProcessDocument> requiredDocumentTypes = admissionProcessDocumentRepository.findByAdmissionProcess_IdAndIsRequiredTrue(application.getAdmissionProcess().getId());

        Integer completionPercentage = FormCompletionValidator.calculateCompletionPercentageEntity(
                application, requiredDocumentTypes, uploadedDocumentTypes);

        List<String> missing = FormCompletionValidator.getMissingFieldsEntity(application, requiredDocumentTypes, uploadedDocumentTypes);

        log.info("completionPercentage: {}", completionPercentage);
        log.info("Missing fields: {}", missing);

        application.setCompletionPercentage(completionPercentage);
        applicationRepository.save(application);

        return DocumentUploadResponseDTO.builder()
                .applicationId(applicationId)
                .documentId(document.getId())
                .documentType(documentType.getName())
                .fileName(document.getFileName())
                .fileSize(file.getSize())
                .fileUrl(document.getFileUrl())
                .uploadedAt(document.getUploadedAt())
                .status(document.getStatus().getName())
                .build();
    }

    public DeleteDocumentResponseDTO deleteDocument(UUID applicationId, UUID documentId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();

        AdmissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));

        if (!application.getParentUser().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para eliminar este documento");
        }

        AdmissionDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));

        if (!document.getApplication().getId().equals(applicationId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento no pertenece a esta solicitud");
        }

        String statusCode = application.getStatus().getCode();
        if (!statusCode.equals(StatusConstants.DRAFT) && !statusCode.equals(StatusConstants.PENDING)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se puede eliminar el documento en el estado actual: " + statusCode);
        }

        try {
            fileStorageService.deleteFile(document.getFileUrl());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al eliminar el archivo físico");
        }

        StatusEntity inactiveStatus = statusRepository.findByCode(StatusConstants.INACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estado INACTIVE no encontrado"));
        document.setStatus(inactiveStatus);
        documentRepository.save(document);

        List<AdmissionDocument> uploadedDocumentTypes = documentRepository.findByApplication_Id(application.getId());
        List<AdmissionProcessDocument> requiredDocumentTypes = admissionProcessDocumentRepository.findByAdmissionProcess_IdAndIsRequiredTrue(application.getAdmissionProcess().getId());

        Integer completionPercentage = FormCompletionValidator.calculateCompletionPercentageEntity(
                application, requiredDocumentTypes, uploadedDocumentTypes);

        List<String> missing = FormCompletionValidator.getMissingFieldsEntity(application, requiredDocumentTypes, uploadedDocumentTypes);

        log.info("completionPercentage: {}", completionPercentage);
        log.info("Missing fields: {}", missing);

        application.setCompletionPercentage(completionPercentage);
        applicationRepository.save(application);

        return DeleteDocumentResponseDTO.builder()
                .message("Documento eliminado exitosamente")
                .applicationId(applicationId)
                .documentId(documentId)
                .build();
    }
}
