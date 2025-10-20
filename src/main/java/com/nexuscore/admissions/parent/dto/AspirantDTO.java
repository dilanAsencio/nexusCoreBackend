package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO que contiene la información básica del aspirante/estudiante.
 * <p>
 * Este DTO es reutilizado en múltiples contextos del módulo de admisiones,
 * incluyendo la creación y actualización de solicitudes.
 * </p>
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información básica del aspirante/estudiante")
public class AspirantDTO {
    
    @NotBlank(message = "El nombre del aspirante es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre(s) del aspirante",
        example = "Juan Carlos",
        required = true
    )
    private String firstName;

    @NotBlank(message = "El apellido del aspirante es obligatorio")
    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    @Schema(
        description = "Apellido(s) del aspirante",
        example = "García López",
        required = true
    )
    private String lastName;
    
    @NotBlank(message = "El tipo de documento es obligatorio")
    @Schema(
        description = "Tipo de documento de identidad",
        example = "CC",
        required = true
    )
    private String documentType;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    @Schema(
        description = "Número de documento de identidad",
        example = "12345678",
        required = true
    )
    private String documentNumber;
    
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    @Schema(
        description = "Fecha de nacimiento del aspirante",
        example = "2015-03-15",
        required = true,
        type = "string",
        format = "date"
    )
    private LocalDate dateOfBirth;
    
    @Schema(
        description = "Género del aspirante",
        example = "MALE",
        allowableValues = {"MALE", "FEMALE", "OTHER"}
    )
    private String gender;
}
