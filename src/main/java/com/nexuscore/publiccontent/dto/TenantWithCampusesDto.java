package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * DTO que contiene información de un tenant con todos sus campus activos.
 * 
 * Este DTO proporciona información completa sobre una institución educativa
 * incluyendo sus datos básicos y la lista de todos sus campus activos.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Schema(description = "DTO que contiene información de un tenant con todos sus campus activos")
public record TenantWithCampusesDto(
    
    @Schema(
        description = "ID único del tenant", 
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    @NotNull(message = "El ID del tenant es obligatorio")
    UUID tenantId,
    
    @Schema(
        description = "Nombre del colegio o institución educativa", 
        example = "Colegio San Patricio",
        required = true
    )
    @NotNull(message = "El nombre del tenant es obligatorio")
    @Size(max = 200, message = "El nombre no puede exceder los 200 caracteres")
    String tenantName,
    
    @Schema(
        description = "Subdominio único del tenant", 
        example = "colegio-san-patricio",
        required = true
    )
    @NotNull(message = "El subdominio es obligatorio")
    @Size(max = 100, message = "El subdominio no puede exceder los 100 caracteres")
    String subdomain,
    
    @Schema(
        description = "URL del logo de la institución", 
        example = "https://images.nexuscore.com/logos/colegio-san-patricio.png"
    )
    @Size(max = 500, message = "La URL del logo no puede exceder los 500 caracteres")
    String logoUrl,
    
    @Schema(
        description = "Ciudad donde está ubicada la institución", 
        example = "Bogotá"
    )
    @Size(max = 100, message = "La ciudad no puede exceder los 100 caracteres")
    String city,
    
    @Schema(
        description = "Departamento o estado donde está ubicada la institución", 
        example = "Bogotá D.C."
    )
    @Size(max = 100, message = "El departamento no puede exceder los 100 caracteres")
    String department,
    
    @Schema(
        description = "Descripción pública de la institución", 
        example = "El Colegio San Patricio es una institución educativa católica con más de 50 años de tradición académica y formación integral."
    )
    @Size(max = 2000, message = "La descripción pública no puede exceder los 2000 caracteres")
    String publicDescription,
    
    @Schema(
        description = "Indica si el tenant está activo", 
        example = "true",
        required = true
    )
    @NotNull(message = "El estado activo es obligatorio")
    Boolean isActive,
    
    @Schema(
        description = "Lista de campus activos del tenant",
        required = true
    )
    @NotNull(message = "La lista de campus es obligatoria")
    List<CampusDto> campuses
    
) {
    
    /**
     * DTO de información básica de un campus.
     * 
     * Contiene la información esencial de cada campus
     * de la institución educativa.
     */
    @Schema(description = "DTO de información básica de un campus")
    public record CampusDto(
        
        @Schema(
            description = "ID único del campus", 
            example = "123e4567-e89b-12d3-a456-426614174000",
            required = true
        )
        @NotNull(message = "El ID del campus es obligatorio")
        UUID id,
        
        @Schema(
            description = "Código único del campus", 
            example = "CP001",
            required = true
        )
        @NotNull(message = "El código del campus es obligatorio")
        @Size(max = 50, message = "El código del campus no puede exceder los 50 caracteres")
        String code,
        
        @Schema(
            description = "Nombre del campus", 
            example = "Colegio San Patricio",
            required = true
        )
        @NotNull(message = "El nombre del campus es obligatorio")
        @Size(max = 255, message = "El nombre del campus no puede exceder los 255 caracteres")
        String name,
        
        @Schema(
            description = "Nombre legal de la institución", 
            example = "Institución Educativa San Patricio Ltda."
        )
        @Size(max = 255, message = "El nombre legal no puede exceder los 255 caracteres")
        String legalName,
        
        @Schema(
            description = "Dirección completa del campus", 
            example = "Carrera 15 #123-45, Bogotá D.C."
        )
        @Size(max = 1000, message = "La dirección no puede exceder los 1000 caracteres")
        String address,
        
        @Schema(
            description = "Capacidad máxima de estudiantes", 
            example = "1000",
            required = true
        )
        @NotNull(message = "La capacidad máxima de estudiantes es obligatoria")
        Integer maxStudents,
        
        @Schema(
            description = "Número de sedes del campus", 
            example = "3",
            required = true
        )
        @NotNull(message = "El número de sedes es obligatorio")
        Integer branchCount,
        
        @Schema(
            description = "Año de fundación de la institución", 
            example = "2020"
        )
        Integer foundationYear,
        
        @Schema(
            description = "Tipo de género: mixed, male, o female", 
            example = "mixed"
        )
        @Size(max = 50, message = "El tipo de género no puede exceder los 50 caracteres")
        String gender,
        
        @Schema(
            description = "Idiomas que se enseñan en la institución", 
            example = "[\"Spanish\", \"English\"]"
        )
        List<String> languages,
        
        @Schema(
            description = "Tipo de calendario: A, B, o flexible", 
            example = "A"
        )
        @Size(max = 50, message = "El tipo de calendario no puede exceder los 50 caracteres")
        String calendarType,
        
        @Schema(
            description = "Indica si el campus está activo", 
            example = "true",
            required = true
        )
        @NotNull(message = "El estado activo del campus es obligatorio")
        Boolean isActive
        
    ) {}
}

