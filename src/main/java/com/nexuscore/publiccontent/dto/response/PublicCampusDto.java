package com.nexuscore.publiccontent.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Public campus (school/college) DTO for cross-tenant listing.
 * <p>
 * Provides public information about educational institutions (campuses/schools)
 * for display in public APIs. Contains comprehensive institutional information
 * including capacity, academic programs, and facility details without sensitive
 * internal data.
 * </p>
 *
 * <ul>
 *   <li>Basic identification (ID, code, name, legal name)</li>
 *   <li>Capacity information (maximum students, branch count)</li>
 *   <li>Academic information (languages, calendar type, gender type)</li>
 *   <li>Location details (address)</li>
 *   <li>Institutional information (mission, vision, foundation year)</li>
 *   <li>Religious affiliation</li>
 *   <li>Branding (logo URL)</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Value
@Builder
@Schema(description = "Public campus information for educational institutions")
public class PublicCampusDto {
    
    @Schema(description = "Unique identifier of the campus", example = "123e4567-e89b-12d3-a456-426614174000")
    UUID id;
    
    @Schema(description = "Unique code for the campus", example = "CP001")
    String code;
    
    @Schema(description = "Name of the campus/institution", example = "Colegio San Patricio")
    String name;
    
    @Schema(description = "Legal name of the institution", example = "Institución Educativa San Patricio Ltda.")
    String legalName;
    
    @Schema(description = "Full address of the campus", example = "Carrera 15 #123-45, Bogotá D.C.")
    String address;
    
    @Schema(description = "Maximum student capacity", example = "1000")
    Integer maxStudents;
    
    @Schema(description = "Number of branches/locations", example = "3")
    Integer branchCount;
    
    @Schema(description = "Description of the institution", example = "Institución educativa de excelencia comprometida con la formación integral")
    String description;
    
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
    
    @Schema(description = "Mission statement of the institution", example = "Formar ciudadanos integrales con valores éticos y excelencia académica")
    String mission;
    
    @Schema(description = "Vision statement of the institution", example = "Ser la institución educativa líder en Colombia para 2030")
    String vision;
    
    @Schema(description = "URL of the institution's logo", example = "https://cdn.example.com/logos/san-patricio.png")
    String logoUrl;
    
    @Schema(description = "Indicates if the campus is currently active", example = "true")
    Boolean isActive;
    
    @Schema(description = "Contact information for the campus")
    ContactInfo contactInfo;
    
    @Schema(description = "URL of a featured photo of the campus", example = "https://cdn.example.com/photos/campus-main.jpg")
    String featuredPhotoUrl;
    
    @Schema(description = "Aggregated facilities available across all branches")
    Facilities facilities;
    
    @Schema(description = "List of unique locations (cities) where the campus has branches")
    List<Location> locations;

