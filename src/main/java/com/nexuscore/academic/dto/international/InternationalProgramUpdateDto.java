package com.nexuscore.academic.dto.international;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for updating an international program.
 * All fields are optional - only provided fields will be updated.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para actualizar un programa internacional")
public class InternationalProgramUpdateDto {

    @Schema(description = "ID del campus que ofrece el programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID campusId;

    @Schema(description = "ID del tipo de programa", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID programTypeId;

    @Schema(description = "Nombre del programa", example = "International Baccalaureate Diploma Programme")
    @Size(min = 2, max = 255, message = "El nombre debe tener entre 2 y 255 caracteres")
    private String programName;

    @Schema(description = "Descripción detallada del programa", example = "Programa de bachillerato internacional...")
    @Size(max = 5000, message = "La descripción no puede exceder 5000 caracteres")
    private String description;

    @Schema(description = "ID del nivel de certificación", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID certificationLevelId;

    @Schema(description = "Número de acreditación oficial", example = "IB-001234")
    @Size(max = 100, message = "El número de acreditación no puede exceder 100 caracteres")
    private String accreditationNumber;

    @Schema(description = "Fecha de inicio del programa", example = "2020-01-15")
    private LocalDate startDate;

    @Schema(description = "Indica si el programa es visible en el landing público", example = "true")
    private Boolean isVisiblePublic;

    @Schema(description = "Orden de visualización (menor número aparece primero)", example = "1")
    @Min(value = 0, message = "El orden de visualización debe ser un número no negativo")
    private Integer displayOrder;

    @Schema(description = "URL del logo del programa", example = "https://cdn.example.com/ib-logo.png")
    @Size(max = 512, message = "La URL del logo no puede exceder 512 caracteres")
    @Pattern(regexp = "^(https?://.*|)$", message = "La URL del logo debe ser una URL HTTP/HTTPS válida o estar vacía")
    private String logoUrl;

    @Schema(description = "URL oficial del programa", example = "https://www.ibo.org")
    @Size(max = 512, message = "La URL del sitio web no puede exceder 512 caracteres")
    @Pattern(regexp = "^(https?://.*|)$", message = "La URL del sitio web debe ser una URL HTTP/HTTPS válida o estar vacía")
    private String websiteUrl;

    @Schema(description = "Indica si el programa está activo", example = "true")
    private Boolean isActive;

    /**
     * Sanitizes the program name by trimming
     */
    public String getSanitizedProgramName() {
        return programName != null ? programName.trim() : null;
    }

    /**
     * Sanitizes the description by trimming
     */
    public String getSanitizedDescription() {
        return description != null ? description.trim() : null;
    }

    /**
     * Sanitizes the accreditation number by trimming
     */
    public String getSanitizedAccreditationNumber() {
        return accreditationNumber != null ? accreditationNumber.trim() : null;
    }

    /**
     * Sanitizes the logo URL by trimming
     */
    public String getSanitizedLogoUrl() {
        return logoUrl != null ? logoUrl.trim() : null;
    }

    /**
     * Sanitizes the website URL by trimming
     */
    public String getSanitizedWebsiteUrl() {
        return websiteUrl != null ? websiteUrl.trim() : null;
    }
}

