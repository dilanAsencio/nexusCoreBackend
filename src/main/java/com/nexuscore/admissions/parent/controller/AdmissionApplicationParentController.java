package com.nexuscore.admissions.parent.controller;

import com.nexuscore.admissions.parent.dto.AdmissionApplicationDetailParentResponseDTO;
import com.nexuscore.admissions.parent.dto.CreateAdmissionApplicationRequestDTO;
import com.nexuscore.admissions.parent.dto.CreateAdmissionApplicationResponseDTO;
import com.nexuscore.admissions.parent.dto.ParentApplicationListResponseDTO;
import com.nexuscore.admissions.parent.dto.SubmitAdmissionApplicationResponseDTO;
import com.nexuscore.admissions.parent.dto.UpdateAdmissionApplicationRequestDTO;
import com.nexuscore.admissions.parent.dto.UpdateAdmissionApplicationResponseDTO;
import com.nexuscore.admissions.parent.service.AdmissionApplicationDetailService;
import com.nexuscore.admissions.parent.service.AdmissionApplicationParentService;
import com.nexuscore.admissions.parent.service.AdmissionApplicationSubmitService;
import com.nexuscore.admissions.parent.service.AdmissionApplicationUpdateService;
import com.nexuscore.admissions.parent.service.ParentApplicationListService;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for parent admission application operations
 * 
 * Provides endpoints for parents to create and manage their admission applications.
 * All endpoints require PARENT role authentication.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-15
 */
@RestController
@RequestMapping("/api/parent/admission-applications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Parent Admission Applications", description = "Endpoints para gestión de solicitudes de admisión por padres")
@SecurityRequirement(name = "bearerAuth")
public class AdmissionApplicationParentController {

    private final AdmissionApplicationParentService applicationService;
    private final AdmissionApplicationUpdateService updateService;
    private final AdmissionApplicationSubmitService submitService;
    private final ParentApplicationListService listService;
    private final AdmissionApplicationDetailService detailService;

