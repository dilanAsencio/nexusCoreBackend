package com.nexuscore.admission.controller;

import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.service.AdmissionApplicationService;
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
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/admin/admission-applications")
@RequiredArgsConstructor
@Tag(name = "Admission Application",  description = "Endpoints para la administración de solicitudes de admisión")
public class AdmissionApplicationController {

    private final AdmissionApplicationService admissionApplicationService;

    @GetMapping()
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:READ')")
    public ResponseEntity<GenericResponse<Map<String, Object>>> listAdmissionApplications(
            @RequestParam(required = false) UUID processId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID campusBranchId,
            @RequestParam(required = false) UUID gradeId,
            @RequestParam(required = false) String createdAtFrom,
            @RequestParam(required = false) String createdAtTo,
            @RequestParam(required = false) String search,
            @ParameterObject
            @PageableDefault(size = 10)
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        try {
            Map<String, Object> result = admissionApplicationService.listAdmissionApplications(
                    processId, status, campusBranchId, gradeId, createdAtFrom, createdAtTo, search, pageable
            );

            return ResponseEntity.ok(
                    new GenericResponse<>(true, "Solicitudes de admisión obtenidas exitosamente", result)
            );

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GenericResponse<>(false, "Error al obtener las solicitudes de admisión", null));
        }
    }

    @Operation(
            summary = "Obtener detalle completo de una solicitud",
            description = """
            Retorna el detalle completo de una solicitud de admisión incluyendo:
            - Datos del proceso
            - Campus y grado
            - Información del aspirante y acudiente
            - Documentos adjuntos
            - Historial de estado
            - Comentarios internos
        """,
            parameters = {
                    @Parameter(
                            name = "applicationId",
                            description = "Identificador único de la solicitud de admisión",
                            required = true,
                            example = "f1bcd8a2-4e76-4f38-9f63-79f42e9f5b72"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Detalle obtenido exitosamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AdmissionApplicationDetailResponseDTO.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No se encontró la solicitud",
                            content = @Content
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content
                    )
            }
    )
    @GetMapping("/{applicationId}/detail")
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:READ')")
    public ResponseEntity<GenericResponse<AdmissionApplicationDetailResponseDTO>> getDetailedApplication(
            @PathVariable @NotNull UUID applicationId) {

        log.info("Consultando detalle de solicitud de admisión con ID {}", applicationId);

        try {
            AdmissionApplicationDetailResponseDTO dto =
                    admissionApplicationService.getDetailedApplication(applicationId);

            return ResponseEntity.ok(GenericResponse.success("", dto));

        } catch (Exception e) {
            log.error("Error al obtener el detalle de la solicitud {}: {}", applicationId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GenericResponse<>(false, "Error al obtener detalle de la solicitud de admisión", null));
        }
    }

    @Operation(summary = "Aprobar una solicitud de admisión")
    @PostMapping("/{applicationId}/approve")
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:APPROVE')")
    public ResponseEntity<GenericResponse<ApproveAdmissionApplicationResponseDTO>> approveApplication(
            @PathVariable UUID applicationId,
            @RequestBody ApproveAdmissionApplicationRequestDTO request
    ) {
        try {
            log.info("applicationId: {}", applicationId);
            ApproveAdmissionApplicationResponseDTO data =
                    admissionApplicationService.approveApplication(applicationId, request);

            return ResponseEntity.ok(GenericResponse.success(
                    "Solicitud de admisión aprobada correctamente", data));

        } catch (NoSuchElementException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error(
                    "Error interno al aprobar la solicitud de admisión"));
        }
    }

    @Operation(
            summary = "Rechazar una solicitud de admisión",
            description = "Permite a un usuario con permiso ADMISSION_APPLICATION:REJECT rechazar una solicitud de admisión, enviar notificación al padre y registrar auditoría.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Solicitud rechazada exitosamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = RejectAdmissionApplicationResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida o motivo de rechazo no proporcionado"),
                    @ApiResponse(responseCode = "403", description = "No autorizado para rechazar solicitudes"),
                    @ApiResponse(responseCode = "404", description = "Solicitud no encontrada"),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
            }
    )

    @PostMapping("/{applicationId}/reject")
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:REJECT')")
    public ResponseEntity<GenericResponse<RejectAdmissionApplicationResponseDTO>> rejectAdmissionApplication(
            @Parameter(description = "ID de la solicitud de admisión", required = true)
            @PathVariable UUID applicationId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Información para rechazar la solicitud",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RejectAdmissionApplicationRequestDTO.class))
            )
            @Valid @RequestBody RejectAdmissionApplicationRequestDTO request
    ) {
        try {
            RejectAdmissionApplicationResponseDTO data = admissionApplicationService.rejectApplication(applicationId, request);

            return ResponseEntity.ok(GenericResponse.success(
                    "Solicitud rechazada exitosamente", data));

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(
                    "La solicitud de admisión no existe"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(
                    e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(
                    "No autorizado para rechazar esta solicitud"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error(
                    "Error interno al rechazar la solicitud"));
        }
    }

    @Operation(
            summary = "Agregar comentario interno a solicitud de admisión",
            description = "Permite agregar un comentario interno visible solo para el personal de admisiones. Se registra usuario y fecha. Solo se puede editar dentro de los primeros 30 minutos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Comentario agregado correctamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = InternalCommentResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Comentario inválido"),
                    @ApiResponse(responseCode = "403", description = "No autorizado"),
                    @ApiResponse(responseCode = "404", description = "Solicitud no encontrada"),
                    @ApiResponse(responseCode = "500", description = "Error interno")
            }
    )
    @PostMapping("/{applicationId}/comments")
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:COMMENT')")
    public ResponseEntity<GenericResponse<InternalCommentResponseDTO>> addInternalComment(
            @Parameter(description = "ID de la solicitud de admisión", required = true)
            @PathVariable UUID applicationId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Comentario a agregar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AddInternalCommentRequestDTO.class))
            )
            @Valid @RequestBody AddInternalCommentRequestDTO request
    ) {
        try {
            InternalCommentResponseDTO data = admissionApplicationService.addInternalComment(applicationId, request);
            return ResponseEntity.ok(GenericResponse.success("Comentario agregado correctamente", data));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error("La solicitud no existe"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error("No autorizado para agregar comentarios"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error("Error interno al agregar comentario"));
        }
    }

    @Operation(
            summary = "Solicitar información adicional al padre de familia",
            description = "Permite al administrador solicitar información adicional al padre de familia. " +
                         "Cambia el estado a REQUIRES_ADDITIONAL_INFO, guarda el mensaje, registra en el historial " +
                         "y envía un email al padre con el mensaje y un link al formulario. " +
                         "Solo se puede solicitar información si el estado actual es PENDING_REVIEW o IN_PROGRESS.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Solicitud de información adicional enviada exitosamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = RequestAdditionalInfoResponseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida o estado no permite la operación"),
                    @ApiResponse(responseCode = "403", description = "No autorizado para solicitar información adicional"),
                    @ApiResponse(responseCode = "404", description = "Solicitud no encontrada"),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
            }
    )
    @PostMapping("/{applicationId}/request-info")
    @PreAuthorize("hasAuthority('ADMISSION_APPLICATION:UPDATE')")
    public ResponseEntity<GenericResponse<RequestAdditionalInfoResponseDTO>> requestAdditionalInfo(
            @Parameter(description = "ID de la solicitud de admisión", required = true)
            @PathVariable UUID applicationId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Mensaje para solicitar información adicional",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RequestAdditionalInfoRequestDTO.class))
            )
            @Valid @RequestBody RequestAdditionalInfoRequestDTO request
    ) {
        try {
            log.info("Solicitando información adicional para solicitud: {}", applicationId);
            RequestAdditionalInfoResponseDTO data = admissionApplicationService.requestAdditionalInfo(applicationId, request);
            
            return ResponseEntity.ok(GenericResponse.success(
                    "Solicitud de información adicional enviada exitosamente", data));
                    
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(
                    "La solicitud de admisión no existe"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(
                    e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(
                    "No autorizado para solicitar información adicional"));
        } catch (Exception e) {
            log.error("Error al solicitar información adicional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(GenericResponse.error(
                    "Error interno al solicitar información adicional"));
        }
    }
}