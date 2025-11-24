package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for campus response data")
public class CampusResponseDto {

    @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Tenant unique identifier", example = "123e4567-e89b-12d3-a456-426614174001")
    @JsonProperty("tenant_id")
    private UUID tenantId;

    @Schema(description = "Unique campus code", example = "CAMP_001")
    private String code;

    @Schema(description = "Campus name", example = "Colegio San Patricio")
    private String name;

    @Schema(description = "Legal institution name", example = "Institución Educativa San Patricio S.A.S.")
    @JsonProperty("legal_name")
    private String legalName;

    @Schema(description = "Campus main address", example = "Carrera 15 #85-20, Bogotá D.C.")
    private String address;

    @Schema(description = "Maximum student capacity", example = "1500")
    @JsonProperty("max_students")
    private Integer maxStudents;

    @Schema(description = "Current number of branches", example = "3")
    @JsonProperty("branch_count")
    private Integer branchCount;

    @Schema(description = "Campus description", example = "Institución educativa bilingüe con énfasis en ciencias")
    private String description;

    @Schema(description = "Year when the institution was founded", example = "1995")
    @JsonProperty("foundation_year")
    private Integer foundationYear;

    @Schema(description = "Student gender policy", example = "mixed")
    private String gender;

    @Schema(description = "Languages taught at the institution", example = "[\"Spanish\", \"English\", \"French\"]")
    private List<String> languages;

    @Schema(description = "Religious orientation", example = "Catholic")
    private String religion;

    @Schema(description = "Institution mission statement")
    private String mission;

    @Schema(description = "Institution vision statement")
    private String vision;

    @Schema(description = "Logo image URL", example = "https://example.com/logo.png")
    @JsonProperty("logo_url")
    private String logoUrl;

    @Schema(description = "Custom fields for tenant-specific data")
    @JsonProperty("custom_fields")
    private Map<String, Object> customFields;

    @Schema(description = "Active status", example = "true")
    @JsonProperty("is_active")
    private Boolean isActive;

    @Schema(description = "Creation timestamp", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @Schema(description = "Current student enrollment count", example = "450")
    @JsonProperty("current_students")
    private Integer currentStudents;

    @Schema(description = "Enrollment percentage", example = "30.0")
    @JsonProperty("enrollment_percentage")
    private Double enrollmentPercentage;

    @Schema(description = "Campus status based on enrollment", example = "ACTIVE")
    private String status;

    @Schema(description = "List of branch names", example = "[\"Sede Principal\", \"Sede Norte\", \"Sede Sur\"]")
    @JsonProperty("branch_names")
    private List<String> branchNames;

    @Schema(description = "Territory ID", example = "123e4567-e89b-12d3-a456-426614174000")
    @JsonProperty("territory_id")
    private UUID territoryId;

    @Schema(description = "Territory code", example = "CUN")
    @JsonProperty("territory_code")
    private String territoryCode;

    @Schema(description = "Territory name", example = "Cundinamarca")
    @JsonProperty("territory_name")
    private String territoryName;

    @Schema(description = "Status ID", example = "123e4567-e89b-12d3-a456-426614174000")
    @JsonProperty("status_id")
    private UUID statusId;

    @Schema(description = "Status code", example = "ACTIVE")
    @JsonProperty("status_code")
    private String statusCode;

    @Schema(description = "Lista de programas internacionales del campus")
    @JsonProperty("international_programs")
    private List<com.nexuscore.academic.dto.international.InternationalProgramPublicDto> internationalPrograms;
}