    /**
     * Creates a new admission application for the authenticated parent.
     * 
     * This endpoint initiates a new admission application process. It validates that:
     * - The admission process is currently active
     * - The parent hasn't already applied to the same process
     * - The selected campus and grade are valid for the process
     * 
     * The application is created in DRAFT status, allowing the parent to complete
     * the required information before final submission.
     * 
     * @param requestDTO the admission application creation request
     * @return ResponseEntity with CreateAdmissionApplicationResponseDTO containing application details
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Iniciar nueva solicitud de admisión",
        description = "Crea una nueva solicitud de admisión para el padre autenticado. " +
                     "La solicitud se crea en estado DRAFT y pre-llena los datos del padre. " +
                     "Valida que el proceso esté activo y que el padre no haya aplicado previamente."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Solicitud creada exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CreateAdmissionApplicationResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos en la solicitud o reglas de negocio no cumplidas"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado - Token JWT inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - El usuario no tiene el rol PARENT"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Proceso de admisión, campus o grado no encontrado"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflicto - El padre ya tiene una solicitud activa para este proceso"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<CreateAdmissionApplicationResponseDTO> createAdmissionApplication(
            @Valid @RequestBody CreateAdmissionApplicationRequestDTO requestDTO) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context when creating admission application");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication when creating admission application");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("Creating admission application: parent={}, process={}, campus={}, grade={}, tenant={}", 
                    parentId, 
                    requestDTO.getAdmissionProcessId(), 
                    requestDTO.getCampusId(), 
                    requestDTO.getGradeId(),
                    tenantId);

            CreateAdmissionApplicationResponseDTO response = applicationService
                .createApplication(requestDTO, parentId, tenantId);

            log.info("Successfully created admission application: applicationId={}, applicationNumber={}, parent={}", 
                    response.getApplicationId(), 
                    response.getApplicationNumber(), 
                    parentId);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments when creating admission application: {}", e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (IllegalStateException e) {
            log.warn("Business rule violation when creating admission application: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Resource not found when creating admission application: {}", e.getMessage());
                return ResponseEntity.notFound().build();
            }
            log.error("Error creating admission application: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        } catch (Exception e) {
            log.error("Unexpected error creating admission application: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates an existing admission application for the authenticated parent.
     * 
     * This endpoint allows parents to update their admission application form.
     * It supports both draft saving (without full validations) and complete
     * form submission with all validations. Only applications in DRAFT or
     * PENDING_DOCUMENTS status can be edited.
     * 
     * @param applicationId the ID of the application to update
     * @param requestDTO the updated application data
     * @return ResponseEntity with UpdateAdmissionApplicationResponseDTO containing updated application details
     */
    @PutMapping("/{applicationId}")
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Actualizar formulario de admisión",
        description = "Actualiza la información del formulario de admisión. " +
                     "Permite guardar como borrador (sin validaciones completas) o " +
                     "guardar con validaciones completas. Solo puede editar si está " +
                     "en estado DRAFT o PENDING_DOCUMENTS."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Formulario actualizado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UpdateAdmissionApplicationResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos en la solicitud o validaciones fallidas"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado - Token JWT inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - No es dueño de la solicitud o no tiene rol PARENT"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Solicitud de admisión no encontrada"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflicto - No se puede editar en el estado actual"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<UpdateAdmissionApplicationResponseDTO> updateAdmissionApplication(
            @PathVariable UUID applicationId,
            @Valid @RequestBody UpdateAdmissionApplicationRequestDTO requestDTO) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context when updating admission application");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication when updating admission application");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("Updating admission application: applicationId={}, parent={}, saveAsDraft={}, tenant={}", 
                    applicationId, 
                    parentId,
                    requestDTO.getSaveAsDraft(),
                    tenantId);

            UpdateAdmissionApplicationResponseDTO response = updateService
                .updateApplication(applicationId, requestDTO, parentId);

            log.info("Successfully updated admission application: applicationId={}, completionPercentage={}%, parent={}", 
                    applicationId, 
                    response.getCompletionPercentage(), 
                    parentId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments when updating admission application {}: {}", applicationId, e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (IllegalStateException e) {
            log.warn("Business rule violation when updating admission application {}: {}", applicationId, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Resource not found when updating admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("No tiene permisos")) {
                log.warn("Permission denied when updating admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            log.error("Error updating admission application {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        } catch (Exception e) {
            log.error("Unexpected error updating admission application {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Submits a completed admission application for review by the admissions team.
     * 
     * This endpoint validates that the application is ready for submission by checking:
     * - The application is in DRAFT status
     * - The application is 100% complete
     * - All required terms and conditions have been accepted
     * - The admission process is currently active
     * - All mandatory documents have been uploaded
     * 
     * Upon successful validation, the application status is changed to SUBMITTED,
     * a status history record is created, and confirmation emails are sent to
     * the parent and admissions team.
     * 
     * @param applicationId the ID of the application to submit
     * @return ResponseEntity with SubmitAdmissionApplicationResponseDTO containing submission confirmation
     */
    @PostMapping("/{applicationId}/submit")
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Enviar solicitud de admisión",
        description = "Envía la solicitud completa para revisión del equipo de admisiones. " +
                     "Valida que la solicitud esté completa (100%), todos los documentos " +
                     "obligatorios estén cargados, y que se hayan aceptado los términos. " +
                     "Cambia el estado a SUBMITTED y envía notificaciones por email."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Solicitud enviada exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SubmitAdmissionApplicationResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Validaciones fallidas - Solicitud incompleta, documentos faltantes o términos no aceptados"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado - Token JWT inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - No es dueño de la solicitud o no tiene rol PARENT"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Solicitud de admisión no encontrada"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Conflicto - Estado no permite envío o proceso de admisión no está activo"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<SubmitAdmissionApplicationResponseDTO> submitAdmissionApplication(
            @PathVariable UUID applicationId) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context when submitting admission application");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication when submitting admission application");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("Submitting admission application: applicationId={}, parent={}, tenant={}", 
                    applicationId, parentId, tenantId);

            SubmitAdmissionApplicationResponseDTO response = submitService
                .submitApplication(applicationId, parentId);

            log.info("Successfully submitted admission application: applicationId={}, applicationNumber={}, status={}", 
                    applicationId, response.getApplicationNumber(), response.getStatus());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments when submitting admission application {}: {}", applicationId, e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (IllegalStateException e) {
            log.warn("Business rule violation when submitting admission application {}: {}", applicationId, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Resource not found when submitting admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("No tiene permisos")) {
                log.warn("Permission denied when submitting admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (e.getMessage() != null && e.getMessage().contains("no está activo")) {
                log.warn("Process not active when submitting admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            if (e.getMessage() != null && e.getMessage().contains("completitud")) {
                log.warn("Completeness validation failed when submitting admission application {}: {}", applicationId, e.getMessage());
                return ResponseEntity.badRequest().build();
            }
            log.error("Error submitting admission application {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        } catch (Exception e) {
            log.error("Unexpected error submitting admission application {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Lists all admission applications for the authenticated parent user.
     * 
     * This endpoint retrieves all applications created by the parent, showing
     * summary information including status, completion percentage, and key dates.
     * Applications are ordered by creation date (most recent first).
     * 
     * @return ResponseEntity with List of ParentApplicationListResponseDTO
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Listar mis solicitudes de admisión",
        description = "Obtiene todas las solicitudes de admisión creadas por el padre autenticado. " +
                     "Incluye información resumida de cada solicitud: estado, progreso, aspirante, " +
                     "campus, grado y fechas importantes. Ordenadas por fecha de creación (más recientes primero)."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Listado de solicitudes obtenido exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ParentApplicationListResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado - Token JWT inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - El usuario no tiene el rol PARENT"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<List<ParentApplicationListResponseDTO>> listMyApplications() {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context when listing admission applications");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication when listing admission applications");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("Listing admission applications for parent: {}, tenant: {}", parentId, tenantId);

            List<ParentApplicationListResponseDTO> applications = listService.listMyApplications(parentId);

            log.info("Successfully retrieved {} admission applications for parent: {}", 
                    applications.size(), parentId);

            return ResponseEntity.ok(applications);

        } catch (Exception e) {
            log.error("Unexpected error listing admission applications: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves detailed information of a specific admission application for the authenticated parent.
     * 
     * This endpoint provides comprehensive details about a parent's admission application including:
     * - Complete form information (aspirant, parent, emergency contact)
     * - Process, campus, and grade details
     * - Uploaded documents with their status
     * - Status history timeline (without internal comments)
     * - Current status with user-friendly labels and descriptions
     * - Edit/delete permissions based on current status
     * 
     * Security: Only the parent who created the application can view its details.
     * 
     * @param applicationId the ID of the application to retrieve
     * @return ResponseEntity with AdmissionApplicationDetailParentResponseDTO containing complete application details
     */
    @GetMapping("/{applicationId}")
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Ver detalle de mi solicitud de admisión",
        description = "Obtiene la información completa de una solicitud de admisión específica. " +
                     "Incluye todos los datos del formulario, documentos cargados, historial de estados " +
                     "y permisos de edición. Solo puede ver sus propias solicitudes."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Detalle de solicitud obtenido exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AdmissionApplicationDetailParentResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado - Token JWT inválido o expirado"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - No es dueño de la solicitud o no tiene rol PARENT"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Solicitud de admisión no encontrada"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<AdmissionApplicationDetailParentResponseDTO> getApplicationDetail(
            @PathVariable UUID applicationId) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context when getting application detail");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication when getting application detail");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("Getting application detail: applicationId={}, parent={}, tenant={}", 
                    applicationId, parentId, tenantId);

            AdmissionApplicationDetailParentResponseDTO response = detailService
                .getApplicationDetail(applicationId, parentId);

            log.info("Successfully retrieved application detail: applicationId={}, status={}", 
                    applicationId, response.getStatus());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments when getting application detail {}: {}", applicationId, e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Application not found when getting detail {}: {}", applicationId, e.getMessage());
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("No tiene permisos")) {
                log.warn("Permission denied when getting application detail {}: {}", applicationId, e.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            log.error("Error getting application detail {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        } catch (Exception e) {
            log.error("Unexpected error getting application detail {}: {}", applicationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Extracts user ID from authentication object.
     * 
     * Supports both CustomUserPrincipal and JWT principals to handle
     * different authentication mechanisms.
     * 
     * @param authentication the authentication object
     * @return UUID of the user, or null if not found
     */
    private UUID extractUserIdFromAuthentication(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("User not authenticated");
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserPrincipal) {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) principal;
            log.debug("Extracted userId from CustomUserPrincipal: {}", userPrincipal.getId());
            return userPrincipal.getId();
        }

        if (principal instanceof org.springframework.security.oauth2.jwt.Jwt) {
            org.springframework.security.oauth2.jwt.Jwt jwt = (org.springframework.security.oauth2.jwt.Jwt) principal;
            
            String userIdStr = jwt.getClaimAsString("user_id");
            
            if (userIdStr == null || userIdStr.isEmpty()) {
                log.error("user_id claim not found in JWT");
                return null;
            }
            
            try {
                UUID userId = UUID.fromString(userIdStr);
                log.debug("Extracted userId from JWT: {}", userId);
                return userId;
            } catch (IllegalArgumentException e) {
                log.error("Invalid user_id format in JWT: {}", userIdStr);
                return null;
            }
        }

        log.error("Unsupported principal type: {}", principal.getClass());
        return null;
    }
}
