package com.nexuscore.payment.controller;

import com.nexuscore.admission.dto.PaymentConceptRequestDTO;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.payment.dto.PaymentConceptListResponseDto;
import com.nexuscore.payment.dto.PaymentConceptResponseDTO;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.service.PaymentConceptService;
import com.nexuscore.common.dto.GenericResponse;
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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/payment-concepts")
@RequiredArgsConstructor
@Tag(name = "Admission Payments",  description = "Endpoints para la administración de las matriculas y pagos relacionados")
public class PaymentConceptController {

    private final PaymentConceptService paymentConceptService;

    @Operation(
            summary = "Crear concepto de matrícula",
            description = "Permite al administrador configurar los valores de matrícula por grado académico para un año específico.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Concepto creado correctamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = PaymentConceptResponseDTO.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Concepto de matrícula creado correctamente.",
                      "data": {
                        "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                        "name": "Matrícula 2025",
                        "academicYear": 2025,
                        "paymentPurpose": "MATRICULA",
                        "paymentFrom": "2024-11-01",
                        "paymentUntil": "2024-12-31",
                        "isActive": true,
                        "createdBy": "Admin Nexus",
                        "createdAt": "2025-10-24T09:23:10Z",
                        "amounts": [
                          {
                            "gradeName": "Grado 10°",
                            "amount": 1500000.00,
                            "currency": "COP"
                          },
                          {
                            "gradeName": "Grado 11°",
                            "amount": 1800000.00,
                            "currency": "COP"
                          }
                        ]
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos inválidos o referencias inexistentes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Grado no encontrado o no pertenece al tenant.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Ya existe un concepto de pago activo para ese año académico",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Ya existe un concepto de pago activo para el año académico 2025.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Ocurrió un error inesperado al crear el concepto de matrícula. Inténtelo nuevamente.",
                      "data": null
                    }
                    """)
                            )
                    )
            }
    )
    @PostMapping
    @PreAuthorize("hasAuthority('PAYMENT:CONFIGURE')")
    public ResponseEntity<GenericResponse<PaymentConceptResponseDTO>> createPaymentConcept(
            @Valid @RequestBody PaymentConceptRequestDTO dto) {

        try {
            PaymentConcept concept = paymentConceptService.createConcept(dto);

            PaymentConceptResponseDTO response = PaymentConceptResponseDTO.fromEntity(concept);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Concepto de matrícula creado correctamente.", response));

        } catch (IllegalStateException e) {
            log.warn("Conflicto al crear concepto de pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada al crear concepto de pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al crear concepto de matrícula: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrió un error inesperado al crear el concepto de matrícula. Inténtelo nuevamente."));
        }
    }

    @Operation(summary = "Listar conceptos de matrícula con filtros, paginación y ordenamiento")
    @GetMapping
    public ResponseEntity<GenericResponse<SimplePageResponse<PaymentConceptListResponseDto>>> list(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isVigente,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort
    ) {
        Sort sorting = Sort.by(
                Sort.Order.by(sort[0]).with(sort.length > 1 && sort[1].equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC : Sort.Direction.DESC)
        );

        Pageable pageable = PageRequest.of(page, size, sorting);

        SimplePageResponse<PaymentConceptListResponseDto> result = paymentConceptService.findAllForAdmin(
                academicYear,
                isActive,
                isVigente,
                pageable
        );

        return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", result));
    }

    @Operation(
            summary = "Obtener un monto de concepto de pago por ID",
            description = """
                    Retorna el detalle de un monto de concepto de pago específico (el 'hijo'), 
                    incluyendo la información de su concepto 'padre'.
                    Valida que el registro pertenezca al tenant actual.
                    """,
            parameters = {
                    @Parameter(name = "id",
                            description = "UUID del 'PaymentConceptAmount' (monto/grado)",
                            required = true,
                            in = ParameterIn.PATH)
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
                                                "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                                                "name": "Matrícula 2025",
                                                "academicYear": 2025,
                                                "paymentFrom": "2025-01-01",
                                                "paymentUntil": "2025-03-31",
                                                "isActive": true,
                                                "isVigente": true,
                                                "statusId": "1a1a1a1a-5717-4562-b3fc-2c963f66afa6",
                                                "statusName": "ACTIVO",
                                                "paymentPurposeId": "2b2b2b2b-5717-4562-b3fc-2c963f66afa6",
                                                "paymentPurposeName": "Matrícula",
                                                "amount": "1500000.00",
                                                "gradeId": "3c3c3c3c-5717-4562-b3fc-2c963f66afa6",
                                                "gradeName": "Primero",
                                                "campusId": "4d4d4d4d-5717-4562-b3fc-2c963f66afa6",
                                                "campusName": "Sede Principal",
                                                "campusBranchId": "5e5e5e5e-5717-4562-b3fc-2c963f66afa6",
                                                "campusBranchName": "Jornada Mañana",
                                                "createdAt": "2025-11-14T01:36:16.482Z"
                                              }
                                            }
                                            """))
                    ),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado (raro, usualmente 404)",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "No encontrado (ID no existe o no pertenece al tenant)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                            {
                                                "success": false,
                                                "message": "No se encontró el monto con ID: 3fa85f64-...",
                                                "data": null
                                            }
                                            """))
                    ),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<PaymentConceptListResponseDto>> getPaymentConceptAmountById(
            @PathVariable UUID id
    ) {
        try {
            PaymentConceptListResponseDto response = paymentConceptService.findByIdForAdmin(id);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.badRequest().body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de monto de concepto [ID: {}]", id, e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }

    @Operation(
            summary = "Actualizar el estado de un monto de concepto",
            description = "Actualiza el estado (ej. 'ACTIVO', 'INACTIVO') de un monto/grado específico (hijo).",
            parameters = {
                    @Parameter(name = "id", description = "UUID del 'PaymentConceptAmount' (monto/grado)", required = true, in = ParameterIn.PATH),
                    @Parameter(name = "statusCode", description = "Código del nuevo estado (ej. 'INACTIVE')", required = true, in = ParameterIn.PATH)
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estado actualizado exitosamente",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                            {
                                              "success": true,
                                              "message": "Estado actualizado exitosamente",
                                              "data": {
                                                "id": "3ec61f19-76eb-4a30-bb6a-f7b198bbce42",
                                                "name": "preuba 2",
                                                "academicYear": 2027,
                                                "paymentFrom": "2026-01-08",
                                                "paymentUntil": "2026-03-20",
                                                "isActive": false,
                                                "isVigente": false,
                                                "statusId": "2afa38e6-1409-4ea9-bd06-e497e476110b",
                                                "statusName": "Inactivo",
                                                "paymentPurposeId": "f8732464-e639-46cd-9914-d93763ffe8a3",
                                                "paymentPurposeName": "Matrícula",
                                                "amount": "1200000.00",
                                                "gradeId": "df19b01f-c310-4a14-8da9-79252b60a31b",
                                                "gradeName": "Primero",
                                                "campusId": "b4e60e45-9086-4007-9861-77c78d59df4d",
                                                "campusName": "Colegio Prueba Cr",
                                                "campusBranchId": "67f078c3-0691-4795-b7aa-29e3cdba833e",
                                                "campusBranchName": "Sede Prueba",
                                                "createdAt": "2025-11-12T23:36:08.027933Z"
                                              }
                                            }
                                        """))
                    ),
                    @ApiResponse(responseCode = "404", description = "No encontrado (Monto o Estado no existe, o no pertenece al tenant)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                        {
                                            "success": false,
                                            "message": "No se encontró el monto con ID: 3fa85f64-...",
                                            "data": null
                                        }
                                        """))
                    ),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @PatchMapping("/{id}/status/{statusCode}")
    public ResponseEntity<GenericResponse<PaymentConceptListResponseDto>> patchPaymentConceptAmountStatus(
            @PathVariable UUID id,
            @PathVariable String statusCode
    ) {
        try {
            PaymentConceptListResponseDto response = paymentConceptService.patchAmountStatus(id, statusCode);
            return ResponseEntity.ok(GenericResponse.success("Estado actualizado exitosamente", response));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada (Monto o Estado): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.badRequest().body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en patch de estado [ID: {}]", id, e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }

    @Operation(
            summary = "Actualizar concepto de matrícula",
            description = "Permite al administrador actualizar un concepto de matrícula existente. " +
                    "Los montos por grado existentes se actualizan; los nuevos se crean; " +
                    "y los que no se envíen en la lista 'amounts' se desactivan.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Concepto actualizado correctamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = PaymentConceptResponseDTO.class),
                                    examples = @ExampleObject(value = """
                {
                  "success": true,
                  "message": "Concepto de matrícula actualizado correctamente.",
                  "data": {
                    "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                    "name": "Matrícula 2025 (Actualizada)",
                    "academicYear": 2025,
                    // ... (resto del DTO de respuesta)
                    "amounts": [
                      {
                        "gradeName": "Grado 10°",
                        "amount": 1600000.00,
                        "currency": "COP"
                      }
                    ]
                  }
                }
                """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos inválidos o referencias inexistentes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                {
                  "success": false,
                  "message": "Grado no encontrado o no pertenece al tenant.",
                  "data": null
                }
                """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Concepto de pago no encontrado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                {
                  "success": false,
                  "message": "Concepto de pago no encontrado o no pertenece al tenant. ID: ...",
                  "data": null
                }
                """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Conflicto. Ya existe otro concepto activo para ese año.",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                {
                  "success": false,
                  "message": "Ya existe OTRO concepto de pago activo para el año académico 2025.",
                  "data": null
                }
                """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    )
            }
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PAYMENT:CONFIGURE')")
    public ResponseEntity<GenericResponse<PaymentConceptResponseDTO>> updatePaymentConcept(
            @PathVariable UUID id,
            @Valid @RequestBody PaymentConceptRequestDTO dto) {

        try {

            PaymentConcept concept = paymentConceptService.updateConcept(id, dto);

            PaymentConceptResponseDTO response = PaymentConceptResponseDTO.fromEntity(concept);

            return ResponseEntity.status(HttpStatus.OK)
                    .body(GenericResponse.success("Concepto de matrícula actualizado correctamente.", response));

        } catch (IllegalStateException e) {
            log.warn("Conflicto al actualizar concepto de pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada al actualizar concepto de pago: {}", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al actualizar concepto de matrícula: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrió un error inesperado al actualizar el concepto de matrícula. Inténtelo nuevamente."));
        }
    }
}
