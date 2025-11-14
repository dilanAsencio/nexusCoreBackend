package com.nexuscore.payment.controller;

import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.payment.dto.StudentPaymentDtos;
import com.nexuscore.payment.service.StudentPaymentService;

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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/students")
@RequiredArgsConstructor
@Tag(name = "Admin Students", description = "Endpoints de Admin para consultar estudiantes y sus cargos")
@SecurityRequirement(name = "bearerAuth")
public class StudentPaymentController {

    private final StudentPaymentService studentPaymentService;

    @Operation(
            summary = "Obtener lista de estudiantes con cargos de admisión",
            description = """
                    Retorna una lista paginada de estudiantes (basado en 'AdmissionCharges') 
                    que coinciden con los filtros de Grado y Sede (Campus).
                    Requiere autenticación JWT de tipo ADMIN.
                    """,
            parameters = {
                    @Parameter(name = "gradeId", description = "UUID del Grado (opcional)"),
                    @Parameter(name = "campusId", description = "UUID de la Sede/Campus (opcional)"),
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
                                            "studentFirstName": "Juan",
                                            "studentLastName": "Pérez",
                                            "campusId": "4d4d4d4d-...",
                                            "campusName": "Sede Principal",
                                            "campusBranchId": "5e5e5e5e-...",
                                            "campusBranchName": "Jornada Mañana",
                                            "gradeId": "3c3c3c3c-...",
                                            "gradeName": "Primero",
                                            "createdAt": "2025-11-14T01:36:16.482Z"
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
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @GetMapping
    public ResponseEntity<GenericResponse<SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto>>> getStudents(
            @RequestParam(required = false) UUID gradeId,
            @RequestParam(required = false) UUID campusId,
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
                orders.add(new Sort.Order(sort.length > 1 && sort[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort[0]));
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by(orders));

            SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto> response =
                    studentPaymentService.findStudentsForAdmin(gradeId, campusId, pageable);

            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de estudiantes", e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }

    @Operation(
            summary = "Obtener detalle de un estudiante",
            description = "Retorna la información detallada de un estudiante (Persona) y su contexto " +
                    "(Grado, Sede, Padre) basado en su último cargo de admisión en el tenant.",
            parameters = {
                    @Parameter(name = "studentId", description = "UUID del Estudiante (PersonEntity)", required = true, in = ParameterIn.PATH)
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
                                        "id": "3fa85f64-5717-4f56-b3fc-2c963f66afa6",
                                        "studentName": "Juan Pérez",
                                        "dateOfBrith": "2010-05-20",
                                        "age": 15,
                                        "campusBranchId": "5e5e5e5e-...",
                                        "campusBranchName": "Jornada Mañana",
                                        "gradeId": "3c3c3c3c-...",
                                        "gradeName": "Primero",
                                        "address": "Calle 123 #45-67",
                                        "parentName": "Maria González"
                                      }
                                    }
                                    """))
                    ),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))),
                    @ApiResponse(responseCode = "404", description = "No encontrado (Estudiante o su cargo de admisión no existen en este tenant)",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                                    {
                                        "success": false,
                                        "message": "No se encontró información de admisión para el estudiante con ID: 3fa85f64-...",
                                        "data": null
                                    }
                                    """))
                    ),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @GetMapping("/{studentId}")
    public ResponseEntity<GenericResponse<StudentPaymentDtos.StudentDetailResponseDto>> getStudentDetailsById(
            @PathVariable UUID studentId
    ) {
        try {
            StudentPaymentDtos.StudentDetailResponseDto response =
                    studentPaymentService.findStudentDetailsById(studentId);
            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (EntityNotFoundException e) {
            log.warn("Entidad no encontrada (Estudiante o Cargo): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de detalle de estudiante [ID: {}]", studentId, e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }

    @Operation(
            summary = "Obtener lista de estudiantes asociados al padre",
            description = """
                    Retorna una lista paginada de los estudiantes (basado en 'AdmissionCharges') 
                    vinculados al padre autenticado.
                    Requiere autenticación JWT de tipo PADRE.
                    """,
            parameters = {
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
                                            "studentFirstName": "Juan",
                                            "studentLastName": "Pérez",
                                            "campusName": "Sede Principal",
                                            "campusBranchName": "Jornada Mañana",
                                            "gradeName": "Primero",
                                            "createdAt": "2025-11-14T01:36:16.482Z"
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
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class)))
            }
    )
    @GetMapping("/parent")
    public ResponseEntity<GenericResponse<SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto>>> getStudentsForParent(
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
                orders.add(new Sort.Order(sort.length > 1 && sort[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort[0]));
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by(orders));

            // Obtener el ID del padre autenticado
            UUID parentUserId = SecurityUtils.getCurrentUserId();
            if (parentUserId == null) {
                throw new AccessDeniedException("No se pudo identificar al usuario (padre) autenticado.");
            }

            SimplePageResponse<StudentPaymentDtos.StudentPaymentResponseDto> response =
                    studentPaymentService.findStudentsForParent(parentUserId, pageable);

            return ResponseEntity.ok(GenericResponse.success("Consulta exitosa", response));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(GenericResponse.error(e.getMessage()));

        } catch (IllegalStateException e) {
            log.warn("Estado inválido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de estudiantes por padre", e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente más tarde."));
        }
    }
}