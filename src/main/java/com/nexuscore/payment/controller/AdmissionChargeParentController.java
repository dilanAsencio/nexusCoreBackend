package com.nexuscore.payment.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.payment.dto.AdmissionChargeDtos;
import com.nexuscore.payment.service.AdmissionChargeParentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/parent/payment-concepts")
@RequiredArgsConstructor
@Tag(name = "Parent Payments", description = "Endpoints para que los padres consulten cargos de pago")
@SecurityRequirement(name = "bearerAuth")
public class AdmissionChargeParentController {

    private final AdmissionChargeParentService admissionChargeParentService;

    @Operation(
            summary = "Obtener conceptos de pago pendientes para un padre",
            description = """
                    Retorna una lista paginada de todos los cargos de pago (matrículas, pensiones, etc.) 
                    asociados a las admisiones/estudiantes vinculados al padre autenticado.
                    Permite filtrar por año académico.
                    Requiere autenticación JWT de tipo PADRE o ADMIN.
                    """,
            parameters = {
                    @Parameter(name = "academicYear", description = "Año académico (opcional)"),
                    @Parameter(name = "isActive", description = "Filtrar por conceptos activos/inactivos (opcional)"),
                    @Parameter(name = "isVigente", description = "Filtrar por conceptos vigentes (opcional)"),
                    @Parameter(name = "page", description = "Página (default: 0)"),
                    @Parameter(name = "size", description = "Tamaño (default: 20)"),
                    @Parameter(name = "sort", description = "Ordenamiento (ej. createdAt,desc)")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Consulta exitosa",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Consulta exitosa",
                                      "data": {
                                        "content": [
                                          {
                                            "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                            "studentName": "Juan Pérez",
                                            "campusName": "Sede Principal",
                                            // ... (resto del DTO)
                                          }
                                        ],
                                        "currentPage": 0,
                                        "totalElements": 1,
                                        "totalPages": 1
                                      }
                                    }
                                    """))
                    ),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "No encontrado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @GetMapping
    public ResponseEntity<GenericResponse<SimplePageResponse<AdmissionChargeDtos.ParentPaymentConceptDto>>> getPaymentConceptsForParent(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isVigente,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort
    ) {
        try {
            List<Sort.Order> orders = new ArrayList<>();
            if (sort[0].contains(",")) {
                for (String sortOrder : sort) {
                    String[] _sort = sortOrder.split(",");
                    orders.add(new Sort.Order(_sort.length > 1 && _sort[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, _sort[0]));
                }
            } else {
                // Un solo criterio (ej. "createdAt", "desc")
                orders.add(new Sort.Order(sort.length > 1 && sort[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort[0]));
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by(orders));

            UUID parentUserId = SecurityUtils.getCurrentUserId();
            if (parentUserId == null) {
                throw new AccessDeniedException("No se pudo identificar al usuario autenticado.");
            }

            SimplePageResponse<AdmissionChargeDtos.ParentPaymentConceptDto> response =
                    admissionChargeParentService.findPaymentConceptsForParent(
                            parentUserId,
                            academicYear,
                            isActive,
                            isVigente,
                            pageable
                    );

            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de conceptos para padre", e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }

    @Operation(
            summary = "Aprobar un cargo de pago (Simulación Manual)",
            description = """
                    Actualiza el estado de un 'AdmissionCharge' (cargo de pago) a 'APPROVED'.
                    Este endpoint simula una aprobación manual del pago por parte de un administrador o padre.
                    """,
            parameters = {
                    @Parameter(name = "id", description = "UUID del 'AdmissionCharge' a aprobar", required = true, in = ParameterIn.PATH)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Cargo aprobado exitosamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Aprobado con exito",
                                      "data": "Aprobado con exito"
                                    }
                                    """))
                    ),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "No encontrado (Cargo, Usuario o Estado 'APPROVED' no existe)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                    {
                                        "success": false,
                                        "message": "Proceso de pago no encontrado.",
                                        "data": null
                                    }
                                    """))
                    ),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @PatchMapping("/{id}")
    public ResponseEntity<GenericResponse<String>> approvePaymentCharge(
            @PathVariable("id") UUID chargeId
    ) {
        try {
            String responseMessage = admissionChargeParentService.paymentButton(chargeId);
            return ResponseEntity.ok(GenericResponse.success(responseMessage, responseMessage));

        } catch (EntityNotFoundException | ResourceNotFoundException e) {
            log.warn("Entidad no encontrada al aprobar el cargo {}: {}", chargeId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al aprobar el cargo {}: {}", chargeId, e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido al aprobar el cargo {}: {}", chargeId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al aprobar el cargo [ID: {}]", chargeId, e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }
}