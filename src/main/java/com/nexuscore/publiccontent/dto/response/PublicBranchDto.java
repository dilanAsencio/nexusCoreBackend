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
    
    @Schema(description = "Latitude coordinate of the branch location", example = "4.6097")
    Double latitude;
    
    @Schema(description = "Longitude coordinate of the branch location", example = "-74.0817")
    Double longitude;
    
    @Schema(description = "Indicates if this is the main campus of the institution", example = "true")
    Boolean main;
    
    @Schema(description = "Indicates if the branch is currently active and operational", example = "true")
    Boolean isActive;
    
    @Schema(description = "Complete structured address information")
    AddressInfo addressInfo;
    
    @Schema(description = "Physical facilities available at this branch")
    FacilitiesInfo facilities;

    @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    UUID campusId;

    @Schema(description = "Array of photo URLs for the branch", example = "[\"https://example.com/photo1.jpg\"]")
    List<String> photos;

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
            @JsonProperty("latitude") Double latitude,
            @JsonProperty("longitude") Double longitude,
            @JsonProperty("main") Boolean main,
            @JsonProperty("isActive") Boolean isActive,
            @JsonProperty("addressInfo") AddressInfo addressInfo,
            @JsonProperty("facilities") FacilitiesInfo facilities,
            @JsonProperty("campusId") UUID campusId,
            @JsonProperty("photos") List<String> photos,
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
        this.latitude = latitude;
        this.longitude = longitude;
        this.main = main;
        this.isActive = isActive;
        this.addressInfo = addressInfo;
        this.facilities = facilities;
        this.campusId = campusId;
        this.photos = photos;
        this.hasAcademicLevels = hasAcademicLevels;
        this.hasAcademicGrades = hasAcademicGrades;
        this.academicLevelCount = academicLevelCount;
        this.academicGradeCount = academicGradeCount;
        this.campusInfo = campusInfo;
    }

    /**
     * Enriched campus information for branch response.
     * <p>
     * Provides comprehensive campus context including institutional details,
     * capacity, and academic information.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Enriched campus information")
    public static class CampusBasicInfo {
        
        @Schema(description = "Campus unique identifier", example = "123e4567-e89b-12d3-a456-426614174001")
        UUID id;
        
        @Schema(description = "Campus code", example = "CAMP_001")
        String code;
        
        @Schema(description = "Campus name", example = "Colegio San Patricio")
        String name;
        
        @Schema(description = "Legal name of the institution", example = "Institución Educativa San Patricio Ltda.")
        String legalName;
        
        @Schema(description = "Campus description", example = "Leading educational institution with 20+ years of experience")
        String description;
        
        @Schema(description = "Campus logo URL", example = "https://example.com/logo.png")
        String logoUrl;
        
        @Schema(description = "Year the institution was founded", example = "2020")
        Integer foundationYear;
        
        @Schema(description = "Gender type: mixed, male, or female", example = "mixed")
        String gender;
        
        @Schema(description = "Languages taught at the institution", example = "[\"Spanish\", \"English\"]")
        List<String> languages;
        
        @Schema(description = "Religious affiliation if any", example = "Catholic")
        String religion;
        
        @Schema(description = "Academic calendar type: A, B, or flexible", example = "A")
        String calendarType;
        
        @Schema(description = "Maximum student capacity", example = "1000")
        Integer maxStudents;
        
        @Schema(description = "Total number of branches", example = "5")
        Integer branchCount;
        
        /**
         * Constructor for JSON deserialization.
         */
        @JsonCreator
        public CampusBasicInfo(
                @JsonProperty("id") UUID id,
                @JsonProperty("code") String code,
                @JsonProperty("name") String name,
                @JsonProperty("legalName") String legalName,
                @JsonProperty("description") String description,
                @JsonProperty("logoUrl") String logoUrl,
                @JsonProperty("foundationYear") Integer foundationYear,
                @JsonProperty("gender") String gender,
                @JsonProperty("languages") List<String> languages,
                @JsonProperty("religion") String religion,
                @JsonProperty("calendarType") String calendarType,
                @JsonProperty("maxStudents") Integer maxStudents,
                @JsonProperty("branchCount") Integer branchCount) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.legalName = legalName;
            this.description = description;
            this.logoUrl = logoUrl;
            this.foundationYear = foundationYear;
            this.gender = gender;
            this.languages = languages;
            this.religion = religion;
            this.calendarType = calendarType;
            this.maxStudents = maxStudents;
            this.branchCount = branchCount;
        }
    }
    
    /**
     * Structured address information for a branch.
     * <p>
     * Contains all address components including a pre-formatted full address string.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Structured address information")
    public static class AddressInfo {
        
        @Schema(description = "Street type (Calle, Carrera, Avenida, etc.)", example = "Carrera")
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
        
        @Schema(description = "Neighborhood", example = "Chapinero")
        String neighborhood;
        
        @Schema(description = "City", example = "Bogotá")
        String city;
        
        @Schema(description = "Department/state", example = "Cundinamarca")
        String department;
        
        @Schema(description = "Complete formatted address", example = "Carrera 15 #85A-20 Piso 3, Chapinero, Bogotá, Cundinamarca")
        String fullAddress;
        
        /**
         * Constructor for JSON deserialization.
         */
        @JsonCreator
        public AddressInfo(
                @JsonProperty("streetType") String streetType,
                @JsonProperty("streetName") String streetName,
                @JsonProperty("numberPrimary") String numberPrimary,
                @JsonProperty("complementPrimary") String complementPrimary,
                @JsonProperty("numberSecondary") String numberSecondary,
                @JsonProperty("complementSecondary") String complementSecondary,
                @JsonProperty("neighborhood") String neighborhood,
                @JsonProperty("city") String city,
                @JsonProperty("department") String department,
                @JsonProperty("fullAddress") String fullAddress) {
            this.streetType = streetType;
            this.streetName = streetName;
            this.numberPrimary = numberPrimary;
            this.complementPrimary = complementPrimary;
            this.numberSecondary = numberSecondary;
            this.complementSecondary = complementSecondary;
            this.neighborhood = neighborhood;
            this.city = city;
            this.department = department;
            this.fullAddress = fullAddress;
        }
    }
    
    /**
     * Physical facilities information for a branch.
     * <p>
     * Indicates which facilities are available at this specific branch.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Physical facilities information")
    public static class FacilitiesInfo {
        
        @Schema(description = "Has green zones", example = "true")
        Boolean hasGreenZones;
        
        @Schema(description = "Has laboratory facilities", example = "true")
        Boolean hasLaboratory;
        
        @Schema(description = "Has sports facilities", example = "true")
        Boolean hasSportsZones;
        
        /**
         * Constructor for JSON deserialization.
         */
        @JsonCreator
        public FacilitiesInfo(
                @JsonProperty("hasGreenZones") Boolean hasGreenZones,
                @JsonProperty("hasLaboratory") Boolean hasLaboratory,
                @JsonProperty("hasSportsZones") Boolean hasSportsZones) {
            this.hasGreenZones = hasGreenZones;
            this.hasLaboratory = hasLaboratory;
            this.hasSportsZones = hasSportsZones;
        }
    }
}
