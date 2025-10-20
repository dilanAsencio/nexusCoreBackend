package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que contiene la información del padre, madre o tutor legal del aspirante.
 * <p>
 * Este DTO incluye datos personales, contacto y dirección de residencia.
 * Es reutilizado en múltiples contextos del módulo de admisiones.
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
@Schema(description = "Información del padre, madre o tutor legal del aspirante")
public class ParentDTO {
    
    @NotBlank(message = "El nombre del padre/tutor es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Schema(
        description = "Nombre del padre, madre o tutor",
        example = "María Elena",
        required = true
    )
    private String firstName;

    @NotBlank(message = "El apellido del padre/tutor es obligatorio")
    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    @Schema(
        description = "Apellido del padre, madre o tutor",
        example = "Rodríguez Pérez",
        required = true
    )
    private String lastName;
    
    @Schema(
        description = "Relación con el aspirante",
        example = "MOTHER",
        allowableValues = {"FATHER", "MOTHER", "GUARDIAN"}
    )
    private String relationship;
    
    @Schema(
        description = "Tipo de documento del padre/tutor",
        example = "CC"
    )
    private String documentType;

    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    @Schema(
        description = "Número de documento del padre/tutor",
        example = "87654321"
    )
    private String documentNumber;
    
    @Pattern(
        regexp = "^\\+?[1-9]\\d{1,14}$",
        message = "El teléfono debe tener formato internacional válido (ej: +57 300 555 7890)"
    )
    @Schema(
        description = "Número de teléfono en formato internacional",
        example = "+57 300 555 7890"
    )
    private String phone;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El formato del correo electrónico no es válido")
    @Schema(
        description = "Correo electrónico del padre/tutor",
        example = "maria.rodriguez@email.com",
        required = true
    )
    private String email;
    
    @Valid
    @Schema(description = "Dirección de residencia del padre/tutor")
    private AddressDTO address;

    /**
     * DTO para la dirección de residencia del padre/tutor.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Dirección de residencia")
    public static class AddressDTO {

        @Schema(
            description = "Calle o dirección específica",
            example = "Calle 123 #45-67"
        )
        private String street;

        @Schema(
            description = "Barrio o sector",
            example = "El Poblado"
        )
        private String neighborhood;

        @Schema(
            description = "Ciudad",
            example = "Medellín"
        )
        private String city;

        @Schema(
            description = "Departamento o estado",
            example = "Antioquia"
        )
        private String department;

        @Schema(
            description = "Código postal",
            example = "050021"
        )
        private String postalCode;
    }
}
