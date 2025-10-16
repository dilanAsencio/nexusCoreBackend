package com.nexuscore.admission.controller;

import com.nexuscore.admission.dto.DocumentTypeRequestDTO;
import com.nexuscore.admission.dto.DocumentTypeResponseDTO;
import com.nexuscore.admission.service.DocumentTypeService;
import com.nexuscore.common.dto.GenericResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/admin/document-types")
@RequiredArgsConstructor
@Tag(name = "Document Types", description = "CRUD de tipos de documentos")
public class DocumentTypeController {

    private final DocumentTypeService service;

    @Operation(summary = "Crear un nuevo tipo de documento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tipo de documento creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    public ResponseEntity<GenericResponse<DocumentTypeResponseDTO>> create(@RequestBody @Valid DocumentTypeRequestDTO request) {
        try {
            DocumentTypeResponseDTO data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de documento creado exitosamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error("No autorizado"));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error interno al crear tipo de documento"));
        }
    }

    @Operation(summary = "Listar todos los tipos de documento")
    @GetMapping
    public ResponseEntity<GenericResponse<List<DocumentTypeResponseDTO>>> findAll() {
        try {
            List<DocumentTypeResponseDTO> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al listar tipos de documento"));
        }
    }

    @Operation(summary = "Listar todos los tipos de documento activos")
    @GetMapping("/actives")
    public ResponseEntity<GenericResponse<List<DocumentTypeResponseDTO>>> findAllByStatusCode() {
        try {
            List<DocumentTypeResponseDTO> data = service.findAllByStatusCode();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al listar tipos de documento"));
        }
    }

    @Operation(summary = "Obtener un tipo de documento por ID")
    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<DocumentTypeResponseDTO>> findById(@PathVariable UUID id) {
        try {
            DocumentTypeResponseDTO data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al consultar tipo de documento"));
        }
    }

    @Operation(summary = "Actualizar un tipo de documento existente")
    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<DocumentTypeResponseDTO>> update(@PathVariable UUID id, @RequestBody DocumentTypeRequestDTO request) {
        try {
            DocumentTypeResponseDTO data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Tipo de documento actualizado exitosamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al actualizar tipo de documento"));
        }
    }

    @Operation(summary = "Eliminar un tipo de documento")
    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<DocumentTypeResponseDTO>> delete(@PathVariable UUID id) {
        try {
            DocumentTypeResponseDTO data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Tipo de documento eliminado exitosamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error al procesar la solicitud en StatusService: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al actualizar tipo de documento"));
        }
    }
}
