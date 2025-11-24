package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new campus branch")
public class BranchCreateDto {

    @NotBlank(message = "Branch name is required")
    @Size(min = 2, max = 255, message = "Branch name must be between 2 and 255 characters")
    @Schema(description = "Branch name", example = "Sede Principal", required = true)
    private String name;

    @Size(max = 20, message = "Street type must not exceed 20 characters")
    @Schema(description = "Street type", example = "Carrera")
    @JsonProperty("street_type")
    private String streetType;

    @Size(max = 255, message = "Street name must not exceed 255 characters")
    @Schema(description = "Street name", example = "15")
    @JsonProperty("street_name")
    private String streetName;

    @Size(max = 20, message = "Primary number must not exceed 20 characters")
    @Schema(description = "Primary address number", example = "85")
    @JsonProperty("number_primary")
    private String numberPrimary;

    @Size(max = 50, message = "Primary complement must not exceed 50 characters")
    @Schema(description = "Primary address complement", example = "A")
    @JsonProperty("complement_primary")
    private String complementPrimary;

    @Size(max = 20, message = "Secondary number must not exceed 20 characters")
    @Schema(description = "Secondary address number", example = "20")
    @JsonProperty("number_secondary")
    private String numberSecondary;

    @Size(max = 50, message = "Secondary complement must not exceed 50 characters")
    @Schema(description = "Secondary address complement", example = "Piso 3")
    @JsonProperty("complement_secondary")
    private String complementSecondary;

    @NotBlank(message = "Department is required")
    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    @Schema(description = "Department/State", example = "Cundinamarca", required = true)
    private String department;

    @NotBlank(message = "City is required")
    @Size(min = 2, max = 100, message = "City must be between 2 and 100 characters")
    @Schema(description = "City", example = "Bogotá D.C.", required = true)
    private String city;

    @Pattern(regexp = "^(SEMESTER|TRIMESTER|BIMESTER)$", message = "Calendar type must be: Semester, Trimester OR Bimester")
    @Schema(description = "Academic calendar type", example = "A", allowableValues = {"A", "B", "flexible"})
    @JsonProperty("calendar_type")
    private String calendarType;

    @JsonProperty("longitude")
    private BigDecimal longitude;

    @JsonProperty("latitude")
    private BigDecimal latitude;

    @Size(max = 100, message = "Neighborhood must not exceed 100 characters")
    @Schema(description = "Neighborhood", example = "Chapinero")
    private String neighborhood;

    @Schema(description = "Array of photo URLs for the branch", example = "[\"https://example.com/photo1.jpg\", \"https://example.com/photo2.jpg\"]")
    private List<String> photos;

    @Schema(description = "Branch has green zones", example = "true")
    @JsonProperty("has_green_zones")
    private Boolean hasGreenZones;

    @Schema(description = "Branch has laboratory facilities", example = "true")
    @JsonProperty("has_laboratory")
    private Boolean hasLaboratory;

    @Schema(description = "Branch has sports facilities", example = "false")
    @JsonProperty("has_sports_zones")
    private Boolean hasSportsZones;

    @Schema(description = "Territory ID referencing public.territories(id)", example = "123e4567-e89b-12d3-a456-426614174000")
    @JsonProperty("territory_id")
    private java.util.UUID territoryId;

    @NotNull(message = "Status ID is required")
    @Schema(description = "Status ID referencing public.status(id)", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @JsonProperty("status_id")
    private java.util.UUID statusId;

    //TODO Create custom fields for branch-specific information
}