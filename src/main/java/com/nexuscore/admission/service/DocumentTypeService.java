package com.nexuscore.admission.service;

import com.nexuscore.admission.dto.DocumentTypeRequestDTO;
import com.nexuscore.admission.dto.DocumentTypeResponseDTO;
import com.nexuscore.admission.model.DocumentType;
import com.nexuscore.admission.repository.DocumentTypeRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentTypeService {

    private final DocumentTypeRepository repository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;

    public DocumentTypeResponseDTO create(DocumentTypeRequestDTO request) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
            var status = statusRepository.findById(request.getStatusId())
                    .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));

            DocumentType entity = DocumentType.builder()
                    .tenantId(tenantId)
                    .code(request.getCode())
                    .name(request.getName())
                    .description(request.getDescription())
                    .isRequired(request.getIsRequired())
                    .status(status)
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            DocumentType saved = repository.save(entity);
            return toResponseDTO(saved);

        } catch (Exception e) {
            throw new RuntimeException("Error al crear tipo de documento: " + e.getMessage(), e);
        }
    }

    public List<DocumentTypeResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<DocumentTypeResponseDTO> findAllByStatusCode() {
        try {
            List<DocumentType> activeDocuments = repository.findAllByStatusCode(StatusConstants.ACTIVE);
            return activeDocuments.stream()
                    .map(this::toResponseDTO)
                    .toList();
        } catch (Exception e) {
            log.error("Error al listar tipos de documento activos: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar tipos de documento: " + e.getMessage(), e);
        }
    }

    public DocumentTypeResponseDTO findById(UUID id) {
        DocumentType entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tipo de documento no encontrado"));
        return toResponseDTO(entity);
    }

    public DocumentTypeResponseDTO update(UUID id, DocumentTypeRequestDTO request) {
        DocumentType entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tipo de documento no encontrado"));
        try {
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
            var status = statusRepository.findById(request.getStatusId())
                    .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));

            entity.setCode(request.getCode());
            entity.setName(request.getName());
            entity.setDescription(request.getDescription());
            entity.setIsRequired(request.getIsRequired());
            entity.setStatus(status);
            entity.setUpdatedAt(OffsetDateTime.now());
            entity.setUpdatedBy(user);

            DocumentType updated = repository.save(entity);
            return toResponseDTO(updated);

        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar tipo de documento: " + e.getMessage(), e);
        }
    }

    public DocumentTypeResponseDTO delete(UUID id) {
        DocumentType entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tipo de documento no encontrado"));
        try {
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
            var status = statusRepository.findByCode(StatusConstants.INACTIVE)
                    .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));

            entity.setStatus(status);
            entity.setDeletedAt(OffsetDateTime.now());
            entity.setDeletedBy(user);

            DocumentType updated = repository.save(entity);
            return toResponseDTO(updated);

        } catch (Exception e) {
            throw new RuntimeException("Error al borrar tipo de documento: " + e.getMessage(), e);
        }
    }

    private DocumentTypeResponseDTO toResponseDTO(DocumentType entity) {
        return DocumentTypeResponseDTO.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .isRequired(entity.getIsRequired())
                .statusName(entity.getStatus() != null ? entity.getStatus().getName() : null)
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy().getFullName())
                .updatedAt(entity.getUpdatedAt())
                .updatedBy(entity.getUpdatedBy() != null ? entity.getUpdatedBy().getFullName() : null)
                .build();
    }
}