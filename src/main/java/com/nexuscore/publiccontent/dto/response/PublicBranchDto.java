package com.nexuscore.publiccontent.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Public branch (campus) DTO for cross-schema listing.
 * <p>
 * Provides public information about educational institution branches/campuses
 * for display in public APIs. Contains essential location and contact
 * information without sensitive internal data.
 * </p>
 *
 * <ul>
 *   <li>Basic identification (ID, name, code)</li>
 *   <li>Contact information (phone, email)</li>
 *   <li>Location details (address, city, department)</li>
 *   <li>Geographic coordinates (latitude, longitude)</li>
 *   <li>Branch type indicator (main campus flag)</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Value
@Builder
@Schema(description = "Public branch/campus information for educational institutions")
public class PublicBranchDto {
    
    @Schema(description = "Unique identifier of the branch", example = "123e4567-e89b-12d3-a456-426614174000")
    UUID id;
    
    @Schema(description = "Name of the branch/campus", example = "Campus Principal")
    String name;
    
    @Schema(description = "Unique code for the branch", example = "CP001")
    String code;
    
    @Schema(description = "Primary phone number of the branch", example = "+57 1 234 5678")
    String phone;
    
    @Schema(description = "Primary email address of the branch", example = "info@campus.edu.co")
    String email;
    
    @Schema(description = "Full address of the branch", example = "Calle 123 #45-67, Bogotá")
    String address;
    
    @Schema(description = "City where the branch is located", example = "Bogotá")
    String city;
    
    @Schema(description = "Department/state where the branch is located", example = "Cundinamarca")
    String department;
    
    @Schema(description = "Latitude coordinate of the branch location", example = "4.6097")
    Double latitude;
    
    @Schema(description = "Longitude coordinate of the branch location", example = "-74.0817")
    Double longitude;
    
    @Schema(description = "Indicates if this is the main campus of the institution", example = "true")
    Boolean main;
    
    @Schema(description = "Indicates if the branch is currently active and operational", example = "true")
    Boolean isActive;

    @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    UUID campusId;

    @Schema(description = "Street type (e.g., Carrera, Calle, Avenida)", example = "Carrera")
    String streetType;

    @Schema(description = "Street name", example = "15")
    String streetName;

    @Schema(description = "Primary address number", example = "85")
    String numberPrimary;

    @Schema(description = "Primary address complement", example = "A")
    String complementPrimary;

    @Schema(description = "Secondary address number", example = "20")
    String numberSecondary;

    @Schema(description = "Secondary address complement", example = "Piso 3")
    String complementSecondary;

    @Schema(description = "Neighborhood where the branch is located", example = "Chapinero")
    String neighborhood;

    @Schema(description = "Array of photo URLs for the branch", example = "[\"https://example.com/photo1.jpg\"]")
    List<String> photos;

    @Schema(description = "Branch has green zones", example = "true")
    Boolean hasGreenZones;

    @Schema(description = "Branch has laboratory facilities", example = "true")
    Boolean hasLaboratory;

    @Schema(description = "Branch has sports facilities", example = "false")
    Boolean hasSportsZones;

    @Schema(description = "Complete formatted address", example = "Carrera 15 #85A-20 Piso 3, Chapinero")
    String fullAddress;

    @Schema(description = "Number of photos available", example = "3")
    Integer photoCount;

    @Schema(description = "Branch features summary", example = "[\"Green Zones\", \"Laboratory\"]")
    List<String> features;

    @Schema(description = "Branch has academic levels configured", example = "true")
    Boolean hasAcademicLevels;

    @Schema(description = "Branch has academic grades configured", example = "true")
    Boolean hasAcademicGrades;

    @Schema(description = "Number of academic levels", example = "3")
    Integer academicLevelCount;

    @Schema(description = "Number of academic grades", example = "12")
    Integer academicGradeCount;

