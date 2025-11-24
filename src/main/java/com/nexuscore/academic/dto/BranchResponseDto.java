package com.nexuscore.academic.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for campus branch response data")
public class BranchResponseDto {

    @Schema(description = "Branch unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174001")
    @JsonProperty("campus_id")
    private UUID campusId;

    @Schema(description = "Branch name", example = "Sede Principal")
    private String name;

    @Schema(description = "Street type", example = "Carrera")
    @JsonProperty("street_type")
    private String streetType;

    @Schema(description = "Street name", example = "15")
    @JsonProperty("street_name")
    private String streetName;

    @Schema(description = "Primary address number", example = "85")
    @JsonProperty("number_primary")
    private String numberPrimary;

    @Schema(description = "Primary address complement", example = "A")
    @JsonProperty("complement_primary")
    private String complementPrimary;

    @Schema(description = "Secondary address number", example = "20")
    @JsonProperty("number_secondary")
    private String numberSecondary;

    @Schema(description = "Secondary address complement", example = "Piso 3")
    @JsonProperty("complement_secondary")
    private String complementSecondary;

    @Schema(description = "Department/State", example = "Cundinamarca")
    private String department;

    @Schema(description = "City", example = "Bogotá D.C.")
    private String city;

    @Schema(description = "Academic calendar type", example = "A")
    @JsonProperty("calendar_type")
    private String calendarType;

    @Schema(description = "Longitude", example = "40.6892")
    private BigDecimal longitude;

    @Schema(description = "Latitude", example = "74.0445")
    private BigDecimal latitude;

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

    @Schema(description = "Campus information")
    @JsonProperty("campus_info")
    private CampusBasicInfoDto campusInfo;

    @Schema(description = "Complete formatted address", example = "Carrera 15 #85A-20 Piso 3, Chapinero, Bogotá D.C., Cundinamarca")
    @JsonProperty("full_address")
    private String fullAddress;

    @Schema(description = "Photo count", example = "3")
    @JsonProperty("photo_count")
    private Integer photoCount;

    @Schema(description = "Branch features summary", example = "[\"Green Zones\", \"Laboratory\"]")
    @JsonProperty("features")
    private List<String> features;

    @Schema(description = "Branch has academic levels configured", example = "true")
    @JsonProperty("has_academic_levels")
    private Boolean hasAcademicLevels;

    @Schema(description = "Branch has academic grades configured", example = "true") 
    @JsonProperty("has_academic_grades")
    private Boolean hasAcademicGrades;

    @Schema(description = "Academic level count", example = "3")
    @JsonProperty("academic_level_count") 
    private Integer academicLevelCount;

    @Schema(description = "Academic grade count", example = "12")
    @JsonProperty("academic_grade_count")
    private Integer academicGradeCount;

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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Basic campus information for branch response")
    public static class CampusBasicInfoDto {
        
        @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174001")
        private UUID id;
        
        @Schema(description = "Campus code", example = "CAMP_001")
        private String code;
        
        @Schema(description = "Campus name", example = "Colegio San Patricio")
        private String name;
        
        @Schema(description = "Campus logo URL", example = "https://example.com/logo.png")
        @JsonProperty("logo_url")
        private String logoUrl;
    }
}