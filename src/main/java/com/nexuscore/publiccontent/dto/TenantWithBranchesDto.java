package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * DTO que contiene información de un tenant con todas sus sedes activas.
 * 
 * Este DTO proporciona información completa sobre una institución educativa
 * incluyendo sus datos básicos y la lista de todas sus sedes activas.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Schema(description = "DTO que contiene información de un tenant con todas sus sedes activas")
public record TenantWithBranchesDto(
    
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
        description = "Lista de sedes activas del tenant",
        required = true
    )
    @NotNull(message = "La lista de sedes es obligatoria")
    List<BranchDto> branches
    
) {
    
    /**
     * DTO de información completa de una sede.
     * 
     * Contiene toda la información disponible de cada sede o campus
     * de la institución educativa.
     */
    @Schema(description = "DTO de información completa de una sede")
    public record BranchDto(
        
        @Schema(description = "ID único de la sede", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
        @NotNull(message = "El ID de la sede es obligatorio")
        UUID id,
        
        @Schema(description = "Nombre de la sede", example = "Sede Principal", required = true)
        @NotNull(message = "El nombre de la sede es obligatorio")
        @Size(max = 200, message = "El nombre de la sede no puede exceder los 200 caracteres")
        String name,
        
        @Schema(description = "Dirección completa de la sede", example = "Calle 123 #45-67, Chapinero")
        @Size(max = 500, message = "La dirección no puede exceder los 500 caracteres")
        String address,
        
        @Schema(description = "Ciudad donde está ubicada la sede", example = "Bogotá")
        @Size(max = 100, message = "La ciudad de la sede no puede exceder los 100 caracteres")
        String city,
        
        @Schema(description = "Número de teléfono de la sede", example = "+57 (1) 234-5678")
        @Size(max = 50, message = "El teléfono no puede exceder los 50 caracteres")
        String phone,
        
        @Schema(description = "Indica si la sede está activa", example = "true", required = true)
        @NotNull(message = "El estado activo de la sede es obligatorio")
        Boolean isActive,
               
        @Schema(description = "ID del campus al que pertenece la sede")
        UUID campusId,
        
        @Schema(description = "Tipo de vía (Calle, Carrera, Avenida, etc.)", example = "Carrera")
        String streetType,
        
        @Schema(description = "Nombre de la vía", example = "15")
        String streetName,
        
        @Schema(description = "Número principal de la dirección", example = "85")
        String numberPrimary,
        
        @Schema(description = "Complemento del número principal", example = "A")
        String complementPrimary,
        
        @Schema(description = "Número secundario de la dirección", example = "20")
        String numberSecondary,
        
        @Schema(description = "Complemento del número secundario", example = "Piso 3")
        String complementSecondary,
        
        @Schema(description = "Departamento/estado donde está ubicada la sede", example = "Cundinamarca")
        String department,
        
        @Schema(description = "Barrio donde está ubicada la sede", example = "Chapinero")
        String neighborhood,
        
        @Schema(description = "URLs de fotos de la sede")
        List<String> photos,
        
        @Schema(description = "Indica si la sede tiene zonas verdes", example = "true")
        Boolean hasGreenZones,
        
        @Schema(description = "Indica si la sede tiene laboratorios", example = "true")
        Boolean hasLaboratory,
        
        @Schema(description = "Indica si la sede tiene zonas deportivas", example = "false")
        Boolean hasSportsZones,
        
        @Schema(description = "Dirección completa formateada", example = "Carrera 15 #85A-20 Piso 3")
        String fullAddress,
        
        @Schema(description = "Número de fotos disponibles", example = "3")
        Integer photoCount,
        
        @Schema(description = "Lista de características de la sede", example = "[\"Green Zones\", \"Sports Zones\"]")
        List<String> features,
        
        @Schema(description = "Indica si tiene niveles académicos configurados", example = "true")
        Boolean hasAcademicLevels,
        
        @Schema(description = "Indica si tiene grados académicos configurados", example = "true")
        Boolean hasAcademicGrades,
        
        @Schema(description = "Número de niveles académicos", example = "3")
        Integer academicLevelCount,
        
        @Schema(description = "Número de grados académicos", example = "12")
        Integer academicGradeCount,
        
        @Schema(description = "Información básica del campus")
        CampusBasicInfoDto campusInfo
        
    ) {
        
        /**
         * DTO de información básica del campus.
         */
        @Schema(description = "Información básica del campus")
        public record CampusBasicInfoDto(
            
            @Schema(description = "ID del campus")
            UUID id,
            
            @Schema(description = "Código del campus")
            String code,
            
            @Schema(description = "Nombre del campus")
            String name,
            
            @Schema(description = "URL del logo del campus")
            String logoUrl
            
        ) {}
    }
}
