package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.dict.CertificationLevelDictCreateDto;
import com.nexuscore.academic.dto.dict.CertificationLevelDictResponseDto;
import com.nexuscore.academic.dto.dict.CertificationLevelDictUpdateDto;
import com.nexuscore.academic.service.CertificationLevelDictService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing certification level dictionary entries.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/certification-levels")
@RequiredArgsConstructor
@Tag(name = "Certification Levels", description = "Gestión de niveles de certificación")
public class CertificationLevelDictController {

    private final CertificationLevelDictService service;

    @Operation(summary = "Crear un nuevo nivel de certificación")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nivel de certificación creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "403", description = "No autorizado"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('CERTIFICATION_LEVEL:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<CertificationLevelDictResponseDto>> create(
            @Valid @RequestBody CertificationLevelDictCreateDto request) {
        try {
            CertificationLevelDictResponseDto data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Nivel de certificación creado exitosamente", data));
        } catch (BusinessException | ResourceNotFoundException e) {
            return ResponseEntity.status(e instanceof BusinessException ? 
                    ((BusinessException) e).getErrorCode().getHttpStatus() : HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating certification level: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error interno al crear el nivel de certificación"));
        }
    }

    @Operation(summary = "Listar todos los niveles de certificación activos")
    @GetMapping
    @PreAuthorize("hasAuthority('CERTIFICATION_LEVEL:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<CertificationLevelDictResponseDto>>> findAll(
            @Parameter(description = "Filtrar por ID de tipo de programa")
            @RequestParam(required = false) UUID programTypeId) {
        try {
            List<CertificationLevelDictResponseDto> data;
            if (programTypeId != null) {
                data = service.findByProgramTypeId(programTypeId);
            } else {
                data = service.findAll();
            }
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error listing certification levels: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al listar los niveles de certificación"));
        }
    }

    @Operation(summary = "Obtener un nivel de certificación por su ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CERTIFICATION_LEVEL:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<CertificationLevelDictResponseDto>> findById(@PathVariable UUID id) {
        try {
            CertificationLevelDictResponseDto data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error finding certification level: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al consultar el nivel de certificación"));
        }
    }

    @Operation(summary = "Actualizar un nivel de certificación existente")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CERTIFICATION_LEVEL:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<CertificationLevelDictResponseDto>> update(
            @PathVariable UUID id, @Valid @RequestBody CertificationLevelDictUpdateDto request) {
        try {
            CertificationLevelDictResponseDto data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Nivel de certificación actualizado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (BusinessException e) {
            return ResponseEntity.status(e.getErrorCode().getHttpStatus())
                    .body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating certification level: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al actualizar el nivel de certificación"));
        }
    }

    @Operation(summary = "Eliminar un nivel de certificación (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CERTIFICATION_LEVEL:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<CertificationLevelDictResponseDto>> delete(@PathVariable UUID id) {
        try {
            CertificationLevelDictResponseDto data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Nivel de certificación eliminado exitosamente", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting certification level: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Error al eliminar el nivel de certificación"));
        }
    }
}

