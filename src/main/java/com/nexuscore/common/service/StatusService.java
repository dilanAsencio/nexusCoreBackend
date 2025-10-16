package com.nexuscore.common.service;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.dto.StatusRequestDTO;
import com.nexuscore.common.dto.StatusResponseDTO;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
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
public class StatusService {

    private final StatusRepository repository;
    private final UserRepository userRepository;

    public StatusResponseDTO create(StatusRequestDTO request) {
        try {
            boolean exists = repository.findByCode(request.getCode()).isPresent();
            if (exists) {
                throw new IllegalArgumentException("Ya existe un estado con el código especificado");
            }
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));

            StatusEntity entity = StatusEntity.builder()
                    .code(request.getCode())
                    .name(request.getName())
                    .description(request.getDescription())
                    .createdAt(OffsetDateTime.now())
                    .createdBy(user)
                    .build();

            StatusEntity saved = repository.save(entity);
            return toResponseDTO(saved);

        } catch (Exception e) {
            log.error("Error al crear estado: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear estado: " + e.getMessage(), e);
        }
    }

    public List<StatusResponseDTO> findAll() {
        try {
            return repository.findAllActive().stream()
                    .map(this::toResponseDTO)
                    .toList();
        } catch (Exception e) {
            log.error("Error al listar estados: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar estados: " + e.getMessage(), e);
        }
    }

    public StatusResponseDTO findById(UUID id) {
        StatusEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));
        return toResponseDTO(entity);
    }

    public StatusResponseDTO update(UUID id, StatusRequestDTO request) {
        StatusEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));
        try {
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
            entity.setCode(request.getCode());
            entity.setName(request.getName());
            entity.setDescription(request.getDescription());
            entity.setUpdatedAt(OffsetDateTime.now());
            entity.setUpdatedBy(user);

            StatusEntity updated = repository.save(entity);
            return toResponseDTO(updated);

        } catch (Exception e) {
            log.error("Error al actualizar estado: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar estado: " + e.getMessage(), e);
        }
    }

    public StatusResponseDTO delete(UUID id) {
        StatusEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Estado no encontrado"));
        try {
            UUID currentUserId = SecurityUtils.getCurrentUserId();
            UserEntity user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no existe en el sistema", ErrorCode.NOT_FOUND));
            entity.setDeletedAt(OffsetDateTime.now());
            entity.setDeletedBy(user);
            StatusEntity deleted = repository.save(entity);
            return toResponseDTO(deleted);
        } catch (Exception e) {
            log.error("Error al eliminar estado: {}", e.getMessage(), e);
            throw new RuntimeException("Error al eliminar estado: " + e.getMessage(), e);
        }
    }

    private StatusResponseDTO toResponseDTO(StatusEntity entity) {
        return StatusResponseDTO.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}