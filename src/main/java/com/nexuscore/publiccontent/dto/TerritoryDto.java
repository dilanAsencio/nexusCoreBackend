package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for public territory information.
 * Used in public API endpoints for territory listing.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Territory information for public API")
public class TerritoryDto {

    @Schema(description = "Territory code", example = "ANT", required = true)
    private String code;

    @Schema(description = "Territory name", example = "Antioquia", required = true)
    private String name;

    @Schema(description = "Territory type", example = "DEPARTMENT", allowableValues = {"DEPARTMENT", "PROVINCE", "STATE", "REGION"}, required = true)
    private String type;

    @Schema(description = "Country code (ISO)", example = "CO", required = true)
    private String countryCode;
}

