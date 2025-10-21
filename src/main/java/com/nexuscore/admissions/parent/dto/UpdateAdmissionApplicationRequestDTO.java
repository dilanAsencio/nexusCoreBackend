package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para actualizar el formulario de admisión desde la perspectiva del padre de familia.
 * Permite guardar como borrador (sin validaciones completas) o completar el formulario.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para actualizar el formulario de admisión")
public class UpdateAdmissionApplicationRequestDTO {
    
    @Valid
    @NotNull(message = "La información del aspirante es obligatoria")
    @Schema(description = "Información del aspirante/estudiante")
    private AspirantDTO aspirant;
    
    @Valid
    @NotNull(message = "La información del padre/tutor es obligatoria")
    @Schema(description = "Información del padre, madre o tutor legal")
    private ParentDTO parent;
    
    @Valid
    @Schema(description = "Información del contacto de emergencia")
    private EmergencyContactDTO emergencyContact;
    
    @Schema(
        description = "Condiciones especiales o necesidades particulares del estudiante",
        example = "Requiere atención especial por TDAH"
    )
    private String specialConditions;

    @Size(max = 200, message = "La respuesta sobre cómo se enteró no puede exceder 200 caracteres")
    @Schema(
        description = "Cómo se enteró del proceso de admisión",
        example = "Recomendación de un amigo"
    )
    private String howDidYouKnow;

    @Schema(
        description = "Observaciones adicionales",
        example = "El estudiante viene de otra institución"
    )
    private String observations;
    
    @Builder.Default
    @Schema(
        description = "Indica si se guarda como borrador (sin validaciones completas)",
        example = "false"
    )
    private Boolean saveAsDraft = false;

    @Schema(
        description = "Indica si el padre acepta los términos y condiciones de la institución",
        example = "true"
    )
    private Boolean acceptTerms;

    @Schema(
        description = "Indica si el padre autoriza el tratamiento de datos personales según Ley 1581 de 2012 (Colombia)",
        example = "true"
    )
    private Boolean acceptDataProcessing;

    /**
     * DTO para la información del aspirante/estudiante
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del aspirante")
    public static class AspirantDTO {

        @NotBlank(message = "El nombre del aspirante es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        @Schema(
            description = "Nombre del aspirante",
            example = "Juan Carlos",
            required = true
        )
        private String firstName;

        @NotBlank(message = "El apellido del aspirante es obligatorio")
        @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
        @Schema(
            description = "Apellido del aspirante",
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
            required = true
        )
        private LocalDate dateOfBirth;

        @Schema(
            description = "Género del aspirante",
            example = "MALE",
            allowableValues = {"MALE", "FEMALE", "OTHER"}
        )
        private String gender;
    }

    /**
     * DTO para la información del padre/tutor
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del padre, madre o tutor legal")
    public static class ParentDTO {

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
        @Schema(description = "Dirección del padre/tutor")
        private AddressDTO address;

        /**
         * DTO para la dirección del padre/tutor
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

    /**
     * DTO para el contacto de emergencia
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del contacto de emergencia")
    public static class EmergencyContactDTO {

        @Size(max = 200, message = "El nombre completo no puede exceder 200 caracteres")
        @Schema(
            description = "Nombre completo del contacto de emergencia",
            example = "Ana María García López"
        )
        private String fullName;

        @Schema(
            description = "Relación con el aspirante",
            example = "Tía"
        )
        private String relationship;

        @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "El teléfono debe tener formato internacional válido (ej: +57 300 555 7890)"
        )
        @Schema(
            description = "Número de teléfono en formato internacional",
            example = "+57 310 555 1234"
        )
        private String phone;
    }
}
