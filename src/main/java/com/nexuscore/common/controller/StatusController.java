package com.nexuscore.common.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.StatusRequestDTO;
import com.nexuscore.common.dto.StatusResponseDTO;
import com.nexuscore.common.service.StatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/common/statuses")
@RequiredArgsConstructor
@Tag(name = "Statuses", description = "CRUD de estados del sistema")
public class StatusController {

    private final StatusService service;

    @Operation(summary = "Crear un nuevo estado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })
    @PostMapping
    public ResponseEntity<GenericResponse<StatusResponseDTO>> create(@Valid @RequestBody StatusRequestDTO request) {
        try {
            StatusResponseDTO data = service.create(request);
            return ResponseEntity.ok(GenericResponse.success("Estado creado exitosamente", data));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error("No autorizado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error interno al crear el estado"));
        }
    }

    @Operation(summary = "Listar todos los estados activos")
    @GetMapping
    public ResponseEntity<GenericResponse<List<StatusResponseDTO>>> findAll() {
        try {
            List<StatusResponseDTO> data = service.findAll();
            return ResponseEntity.ok(GenericResponse.success("Listado exitoso", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al listar los estados"));
        }
    }

    @Operation(summary = "Obtener un estado por su ID")
    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<StatusResponseDTO>> findById(@PathVariable UUID id) {
        try {
            StatusResponseDTO data = service.findById(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al consultar el estado"));
        }
    }

    @Operation(summary = "Actualizar un estado existente")
    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<StatusResponseDTO>> update(@PathVariable UUID id, @Valid @RequestBody StatusRequestDTO request) {
        try {
            StatusResponseDTO data = service.update(id, request);
            return ResponseEntity.ok(GenericResponse.success("Estado actualizado exitosamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al actualizar el estado"));
        }
    }

    @Operation(summary = "Eliminar un estado (soft delete)")
    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<StatusResponseDTO>> delete(@PathVariable UUID id) {
        try {
            StatusResponseDTO data = service.delete(id);
            return ResponseEntity.ok(GenericResponse.success("Estado eliminado exitosamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error al eliminar el estado"));
        }
    }
}