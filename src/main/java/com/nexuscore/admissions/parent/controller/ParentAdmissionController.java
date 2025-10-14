package com.nexuscore.admissions.parent.controller;

import com.nexuscore.admissions.parent.dto.AdmissionProcessParentResponseDTO;
import com.nexuscore.admissions.parent.service.ParentAdmissionService;
import com.nexuscore.auth.security.CustomUserPrincipal;
import com.nexuscore.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RequestMapping;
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
     * This endpoint retrieves all active admission processes that are currently
     * accepting applications, including information about available campuses,
     * grades, and whether the parent has already applied.
     * 
     * @return ResponseEntity with AdmissionProcessParentResponseDTO
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PARENT')")
    @Operation(
        summary = "Listar procesos de admisión disponibles",
        description = "Obtiene todos los procesos de admisión activos disponibles para el padre autenticado. " +
                     "Incluye información sobre campus y grados disponibles, así como el estado de aplicación del padre."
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
    public ResponseEntity<AdmissionProcessParentResponseDTO> getAvailableAdmissionProcesses() {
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

            log.info("Getting available admission processes for parent={}, tenant={}", parentId, tenantId);

            AdmissionProcessParentResponseDTO response = parentAdmissionService
                .getAvailableProcesses(tenantId, parentId);

            log.info("Successfully retrieved {} admission processes for parent={}", 
                    response.getAvailableProcesses().size(), parentId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid arguments: {}", e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (Exception e) {
            log.error("Error getting available admission processes: {}", e.getMessage(), e);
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

