package com.nexuscore.publiccontent.dto.response;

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
}

