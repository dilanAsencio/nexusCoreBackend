package com.nexuscore.admissions.parent.controller;

import com.nexuscore.admissions.parent.dto.AdmissionProcessDetailParentResponseDTO;
import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO;
import com.nexuscore.admissions.parent.service.ParentAdmissionService;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller for parent admission operations
 * 
 * Provides endpoints for parents to view and interact with admission processes.
 * All endpoints require PARENT role authentication.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-14
 */
@RestController
@RequestMapping("/api/parent/admission-processes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Parent Admission", description = "Endpoints para padres en procesos de admisión")
@SecurityRequirement(name = "bearerAuth")
public class ParentAdmissionController {

    private final ParentAdmissionService parentAdmissionService;

    /**
     * Gets all available admission processes for the authenticated parent.
     * 
     * Optionally filters by campus ID to show only processes available for a specific campus.
     * This allows parents to either see all processes or filter by the school they selected.
     * 
     * @param campusId Optional campus ID to filter processes
     * @return ResponseEntity with AdmissionProcessParentResponseDTO
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Listar procesos de admisión disponibles",
        description = "Obtiene todos los procesos de admisión activos disponibles para el padre autenticado. " +
                     "Opcionalmente puede filtrar por campus específico usando el parámetro campusId."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de procesos obtenida exitosamente"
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
    public ResponseEntity<AdmissionProcessParentResponseDTO> getAvailableAdmissionProcesses(
            @Parameter(description = "ID del campus para filtrar procesos (opcional)")
            @RequestParam(required = false) UUID campusId) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context");
                return ResponseEntity.status(500).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication");
                return ResponseEntity.status(401).build();
            }

            AdmissionProcessParentResponseDTO response;
            
            if (campusId != null) {
                log.info("Getting admission processes filtered by campus={}, parent={}, tenant={}", 
                        campusId, parentId, tenantId);
                response = parentAdmissionService.getProcessesByCampusBranch(campusId, tenantId, parentId);
            } else {
                log.info("Getting all available admission processes for parent={}, tenant={}", 
                        parentId, tenantId);
                response = parentAdmissionService.getAvailableProcesses(tenantId, parentId);
            }

            log.info("Successfully retrieved {} admission processes for parent={}", 
                    response.getAvailableProcesses().size(), parentId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments: {}", e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Resource not found: {}", e.getMessage());
                return ResponseEntity.notFound().build();
            }
            log.error("Error getting admission processes: {}", e.getMessage(), e);
            return ResponseEntity.status(500).build();

        } catch (Exception e) {
            log.error("Unexpected error getting admission processes: {}", e.getMessage(), e);
            return ResponseEntity.status(500).build();
        }
    }


    /**
     * Gets detailed information about a specific admission process.
     * 
     * This endpoint retrieves complete details of an admission process including
     * required documents, process steps, available campuses and grades, and
     * whether the parent has already applied to this process.
     * 
     * Historia de Usuario: HU-ADM-014 - Ver Detalle de Proceso de Admisión (Padre)
     * 
     * @param admissionProcessId UUID of the admission process
     * @return ResponseEntity with AdmissionProcessDetailParentResponseDTO
     */
    @GetMapping("/{admissionProcessId}")
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Ver detalle de un proceso de admisión",
        description = "Obtiene información detallada de un proceso de admisión específico, " +
                     "incluyendo requisitos, documentos necesarios, pasos del proceso y " +
                     "si el padre ya ha aplicado a este proceso."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Detalle del proceso obtenido exitosamente"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "ID de proceso inválido"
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
            description = "Proceso de admisión no encontrado"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    public ResponseEntity<AdmissionProcessDetailParentResponseDTO> getAdmissionProcessDetail(
            @PathVariable UUID admissionProcessId) {
        try {
            UUID tenantId = TenantContext.getTenantId();
            if (tenantId == null) {
                log.error("TenantId not found in context");
                return ResponseEntity.status(500).build();
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID parentId = extractUserIdFromAuthentication(authentication);
            
            if (parentId == null) {
                log.error("ParentId not found in authentication");
                return ResponseEntity.status(401).build();
            }

            log.info("Getting admission process detail: processId={}, parent={}, tenant={}", 
                    admissionProcessId, parentId, tenantId);

            AdmissionProcessDetailParentResponseDTO response = parentAdmissionService
                .getProcessDetail(admissionProcessId, tenantId, parentId);

            log.info("Successfully retrieved admission process detail: processId={}, parent={}", 
                    admissionProcessId, parentId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid admission process ID: {}", admissionProcessId, e);
            return ResponseEntity.badRequest().build();

        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                log.warn("Admission process not found: processId={}", admissionProcessId);
                return ResponseEntity.notFound().build();
            }
            log.error("Error getting admission process detail: {}", e.getMessage(), e);
            return ResponseEntity.status(500).build();

        } catch (Exception e) {
            log.error("Unexpected error getting admission process detail: {}", e.getMessage(), e);
            return ResponseEntity.status(500).build();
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

