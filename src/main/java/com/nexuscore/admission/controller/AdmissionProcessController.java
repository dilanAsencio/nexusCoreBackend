package com.nexuscore.admission.controller;

import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.service.AdmissionProcessService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.exception.InvalidOperationException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/admission-processes")
@RequiredArgsConstructor
@Tag(name = "Admission Processes", description = "Gestión de procesos de admisión")
public class AdmissionProcessController {

    private final AdmissionProcessService admissionProcessService;

    @Operation(
            summary = "Crear un nuevo proceso de admisión",
            description = "Permite al administrador crear un proceso de admisión con sedes, grados y documentos requeridos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Proceso creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o fechas incorrectas"),
            @ApiResponse(responseCode = "404", description = "Campus o grado no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('ADMISSION_PROCESS:CREATE')")
    public ResponseEntity<GenericResponse<AdmissionProcessResponseDTO>> createProcess(
            @Valid @RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del proceso de admisión",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AdmissionProcessRequestDTO.class))
            )
            AdmissionProcessRequestDTO request
    ) {
        AdmissionProcessResponseDTO response =
                admissionProcessService.createAdmissionProcess(request);

        return ResponseEntity.ok(GenericResponse.success("", response));
    }

    @GetMapping
    @Operation(
            summary = "Listar procesos de admisión",
            description = "Devuelve una lista paginada de procesos de admisión del tenant actual con sus estadísticas.",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                @ApiResponse(responseCode = "200", description = "Procesos listados correctamente",
                        content = @Content(array = @ArraySchema(schema = @Schema(implementation = AdmissionProcessListResponseDTO.class)))),
                @ApiResponse(responseCode = "401", description = "No autenticado"),
                @ApiResponse(responseCode = "403", description = "Permiso denegado")
            }
    )
    @PreAuthorize("hasAuthority('ADMISSION_PROCESS:READ')")
    public ResponseEntity<GenericResponse<PagedResponseDTO<AdmissionProcessListResponseDTO>>> listAdmissionProcesses(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime createdAfter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                GenericResponse.success("", admissionProcessService.listAdmissionProcesses(status, academicYear, createdAfter, page, size))
        );
    }

    @Operation(summary = "Obtener detalle de un proceso de admisión")
    @GetMapping("/{admissionProcessId}")
    @PreAuthorize("hasAuthority('ADMISSION_PROCESS:READ')")
    public ResponseEntity<GenericResponse<AdmissionProcessDetailResponseDTO>> getAdmissionProcessDetail(
            @PathVariable UUID admissionProcessId
    ) {
        try {
            AdmissionProcessDetailResponseDTO data =
                    admissionProcessService.GetAdmissionProcessDetail(admissionProcessId);

            return ResponseEntity.ok(GenericResponse.success(
                    "Detalle del proceso de admisión obtenido correctamente", data));

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(
                    "El proceso de admisión no existe o no pertenece al tenant actual"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error(
                    "Error interno al obtener el detalle del proceso de admisión"));
        }
    }

    @Operation(summary = "Actualizar un proceso de admisión existente")
    @PutMapping("/{admissionProcessId}")
    @PreAuthorize("hasAuthority('ADMISSION_PROCESS:UPDATE')")
    public ResponseEntity<GenericResponse<AdmissionProcessResponseDTO>> updateAdmissionProcess(
            @PathVariable UUID admissionProcessId,
            @Valid @RequestBody AdmissionProcessRequestDTO dto
    ) {
        try {
            AdmissionProcessResponseDTO updatedProcess = admissionProcessService.updateAdmissionProcess(admissionProcessId, dto);
            return ResponseEntity.ok(new GenericResponse<>(true, "Proceso de admisión actualizado correctamente", updatedProcess));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new GenericResponse<>(false, ex.getMessage(), null));
        } catch (InvalidOperationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new GenericResponse<>(false, ex.getMessage(), null));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GenericResponse<>(false, "Error actualizando el proceso de admisión", null));
        }
    }

    @PatchMapping("/{admissionProcessId}/status")
    @PreAuthorize("hasAuthority('ADMISSION_PROCESS:APPROVE')")
    public ResponseEntity<GenericResponse<AdmissionProcessStatusUpdateResponseDTO>> updateStatus(
            @PathVariable UUID admissionProcessId,
            @RequestBody AdmissionProcessStatusUpdateRequestDTO dto) {

        try {
            AdmissionProcessStatusUpdateResponseDTO response = admissionProcessService.updateStatus(admissionProcessId, dto);
            return ResponseEntity.ok(new GenericResponse<>(true, "Estado actualizado exitosamente", response));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new GenericResponse<>(false, ex.getMessage(), null));
        } catch (InvalidOperationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new GenericResponse<>(false, ex.getMessage(), null));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GenericResponse<>(false, "Error interno al actualizar estado", null));
        }
    }
}