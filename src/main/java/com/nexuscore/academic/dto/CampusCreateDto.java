package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for creating a new campus")
public class CampusCreateDto {

    @NotBlank(message = "Campus code is required")
    @Size(min = 2, max = 50, message = "Campus code must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Campus code must contain only uppercase letters, numbers, underscores and hyphens")
    @Schema(description = "Unique campus code", example = "CAMP_001", required = true)
    private String code;

    @NotBlank(message = "Campus name is required")
    @Size(min = 2, max = 255, message = "Campus name must be between 2 and 255 characters")
    @Schema(description = "Campus name", example = "Colegio San Patricio", required = true)
    private String name;

    @Size(max = 255, message = "Legal name must not exceed 255 characters")
    @Schema(description = "Legal institution name", example = "Institución Educativa San Patricio S.A.S.")
    @JsonProperty("legal_name")
    private String legalName;

    @Size(max = 1000, message = "Address must not exceed 1000 characters")
    @Schema(description = "Campus main address", example = "Carrera 15 #85-20, Bogotá D.C.")
    private String address;

    @NotNull(message = "Maximum students capacity is required")
    @Min(value = 1, message = "Maximum students must be at least 1")
    @Max(value = 50000, message = "Maximum students cannot exceed 50,000")
    @Schema(description = "Maximum student capacity", example = "1500", required = true)
    @JsonProperty("max_students")
    private Integer maxStudents;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Schema(description = "Campus description", example = "Institución educativa bilingüe con énfasis en ciencias")
    private String description;

    @Min(value = 1800, message = "Foundation year must be after 1800")
    @Max(value = 2030, message = "Foundation year cannot be in the future")
    @Schema(description = "Year when the institution was founded", example = "1995")
    @JsonProperty("foundation_year")
    private Integer foundationYear;

    @Pattern(regexp = "^(mixed|male|female)$", message = "Gender must be: mixed, male, or female")
    @Schema(description = "Student gender policy", example = "mixed", allowableValues = {"mixed", "male", "female"})
    private String gender;

    @Schema(description = "Languages taught at the institution", example = "[\"Spanish\", \"English\", \"French\"]")
    private List<String> languages;

    @Size(max = 100, message = "Religion must not exceed 100 characters")
    @Schema(description = "Religious orientation", example = "Catholic")
    private String religion;

    @Size(max = 2000, message = "Mission must not exceed 2000 characters")
    @Schema(description = "Institution mission statement")
    private String mission;

    @Size(max = 2000, message = "Vision must not exceed 2000 characters")
    @Schema(description = "Institution vision statement")
    private String vision;

    @Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif|svg)$", message = "Logo URL must be a valid image URL")
    @Size(max = 512, message = "Logo URL must not exceed 512 characters")
    @Schema(description = "Logo image URL", example = "https://example.com/logo.png")
    @JsonProperty("logo_url")
    private String logoUrl;

    @Schema(description = "Custom fields for tenant-specific data")
    @JsonProperty("custom_fields")
    private Map<String, Object> customFields;

    @Schema(description = "Territory ID referencing public.territories(id)", example = "123e4567-e89b-12d3-a456-426614174000")
    @JsonProperty("territory_id")
    private java.util.UUID territoryId;

    @NotNull(message = "Status ID is required")
    @Schema(description = "Status ID referencing public.status(id)", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @JsonProperty("status_id")
    private java.util.UUID statusId;
}