package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.international.InternationalProgramBatchCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramCreateDto;
import com.nexuscore.academic.dto.international.InternationalProgramResponseDto;
import com.nexuscore.academic.dto.international.InternationalProgramStatisticsDto;
import com.nexuscore.academic.dto.international.InternationalProgramUpdateDto;
import com.nexuscore.academic.service.InternationalProgramService;
import com.nexuscore.common.dto.GenericResponse;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing international programs (Admin API).
 * Provides CRUD operations for international programs with comprehensive filtering.
 * 
 * @author Stephano Hernandez
 * @version 1.1
 * @since 2025-01-22
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/international-programs")
@RequiredArgsConstructor
@Tag(name = "International Programs", description = "Gestion de programas internacionales (IB, Cambridge, AP, etc.)")
public class InternationalProgramController {

    private final InternationalProgramService service;

    @Operation(
            summary = "Crear un nuevo programa internacional",
            description = "Crea un nuevo programa internacional para un campus. " +
                    "Valida que el tipo de programa y nivel de certificacion existan y esten activos.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Programa internacional creado exitosamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programa internacional creado exitosamente",
                      "data": {
                        "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                        "tenantId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                        "campusId": "b2c3d4e5-f6a7-8901-bcde-f23456789012",
                        "programTypeId": "c3d4e5f6-a7b8-9012-cdef-345678901234",
                        "programType": {
                          "id": "c3d4e5f6-a7b8-9012-cdef-345678901234",
                          "code": "IB",
                          "name": "International Baccalaureate"
                        },
                        "programName": "IB Diploma Programme",
                        "description": "Programa de bachillerato internacional reconocido mundialmente.",
                        "certificationLevelId": "d4e5f6a7-b8c9-0123-def0-456789012345",
                        "accreditationNumber": "IB-001234",
                        "startDate": "2020-01-15",
                        "isVisiblePublic": true,
                        "displayOrder": 1,
                        "logoUrl": "https://cdn.example.com/ib-logo.png",
                        "websiteUrl": "https://www.ibo.org",
                        "isActive": true,
                        "createdAt": "2025-01-22T10:30:00Z",
                        "updatedAt": "2025-01-22T10:30:00Z"
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos invalidos o referencias inexistentes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "El tipo de programa no esta activo",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "No autorizado para crear programas internacionales",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Acceso denegado. No tiene permisos suficientes.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Ya existe un programa con el mismo tipo y nivel para este campus",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Ya existe un programa internacional con el mismo tipo y nivel para este campus",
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
                      "message": "Ocurrio un error inesperado al crear el programa internacional. Intentelo nuevamente.",
                      "data": null
                    }
                    """)
                            )
                    )
            }
    )
    @PostMapping
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> createInternationalProgram(
            @Valid @RequestBody InternationalProgramCreateDto createDto) {
        
        try {
            log.info("Creating international program: {}", createDto.getProgramName());
            InternationalProgramResponseDto response = service.createInternationalProgram(createDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Programa internacional creado exitosamente", response));

        } catch (BusinessException e) {
            log.warn("Error de negocio al crear programa internacional: {}", e.getMessage());
            if (e.getMessage().contains("Ya existe")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(GenericResponse.error(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (ResourceNotFoundException e) {
            log.warn("Recurso no encontrado al crear programa internacional: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al crear programa internacional: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (Exception e) {
            log.error("Error inesperado al crear programa internacional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrio un error inesperado al crear el programa internacional. Intentelo nuevamente."));
        }
    }

    @Operation(
            summary = "Listar programas internacionales con filtros, paginacion y ordenamiento",
            description = """
                    Obtiene una lista paginada de programas internacionales con filtros opcionales.
                    Todos los filtros son opcionales y se pueden combinar.
                    Si no se envian filtros, retorna todos los programas del tenant.
                    """,
            security = {@SecurityRequirement(name = "bearerAuth")},
            parameters = {
                    @Parameter(name = "campusId", description = "UUID del campus para filtrar", in = ParameterIn.QUERY),
                    @Parameter(name = "programTypeId", description = "UUID del tipo de programa (IB, Cambridge, etc.)", in = ParameterIn.QUERY),
                    @Parameter(name = "certificationLevelId", description = "UUID del nivel de certificacion", in = ParameterIn.QUERY),
                    @Parameter(name = "isActive", description = "Filtrar por estado activo/inactivo", in = ParameterIn.QUERY),
                    @Parameter(name = "isVisiblePublic", description = "Filtrar por visibilidad publica", in = ParameterIn.QUERY),
                    @Parameter(name = "programName", description = "Busqueda parcial por nombre (case-insensitive)", in = ParameterIn.QUERY),
                    @Parameter(name = "page", description = "Numero de pagina (inicia en 0)", in = ParameterIn.QUERY, example = "0"),
                    @Parameter(name = "size", description = "Cantidad de elementos por pagina", in = ParameterIn.QUERY, example = "20"),
                    @Parameter(name = "sort", description = "Campo y direccion de ordenamiento (ej: createdAt,desc)", in = ParameterIn.QUERY, example = "createdAt,desc")
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Consulta exitosa",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programas internacionales obtenidos exitosamente",
                      "data": {
                        "content": [
                          {
                            "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                            "programName": "IB Diploma Programme",
                            "programType": {
                              "code": "IB",
                              "name": "International Baccalaureate"
                            },
                            "isActive": true,
                            "isVisiblePublic": true
                          }
                        ],
                        "currentPage": 0,
                        "totalElements": 15,
                        "totalPages": 1
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "No autorizado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    )
            }
    )
    @GetMapping
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<SimplePageResponse<InternationalProgramResponseDto>>> listInternationalPrograms(
            @RequestParam(required = false) UUID campusId,
            @RequestParam(required = false) UUID programTypeId,
            @RequestParam(required = false) UUID certificationLevelId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isVisiblePublic,
            @RequestParam(required = false) String programName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort
    ) {
        try {
            Sort sorting = Sort.by(
                    Sort.Order.by(sort[0]).with(sort.length > 1 && sort[1].equalsIgnoreCase("asc")
                            ? Sort.Direction.ASC : Sort.Direction.DESC)
            );

            Pageable pageable = PageRequest.of(page, size, sorting);

            log.debug("Listing international programs - campusId: {}, programTypeId: {}, " +
                    "certificationLevelId: {}, isActive: {}, isVisiblePublic: {}, programName: {}",
                    campusId, programTypeId, certificationLevelId, isActive, isVisiblePublic, programName);

            SimplePageResponse<InternationalProgramResponseDto> response = service.findAllInternationalPrograms(
                    pageable, campusId, programTypeId, certificationLevelId, isActive, isVisiblePublic, programName);

            return ResponseEntity.ok(GenericResponse.success("Programas internacionales obtenidos exitosamente", response));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al listar programas internacionales: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (IllegalStateException e) {
            log.warn("Estado invalido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al listar programas internacionales: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente mas tarde."));
        }
    }

    @Operation(
            summary = "Obtener programa internacional por ID",
            description = "Obtiene los detalles completos de un programa internacional especifico. " +
                    "Valida que el programa pertenezca al tenant actual.",
            security = {@SecurityRequirement(name = "bearerAuth")},
            parameters = {
                    @Parameter(name = "id", description = "UUID del programa internacional", required = true, in = ParameterIn.PATH)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Consulta exitosa",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programa internacional obtenido exitosamente",
                      "data": {
                        "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                        "tenantId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                        "campusId": "b2c3d4e5-f6a7-8901-bcde-f23456789012",
                        "programTypeId": "c3d4e5f6-a7b8-9012-cdef-345678901234",
                        "programType": {
                          "id": "c3d4e5f6-a7b8-9012-cdef-345678901234",
                          "code": "IB",
                          "name": "International Baccalaureate",
                          "description": "Organizacion de Bachillerato Internacional"
                        },
                        "programName": "IB Diploma Programme",
                        "description": "Programa de bachillerato internacional reconocido mundialmente.",
                        "certificationLevelId": "d4e5f6a7-b8c9-0123-def0-456789012345",
                        "certificationLevel": {
                          "id": "d4e5f6a7-b8c9-0123-def0-456789012345",
                          "code": "DIPLOMA",
                          "name": "Diploma Programme"
                        },
                        "accreditationNumber": "IB-001234",
                        "startDate": "2020-01-15",
                        "isVisiblePublic": true,
                        "displayOrder": 1,
                        "logoUrl": "https://cdn.example.com/ib-logo.png",
                        "websiteUrl": "https://www.ibo.org",
                        "isActive": true,
                        "createdAt": "2025-01-22T10:30:00Z",
                        "updatedAt": "2025-01-22T10:30:00Z",
                        "createdBy": "e5f6a7b8-c9d0-1234-ef01-567890123456"
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "No autorizado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Acceso denegado. No tiene permisos suficientes.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Programa internacional no encontrado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "No se encontro el programa internacional con ID: d93f88d1-bc32-4c6b-9212-aba0234d9871",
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
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> getInternationalProgramById(
            @PathVariable UUID id) {
        
        try {
            log.debug("Getting international program by ID: {}", id);
            InternationalProgramResponseDto response = service.findInternationalProgramById(id);
            return ResponseEntity.ok(GenericResponse.success("Programa internacional obtenido exitosamente", response));

        } catch (ResourceNotFoundException e) {
            log.warn("Programa internacional no encontrado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error("No se encontro el programa internacional con ID: " + id));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (IllegalStateException e) {
            log.warn("Estado invalido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado en consulta de programa internacional [ID: {}]", id, e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente mas tarde."));
        }
    }

    @Operation(
            summary = "Actualizar programa internacional",
            description = """
                    Actualiza un programa internacional existente.
                    Solo se actualizan los campos que se envian en el body (actualizacion parcial).
                    Valida duplicados y pertenencia al tenant.
                    """,
            security = {@SecurityRequirement(name = "bearerAuth")},
            parameters = {
                    @Parameter(name = "id", description = "UUID del programa internacional", required = true, in = ParameterIn.PATH)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Programa internacional actualizado correctamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programa internacional actualizado exitosamente",
                      "data": {
                        "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                        "programName": "IB Diploma Programme (Actualizado)",
                        "description": "Descripcion actualizada del programa.",
                        "isVisiblePublic": true,
                        "isActive": true,
                        "updatedAt": "2025-01-22T15:45:00Z"
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos invalidos o referencias inexistentes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "El nivel de certificacion no pertenece al tipo de programa especificado",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Programa internacional no encontrado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "No se encontro el programa internacional con ID: d93f88d1-bc32-4c6b-9212-aba0234d9871",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Conflicto - Ya existe otro programa con el mismo tipo y nivel",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Ya existe un programa internacional con el mismo tipo y nivel para este campus",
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
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:UPDATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramResponseDto>> updateInternationalProgram(
            @PathVariable UUID id,
            @Valid @RequestBody InternationalProgramUpdateDto updateDto) {
        
        try {
            log.info("Updating international program: {}", id);
            InternationalProgramResponseDto response = service.updateInternationalProgram(id, updateDto);
            return ResponseEntity.ok(GenericResponse.success("Programa internacional actualizado exitosamente", response));

        } catch (BusinessException e) {
            log.warn("Error de negocio al actualizar programa internacional: {}", e.getMessage());
            if (e.getMessage().contains("Ya existe")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(GenericResponse.error(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (ResourceNotFoundException e) {
            log.warn("Programa internacional no encontrado al actualizar: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error("No se encontro el programa internacional con ID: " + id));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al actualizar programa internacional: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (Exception e) {
            log.error("Error inesperado al actualizar programa internacional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrio un error inesperado al actualizar el programa internacional. Intentelo nuevamente."));
        }
    }

    @Operation(
            summary = "Eliminar programa internacional",
            description = """
                    Elimina un programa internacional (soft delete).
                    El programa se marca como inactivo y se registra la fecha de eliminacion.
                    No se elimina fisicamente de la base de datos.
                    """,
            security = {@SecurityRequirement(name = "bearerAuth")},
            parameters = {
                    @Parameter(name = "id", description = "UUID del programa internacional", required = true, in = ParameterIn.PATH)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Programa internacional eliminado correctamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programa internacional eliminado exitosamente",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "No autorizado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Acceso denegado. No tiene permisos suficientes.",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Programa internacional no encontrado",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "No se encontro el programa internacional con ID: d93f88d1-bc32-4c6b-9212-aba0234d9871",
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
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:DELETE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<Void>> deleteInternationalProgram(
            @PathVariable UUID id) {
        
        try {
            log.info("Deleting international program: {}", id);
            service.deleteInternationalProgram(id);
            return ResponseEntity.ok(GenericResponse.success("Programa internacional eliminado exitosamente", null));

        } catch (ResourceNotFoundException e) {
            log.warn("Programa internacional no encontrado al eliminar: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(GenericResponse.error("No se encontro el programa internacional con ID: " + id));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al eliminar programa internacional: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (Exception e) {
            log.error("Error inesperado al eliminar programa internacional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrio un error inesperado al eliminar el programa internacional. Intentelo nuevamente."));
        }
    }

    @Operation(
            summary = "Crear multiples programas internacionales en lote",
            description = """
                    Crea multiples programas internacionales para un campus en una sola operacion.
                    Util para el wizard de configuracion de campus.
                    Todos los programas se crean con el mismo campusId especificado en el DTO.
                    """,
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Programas internacionales creados exitosamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Programas internacionales creados exitosamente",
                      "data": [
                        {
                          "id": "d93f88d1-bc32-4c6b-9212-aba0234d9871",
                          "programName": "IB Diploma Programme",
                          "isActive": true
                        },
                        {
                          "id": "e04f99e2-cd43-5d7c-a323-bcb1345e0982",
                          "programName": "Cambridge IGCSE",
                          "isActive": true
                        }
                      ]
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Datos invalidos o referencias inexistentes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": false,
                      "message": "Campus no encontrado o no pertenece al tenant",
                      "data": null
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Conflicto - Uno de los programas ya existe",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    )
            }
    )
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:CREATE') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<List<InternationalProgramResponseDto>>> batchCreateInternationalPrograms(
            @Valid @RequestBody InternationalProgramBatchCreateDto batchDto) {
        
        try {
            log.info("Batch creating {} programs for campus: {}", 
                    batchDto.getPrograms().size(), batchDto.getCampusId());
            List<InternationalProgramResponseDto> response = service.batchCreateInternationalPrograms(batchDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GenericResponse.success("Programas internacionales creados exitosamente", response));

        } catch (BusinessException e) {
            log.warn("Error de negocio al crear programas en lote: {}", e.getMessage());
            if (e.getMessage().contains("Ya existe")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(GenericResponse.error(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (ResourceNotFoundException e) {
            log.warn("Recurso no encontrado al crear programas en lote: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(GenericResponse.error(e.getMessage()));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al crear programas en lote: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (Exception e) {
            log.error("Error inesperado al crear programas en lote: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(GenericResponse.error("Ocurrio un error inesperado al crear los programas. Intentelo nuevamente."));
        }
    }

    @Operation(
            summary = "Obtener estadisticas de programas internacionales",
            description = """
                    Obtiene estadisticas agregadas sobre los programas internacionales del tenant.
                    Incluye: total de programas, campus con programas, distribucion por tipo de programa.
                    """,
            security = {@SecurityRequirement(name = "bearerAuth")},
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Estadisticas obtenidas exitosamente",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GenericResponse.class),
                                    examples = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Estadisticas obtenidas exitosamente",
                      "data": {
                        "totalPrograms": 25,
                        "campusesWithPrograms": 8,
                        "programsByType": {
                          "IB": 10,
                          "CAMBRIDGE": 8,
                          "AP": 5,
                          "FRENCH_BAC": 2
                        },
                        "mostOfferedPrograms": [
                          {
                            "programTypeCode": "IB",
                            "programTypeName": "International Baccalaureate",
                            "count": 10
                          },
                          {
                            "programTypeCode": "CAMBRIDGE",
                            "programTypeName": "Cambridge Assessment",
                            "count": 8
                          }
                        ]
                      }
                    }
                    """)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "No autorizado",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Error interno del servidor",
                            content = @Content(schema = @Schema(implementation = GenericResponse.class))
                    )
            }
    )
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('INTERNATIONAL_PROGRAM:VIEW') or hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<InternationalProgramStatisticsDto>> getInternationalProgramStatistics() {
        try {
            log.debug("Getting international program statistics");
            InternationalProgramStatisticsDto response = service.getInternationalProgramStatistics();
            return ResponseEntity.ok(GenericResponse.success("Estadisticas obtenidas exitosamente", response));

        } catch (AccessDeniedException e) {
            log.warn("Acceso denegado al obtener estadisticas: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(GenericResponse.error("Acceso denegado. No tiene permisos suficientes."));

        } catch (IllegalStateException e) {
            log.warn("Estado invalido (ej. TenantContext nulo): {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(GenericResponse.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Error inesperado al obtener estadisticas: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(GenericResponse.error("Error interno del servidor. Intente mas tarde."));
        }
    }
}
