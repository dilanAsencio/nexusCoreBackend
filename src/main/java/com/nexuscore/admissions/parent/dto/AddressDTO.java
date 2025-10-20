package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que contiene la información de dirección de residencia.
 * <p>
 * Este DTO es reutilizable y puede ser usado en diferentes contextos
 * donde se requiera información de dirección física. Todos los campos
 * son opcionales para permitir flexibilidad en la captura de información.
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
@Schema(description = "Información de dirección de residencia")
public class AddressDTO {
    
    @Schema(
        description = "Calle o dirección específica",
        example = "Calle 123 #45-67"
    )
    private String street;

    @Schema(
        description = "Barrio o sector de residencia",
        example = "El Poblado"
    )
    private String neighborhood;

    @Schema(
        description = "Ciudad de residencia",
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