    @Schema(description = "Basic campus information")
    CampusBasicInfo campusInfo;

    /**
     * Constructor for JSON deserialization (required for Redis cache).
     */
    @JsonCreator
    public PublicBranchDto(
            @JsonProperty("id") UUID id,
            @JsonProperty("name") String name,
            @JsonProperty("code") String code,
            @JsonProperty("phone") String phone,
            @JsonProperty("email") String email,
            @JsonProperty("address") String address,
            @JsonProperty("city") String city,
            @JsonProperty("department") String department,
            @JsonProperty("latitude") Double latitude,
            @JsonProperty("longitude") Double longitude,
            @JsonProperty("main") Boolean main,
            @JsonProperty("isActive") Boolean isActive,
            @JsonProperty("campusId") UUID campusId,
            @JsonProperty("streetType") String streetType,
            @JsonProperty("streetName") String streetName,
            @JsonProperty("numberPrimary") String numberPrimary,
            @JsonProperty("complementPrimary") String complementPrimary,
            @JsonProperty("numberSecondary") String numberSecondary,
            @JsonProperty("complementSecondary") String complementSecondary,
            @JsonProperty("neighborhood") String neighborhood,
            @JsonProperty("photos") List<String> photos,
            @JsonProperty("hasGreenZones") Boolean hasGreenZones,
            @JsonProperty("hasLaboratory") Boolean hasLaboratory,
            @JsonProperty("hasSportsZones") Boolean hasSportsZones,
            @JsonProperty("fullAddress") String fullAddress,
            @JsonProperty("photoCount") Integer photoCount,
            @JsonProperty("features") List<String> features,
            @JsonProperty("hasAcademicLevels") Boolean hasAcademicLevels,
            @JsonProperty("hasAcademicGrades") Boolean hasAcademicGrades,
            @JsonProperty("academicLevelCount") Integer academicLevelCount,
            @JsonProperty("academicGradeCount") Integer academicGradeCount,
            @JsonProperty("campusInfo") CampusBasicInfo campusInfo) {
        
        this.id = id;
        this.name = name;
        this.code = code;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.city = city;
        this.department = department;
        this.latitude = latitude;
        this.longitude = longitude;
        this.main = main;
        this.isActive = isActive;
        this.campusId = campusId;
        this.streetType = streetType;
        this.streetName = streetName;
        this.numberPrimary = numberPrimary;
        this.complementPrimary = complementPrimary;
        this.numberSecondary = numberSecondary;
        this.complementSecondary = complementSecondary;
        this.neighborhood = neighborhood;
        this.photos = photos;
        this.hasGreenZones = hasGreenZones;
        this.hasLaboratory = hasLaboratory;
        this.hasSportsZones = hasSportsZones;
        this.fullAddress = fullAddress;
        this.photoCount = photoCount;
        this.features = features;
        this.hasAcademicLevels = hasAcademicLevels;
        this.hasAcademicGrades = hasAcademicGrades;
        this.academicLevelCount = academicLevelCount;
        this.academicGradeCount = academicGradeCount;
        this.campusInfo = campusInfo;
    }

    /**
     * Basic campus information for branch response.
     */
    @Value
    @Builder
    @Schema(description = "Basic campus information")
    public static class CampusBasicInfo {
        
        @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174001")
        UUID id;
        
        @Schema(description = "Campus code", example = "CAMP_001")
        String code;
        
        @Schema(description = "Campus name", example = "Colegio San Patricio")
        String name;
        
        @Schema(description = "Campus logo URL", example = "https://example.com/logo.png")
        String logoUrl;
        
        /**
         * Constructor for JSON deserialization.
         */
        @JsonCreator
        public CampusBasicInfo(
                @JsonProperty("id") UUID id,
                @JsonProperty("code") String code,
                @JsonProperty("name") String name,
                @JsonProperty("logoUrl") String logoUrl) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.logoUrl = logoUrl;
        }
    }
}