    /**
     * Constructor for JSON deserialization (required for Redis cache).
     * <p>
     * This constructor is necessary because Lombok's @Value generates a private
     * constructor, which prevents Jackson from deserializing objects from Redis.
     * The @JsonCreator annotation tells Jackson to use this constructor, and
     * @JsonProperty annotations map JSON fields to constructor parameters.
     * </p>
     *
     * @param id unique identifier of the campus
     * @param code unique code for the campus
     * @param name name of the campus/institution
     * @param legalName legal name of the institution
     * @param address full address of the campus
     * @param maxStudents maximum student capacity
     * @param branchCount number of branches/locations
     * @param description description of the institution
     * @param foundationYear year the institution was founded
     * @param gender gender type (mixed, male, or female)
     * @param languages languages taught at the institution
     * @param religion religious affiliation if any
     * @param calendarType academic calendar type (A, B, or flexible)
     * @param mission mission statement of the institution
     * @param vision vision statement of the institution
     * @param logoUrl URL of the institution's logo
     * @param isActive indicates if the campus is active
     * @param contactInfo contact information for the campus
     * @param featuredPhotoUrl URL of a featured photo
     * @param facilities aggregated facilities from all branches
     * @param locations list of unique city locations
     */
    @JsonCreator
    public PublicCampusDto(
            @JsonProperty("id") UUID id,
            @JsonProperty("code") String code,
            @JsonProperty("name") String name,
            @JsonProperty("legalName") String legalName,
            @JsonProperty("address") String address,
            @JsonProperty("maxStudents") Integer maxStudents,
            @JsonProperty("branchCount") Integer branchCount,
            @JsonProperty("description") String description,
            @JsonProperty("foundationYear") Integer foundationYear,
            @JsonProperty("gender") String gender,
            @JsonProperty("languages") List<String> languages,
            @JsonProperty("religion") String religion,
            @JsonProperty("calendarType") String calendarType,
            @JsonProperty("mission") String mission,
            @JsonProperty("vision") String vision,
            @JsonProperty("logoUrl") String logoUrl,
            @JsonProperty("isActive") Boolean isActive,
            @JsonProperty("contactInfo") ContactInfo contactInfo,
            @JsonProperty("featuredPhotoUrl") String featuredPhotoUrl,
            @JsonProperty("facilities") Facilities facilities,
            @JsonProperty("locations") List<Location> locations) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.legalName = legalName;
        this.address = address;
        this.maxStudents = maxStudents;
        this.branchCount = branchCount;
        this.description = description;
        this.foundationYear = foundationYear;
        this.gender = gender;
        this.languages = languages;
        this.religion = religion;
        this.calendarType = calendarType;
        this.mission = mission;
        this.vision = vision;
        this.logoUrl = logoUrl;
        this.isActive = isActive;
        this.contactInfo = contactInfo;
        this.featuredPhotoUrl = featuredPhotoUrl;
        this.facilities = facilities;
        this.locations = locations;
    }
    
    /**
     * Contact information for a campus.
     * <p>
     * Provides phone, email, and website contact details.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Contact information")
    public static class ContactInfo {
        
        @Schema(description = "Contact phone number", example = "+57 300 555 1234")
        String phone;
        
        @Schema(description = "Contact email address", example = "info@campus.edu.co")
        String email;
        
        @Schema(description = "Institution website URL", example = "https://www.campus.edu.co")
        String website;
        
        @JsonCreator
        public ContactInfo(
                @JsonProperty("phone") String phone,
                @JsonProperty("email") String email,
                @JsonProperty("website") String website) {
            this.phone = phone;
            this.email = email;
            this.website = website;
        }
    }
    
    /**
     * Aggregated facilities information from all branches.
     * <p>
     * If ANY branch has a facility, it's considered available for the campus.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Aggregated facilities information")
    public static class Facilities {
        
        @Schema(description = "Has green zones in at least one branch", example = "true")
        Boolean hasGreenZones;
        
        @Schema(description = "Has laboratory in at least one branch", example = "true")
        Boolean hasLaboratory;
        
        @Schema(description = "Has sports zones in at least one branch", example = "true")
        Boolean hasSportsZones;
        
        @JsonCreator
        public Facilities(
                @JsonProperty("hasGreenZones") Boolean hasGreenZones,
                @JsonProperty("hasLaboratory") Boolean hasLaboratory,
                @JsonProperty("hasSportsZones") Boolean hasSportsZones) {
            this.hasGreenZones = hasGreenZones;
            this.hasLaboratory = hasLaboratory;
            this.hasSportsZones = hasSportsZones;
        }
    }
    
    /**
     * Location information (city and department).
     * <p>
     * Represents a unique location where the campus has branches.
     * </p>
     */
    @Value
    @Builder
    @Schema(description = "Location information")
    public static class Location {
        
        @Schema(description = "City name", example = "Bogotá")
        String city;
        
        @Schema(description = "Department/state name", example = "Cundinamarca")
        String department;
        
        @Schema(description = "Neighborhood name if available", example = "Chapinero")
        String neighborhood;
        
        @JsonCreator
        public Location(
                @JsonProperty("city") String city,
                @JsonProperty("department") String department,
                @JsonProperty("neighborhood") String neighborhood) {
            this.city = city;
            this.department = department;
            this.neighborhood = neighborhood;
        }
    }
}

