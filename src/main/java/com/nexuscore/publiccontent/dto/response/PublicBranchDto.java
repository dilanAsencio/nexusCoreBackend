package com.nexuscore.publiccontent.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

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
}
