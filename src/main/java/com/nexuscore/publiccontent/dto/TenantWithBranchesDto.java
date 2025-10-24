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
     * de la institución educativa, utilizando objetos estructurados
     * para direcciones y características físicas.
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
        
        @Schema(description = "Indica si la sede está activa", example = "true", required = true)
        @NotNull(message = "El estado activo de la sede es obligatorio")
        Boolean isActive,
        
        @Schema(
            description = "Dirección completa y estructurada de la sede"
        )
        AddressDto address,
        
        @Schema(
            description = "Lista de URLs de fotos de la sede", 
            example = "[\"https://photos.com/sede1.jpg\", \"https://photos.com/sede2.jpg\"]"
        )
        List<String> photos,
        
        @Schema(
            description = "Características físicas de la sede"
        )
        FacilitiesDto facilities,
               
        @Schema(description = "ID del campus al que pertenece la sede")
        UUID campusId,
        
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
         * DTO de información básica del campus asociado a una sede.
         * 
         * Proporciona información enriquecida del campus al que pertenece
         * una sede, útil para contexto adicional.
         */
        @Schema(description = "Información enriquecida del campus asociado")
        public record CampusBasicInfoDto(
            
            @Schema(
                description = "ID del campus", 
                example = "123e4567-e89b-12d3-a456-426614174000"
            )
            UUID id,
            
            @Schema(
                description = "Código del campus", 
                example = "CP001"
            )
            @Size(max = 50, message = "El código del campus no puede exceder los 50 caracteres")
            String code,
            
            @Schema(
                description = "Nombre del campus", 
                example = "Colegio San Patricio"
            )
            @Size(max = 255, message = "El nombre del campus no puede exceder los 255 caracteres")
            String name,
            
            @Schema(
                description = "Nombre legal de la institución", 
                example = "Institución Educativa San Patricio Ltda."
            )
            @Size(max = 255, message = "El nombre legal no puede exceder los 255 caracteres")
            String legalName,
            
            @Schema(
                description = "Descripción del campus", 
                example = "Institución educativa con más de 20 años de experiencia..."
            )
            @Size(max = 5000, message = "La descripción no puede exceder los 5000 caracteres")
            String description,
            
            @Schema(
                description = "URL del logo del campus", 
                example = "https://images.nexuscore.com/logos/campus-001.png"
            )
            @Size(max = 512, message = "La URL del logo no puede exceder los 512 caracteres")
            String logoUrl,
            
            @Schema(
                description = "Año de fundación", 
                example = "2020"
            )
            Integer foundationYear,
            
            @Schema(
                description = "Tipo de género: mixed, male, o female", 
                example = "mixed"
            )
            @Size(max = 50, message = "El género no puede exceder los 50 caracteres")
            String gender,
            
            @Schema(
                description = "Idiomas que se enseñan", 
                example = "[\"Spanish\", \"English\"]"
            )
            List<String> languages,
            
            @Schema(
                description = "Religión o afiliación religiosa", 
                example = "Catholic"
            )
            @Size(max = 100, message = "La religión no puede exceder los 100 caracteres")
            String religion,
            
            @Schema(
                description = "Tipo de calendario: A, B, o flexible", 
                example = "A"
            )
            @Size(max = 50, message = "El tipo de calendario no puede exceder los 50 caracteres")
            String calendarType,
            
            @Schema(
                description = "Capacidad máxima de estudiantes", 
                example = "1000"
            )
            Integer maxStudents,
            
            @Schema(
                description = "Número total de sedes del campus", 
                example = "3"
            )
            Integer branchCount
            
        ) {}
    }
    
    /**
     * DTO de dirección estructurada.
     * 
     * Proporciona una representación estructurada de una dirección física,
     * incluyendo todos los componentes detallados y una versión formateada
     * para visualización.
     */
    @Schema(description = "DTO de dirección estructurada")
    public record AddressDto(
        
        @Schema(
            description = "Tipo de vía (Calle, Carrera, Avenida, etc.)", 
            example = "Calle"
        )
        @Size(max = 20, message = "El tipo de vía no puede exceder los 20 caracteres")
        String streetType,
        
        @Schema(
            description = "Nombre de la vía", 
            example = "72"
        )
        @Size(max = 255, message = "El nombre de la vía no puede exceder los 255 caracteres")
        String streetName,
        
        @Schema(
            description = "Número principal de la dirección", 
            example = "10"
        )
        @Size(max = 20, message = "El número principal no puede exceder los 20 caracteres")
        String numberPrimary,
        
        @Schema(
            description = "Complemento del número principal", 
            example = "A"
        )
        @Size(max = 50, message = "El complemento principal no puede exceder los 50 caracteres")
        String complementPrimary,
        
        @Schema(
            description = "Número secundario de la dirección", 
            example = "45"
        )
        @Size(max = 20, message = "El número secundario no puede exceder los 20 caracteres")
        String numberSecondary,
        
        @Schema(
            description = "Complemento del número secundario", 
            example = "Piso 3"
        )
        @Size(max = 50, message = "El complemento secundario no puede exceder los 50 caracteres")
        String complementSecondary,
        
        @Schema(
            description = "Barrio o localidad", 
            example = "Chapinero"
        )
        @Size(max = 100, message = "El barrio no puede exceder los 100 caracteres")
        String neighborhood,
        
        @Schema(
            description = "Ciudad", 
            example = "Bogotá",
            required = true
        )
        @Size(max = 100, message = "La ciudad no puede exceder los 100 caracteres")
        String city,
        
        @Schema(
            description = "Departamento o estado", 
            example = "Cundinamarca",
            required = true
        )
        @Size(max = 100, message = "El departamento no puede exceder los 100 caracteres")
        String department,
        
        @Schema(
            description = "Dirección completa formateada para visualización", 
            example = "Calle 72 #10A-45 Piso 3, Chapinero, Bogotá, Cundinamarca",
            required = true
        )
        @NotNull(message = "La dirección completa es obligatoria")
        @Size(max = 1000, message = "La dirección completa no puede exceder los 1000 caracteres")
        String fullAddress
        
    ) {}
    
    /**
     * DTO de características físicas de las instalaciones.
     * 
     * Agrupa las características físicas disponibles en una sede.
     */
    @Schema(description = "DTO de características físicas de las instalaciones")
    public record FacilitiesDto(
        
        @Schema(
            description = "Indica si tiene zonas verdes", 
            example = "true"
        )
        Boolean hasGreenZones,
        
        @Schema(
            description = "Indica si tiene laboratorio", 
            example = "true"
        )
        Boolean hasLaboratory,
        
        @Schema(
            description = "Indica si tiene zonas deportivas", 
            example = "true"
        )
        Boolean hasSportsZones
        
    ) {}
}
