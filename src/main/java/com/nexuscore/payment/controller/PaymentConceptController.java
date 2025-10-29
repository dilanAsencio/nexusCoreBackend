package com.nexuscore.payment.controller;

import com.nexuscore.admission.dto.PaymentConceptRequestDTO;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.payment.dto.PaymentConceptListResponseDto;
import com.nexuscore.payment.dto.PaymentConceptResponseDTO;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.service.PaymentConceptService;
import com.nexuscore.common.dto.GenericResponse;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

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
}
