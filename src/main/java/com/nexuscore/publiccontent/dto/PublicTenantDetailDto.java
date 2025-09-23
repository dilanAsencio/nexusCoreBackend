package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * DTO for detailed educational institution information in public API.
 * 
 * This DTO provides comprehensive information about educational institutions
 * for public display, including cross-schema data and rich multimedia content.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Detailed information about an educational institution for public display")
public class PublicTenantDetailDto {

    @Schema(
        description = "Unique identifier of the educational institution", 
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    @JsonProperty("id")
    private UUID id;

    @Schema(
        description = "Unique subdomain identifier", 
        example = "colegio-san-patricio",
        required = true
    )
    @JsonProperty("subdomain")
    private String subdomain;

    @Schema(
        description = "System internal name", 
        example = "Colegio San Patricio SAS"
    )
    @JsonProperty("system_name")
    private String systemName;

    @Schema(
        description = "Official display name of the institution", 
        example = "Colegio San Patricio",
        required = true
    )
    @JsonProperty("display_name")
    private String displayName;

    @Schema(
        description = "Complete description of the institution", 
        example = "El Colegio San Patricio es una institución educativa católica con más de 50 años de tradición académica..."
    )
    @JsonProperty("description")
    private String description;

    @Schema(
        description = "Mission statement of the institution"
    )
    @JsonProperty("mission")
    private String mission;

    @Schema(
        description = "Vision statement of the institution"
    )
    @JsonProperty("vision")
    private String vision;

    @Schema(
        description = "Core values of the institution"
    )
    @JsonProperty("values")
    private List<String> values;

    @Schema(
        description = "Educational levels offered (computed from branches)", 
        example = "[\"Preescolar\", \"Primaria\", \"Secundaria\", \"Media\"]",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("educational_levels")
    private List<String> educationalLevels;

    @Schema(
        description = "Institution's main logo URL", 
        example = "https://images.nexuscore.com/logos/colegio-san-patricio.png"
    )
    @JsonProperty("logo_url")
    private String logoUrl;

    @Schema(
        description = "Cover image URL for institution profile", 
        example = "https://images.nexuscore.com/covers/colegio-san-patricio-cover.jpg"
    )
    @JsonProperty("cover_image_url")
    private String coverImageUrl;

    @Schema(
        description = "Gallery of institution images"
    )
    @JsonProperty("gallery_images")
    @Builder.Default
    private List<String> galleryImages = new ArrayList<>();

    @Schema(
        description = "Virtual tour URL or video", 
        example = "https://virtualtour.colegiosanpatricio.edu.co"
    )
    @JsonProperty("virtual_tour_url")
    private String virtualTourUrl;

    @Schema(
        description = "Promotional video URL", 
        example = "https://youtube.com/watch?v=abc123"
    )
    @JsonProperty("promotional_video_url")
    private String promotionalVideoUrl;

    @Schema(
        description = "Department/State", 
        example = "Bogotá D.C."
    )
    @JsonProperty("department")
    private String department;

    @Schema(
        description = "City", 
        example = "Bogotá"
    )
    @JsonProperty("city")
    private String city;

    @Schema(
        description = "Full formatted location", 
        example = "Bogotá, Bogotá D.C.",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("full_location")
    private String fullLocation;

    @Schema(
        description = "Detailed address information"
    )
    @JsonProperty("address_summary")
    private String addressSummary;

    @Schema(
        description = "Neighborhood or zone", 
        example = "Zona Rosa, Chapinero"
    )
    @JsonProperty("neighborhood")
    private String neighborhood;

    @Schema(
        description = "Geographic coordinates for maps"
    )
    @JsonProperty("coordinates")
    private CoordinatesDto coordinates;

    @Schema(
        description = "Transportation access information"
    )
    @JsonProperty("transportation_info")
    private String transportationInfo;

    @Schema(
        description = "Main contact phone number", 
        example = "+57 (1) 234-5678"
    )
    @JsonProperty("contact_phone")
    private String contactPhone;

    @Schema(
        description = "Alternative phone numbers"
    )
    @JsonProperty("additional_phones")
    private List<String> additionalPhones;

    @Schema(
        description = "General contact email", 
        example = "info@colegiosanpatricio.edu.co"
    )
    @JsonProperty("contact_email")
    private String contactEmail;

    @Schema(
        description = "Admissions specific email", 
        example = "admisiones@colegiosanpatricio.edu.co"
    )
    @JsonProperty("admissions_email")
    private String admissionsEmail;

    @Schema(
        description = "WhatsApp contact number", 
        example = "+57 300 123 4567"
    )
    @JsonProperty("whatsapp_number")
    private String whatsappNumber;

    @Schema(
        description = "Office hours information"
    )
    @JsonProperty("office_hours")
    private OfficeHoursDto officeHours;

    @Schema(
        description = "Social media links"
    )
    @JsonProperty("social_media")
    private SocialMediaDto socialMedia;

    @Schema(
        description = "Institution's official website", 
        example = "https://colegiosanpatricio.edu.co"
    )
    @JsonProperty("website_url")
    private String websiteUrl;

    @Schema(
        description = "Online admission portal URL", 
        example = "https://admisiones.colegiosanpatricio.edu.co"
    )
    @JsonProperty("admission_portal_url")
    private String admissionPortalUrl;

    @Schema(
        description = "Student/parent portal URL", 
        example = "https://padres.colegiosanpatricio.edu.co"
    )
    @JsonProperty("parent_portal_url")
    private String parentPortalUrl;

    @Schema(
        description = "Calendar of important dates and events"
    )
    @JsonProperty("academic_calendar_url")
    private String academicCalendarUrl;

    @Schema(
        description = "Academic programs offered"
    )
    @JsonProperty("academic_programs")
    private List<AcademicProgramDto> academicPrograms;

    @Schema(
        description = "Special methodologies or educational approaches"
    )
    @JsonProperty("methodologies")
    private List<String> methodologies;

    @Schema(
        description = "Languages taught", 
        example = "[\"Español\", \"Inglés\", \"Francés\"]"
    )
    @JsonProperty("languages")
    private List<String> languages;

    @Schema(
        description = "Certifications and accreditations"
    )
    @JsonProperty("certifications")
    private List<String> certifications;

    @Schema(
        description = "Awards and recognitions received"
    )
    @JsonProperty("awards")
    private List<AwardDto> awards;

    @Schema(
        description = "Student capacity information"
    )
    @JsonProperty("capacity_info")
    private CapacityInfoDto capacityInfo;

    @Schema(
        description = "Available facilities and services"
    )
    @JsonProperty("facilities")
    private List<FacilityDto> facilities;

    @Schema(
        description = "Extracurricular activities offered"
    )
    @JsonProperty("extracurricular_activities")
    private List<String> extracurricularActivities;

    @Schema(
        description = "Transportation services information"
    )
    @JsonProperty("transportation_service")
    private TransportationServiceDto transportationService;

    @Schema(
        description = "Food services information"
    )
    @JsonProperty("food_service")
    private FoodServiceDto foodService;

    @Schema(
        description = "Technology and digital resources"
    )
    @JsonProperty("technology_resources")
    private List<String> technologyResources;

    @Schema(
        description = "Subscription plan type", 
        allowableValues = {"Bronce", "Plata", "Oro"}
    )
    @JsonProperty("plan_type")
    private String planType;

    @Schema(
        description = "Whether institution is featured"
    )
    @JsonProperty("is_featured")
    private Boolean isFeatured;

    @Schema(
        description = "Institution status", 
        allowableValues = {"active", "inactive", "maintenance"}
    )
    @JsonProperty("status")
    private String status;

    @Schema(
        description = "When this information was last updated"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("last_updated")
    private LocalDateTime lastUpdated;

    @Schema(
        description = "Profile completeness percentage (computed field)", 
        example = "85.5",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("profile_completeness")
    private Double profileCompleteness;

    @Schema(
        description = "Admission process information"
    )
    @JsonProperty("admission_info")
    private AdmissionInfoDto admissionInfo;

    @Schema(
        description = "Tuition and fees information"
    )
    @JsonProperty("tuition_info")
    private TuitionInfoDto tuitionInfo;

    @Schema(
        description = "Scholarship opportunities available"
    )
    @JsonProperty("scholarships")
    private List<ScholarshipDto> scholarships;

    @Schema(
        description = "Required documents for admission"
    )
    @JsonProperty("required_documents")
    private List<String> requiredDocuments;

    @Schema(
        description = "Important admission dates"
    )
    @JsonProperty("admission_calendar")
    private AdmissionCalendarDto admissionCalendar;

    @Schema(
        description = "Campus/branch locations (from cross-schema query)", 
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("campuses")
    private List<CampusDto> campuses;

    @Schema(
        description = "Main campus information (computed field)", 
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("main_campus")
    private CampusDto mainCampus;

    @Schema(
        description = "Total number of campuses", 
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("campus_count")
    private Integer campusCount;

    /*
     * NESTED DTOs
     */
    
    /**
     * Geographic coordinates for maps and location services
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Geographic coordinates")
    public static class CoordinatesDto {
        @Schema(description = "Latitude", example = "4.6097102")
        @JsonProperty("latitude")
        private Double latitude;
        
        @Schema(description = "Longitude", example = "-74.0817500")
        @JsonProperty("longitude")
        private Double longitude;
    }

    /**
     * Office hours information for contact and visits
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Office hours information")
    public static class OfficeHoursDto {
        @Schema(description = "Weekday hours", example = "Lunes a Viernes: 7:00 AM - 4:00 PM")
        @JsonProperty("weekdays")
        private String weekdays;
        
        @Schema(description = "Saturday hours", example = "Sábados: 8:00 AM - 12:00 PM")
        @JsonProperty("saturday")
        private String saturday;
        
        @Schema(description = "Special notes about hours")
        @JsonProperty("notes")
        private String notes;
    }

    /**
     * Social media links and profiles
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Social media links")
    public static class SocialMediaDto {
        @Schema(description = "Facebook page URL")
        @JsonProperty("facebook")
        private String facebook;
        
        @Schema(description = "Instagram profile URL")
        @JsonProperty("instagram")
        private String instagram;
        
        @Schema(description = "Twitter profile URL")
        @JsonProperty("twitter")
        private String twitter;
        
        @Schema(description = "YouTube channel URL")
        @JsonProperty("youtube")
        private String youtube;
        
        @Schema(description = "LinkedIn profile URL")
        @JsonProperty("linkedin")
        private String linkedin;
    }

    /**
     * Academic program information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Academic program information")
    public static class AcademicProgramDto {
        @Schema(description = "Program name", example = "Bachillerato Internacional")
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Program description")
        @JsonProperty("description")
        private String description;
        
        @Schema(description = "Age range", example = "3-18 años")
        @JsonProperty("age_range")
        private String ageRange;
        
        @Schema(description = "Program duration", example = "K5 - 12th Grade")
        @JsonProperty("duration")
        private String duration;
    }

    /**
     * Student capacity and enrollment information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Student capacity information")
    public static class CapacityInfoDto {
        @Schema(description = "Total student capacity", example = "1200")
        @JsonProperty("total_capacity")
        private Integer totalCapacity;
        
        @Schema(description = "Current enrollment", example = "980")
        @JsonProperty("current_enrollment")
        private Integer currentEnrollment;
        
        @Schema(description = "Average class size", example = "25")
        @JsonProperty("average_class_size")
        private Integer averageClassSize;
        
        @Schema(description = "Student-teacher ratio", example = "15:1")
        @JsonProperty("student_teacher_ratio")
        private String studentTeacherRatio;
    }

    /**
     * Facility or service information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Facility information")
    public static class FacilityDto {
        @Schema(description = "Facility name", example = "Laboratorio de Ciencias")
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Facility description")
        @JsonProperty("description")
        private String description;
        
        @Schema(description = "Facility category", example = "academic")
        @JsonProperty("category")
        private String category;
        
        @Schema(description = "Image URLs of the facility")
        @JsonProperty("images")
        private List<String> images;
    }

    /**
     * Campus or branch location information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Campus information")
    public static class CampusDto {
        @Schema(description = "Campus ID")
        @JsonProperty("id")
        private UUID id;
        
        @Schema(description = "Campus name", example = "Sede Principal")
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Campus address")
        @JsonProperty("address")
        private String address;
        
        @Schema(description = "Whether this is the main campus")
        @JsonProperty("is_main")
        private Boolean isMain;
        
        @Schema(description = "Academic levels available in this campus")
        @JsonProperty("academic_levels")
        private List<String> academicLevels;
        
        @Schema(description = "Campus coordinates")
        @JsonProperty("coordinates")
        private CoordinatesDto coordinates;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Award information")
    public static class AwardDto {
        @JsonProperty("name")
        private String name;
        @JsonProperty("year")
        private Integer year;
        @JsonProperty("description")
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Transportation service information")
    public static class TransportationServiceDto {
        @JsonProperty("available")
        private Boolean available;
        @JsonProperty("description")
        private String description;
        @JsonProperty("routes")
        private List<String> routes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Food service information")
    public static class FoodServiceDto {
        @JsonProperty("available")
        private Boolean available;
        @JsonProperty("description")
        private String description;
        @JsonProperty("meal_plans")
        private List<String> mealPlans;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Admission information")
    public static class AdmissionInfoDto {
        @JsonProperty("process_description")
        private String processDescription;
        @JsonProperty("requirements")
        private List<String> requirements;
        @JsonProperty("deadlines")
        private Map<String, String> deadlines;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Tuition information")
    public static class TuitionInfoDto {
        @JsonProperty("annual_tuition")
        private Double annualTuition;
        @JsonProperty("payment_plans")
        private List<String> paymentPlans;
        @JsonProperty("additional_fees")
        private List<String> additionalFees;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Scholarship information")
    public static class ScholarshipDto {
        @JsonProperty("name")
        private String name;
        @JsonProperty("description")
        private String description;
        @JsonProperty("percentage")
        private Double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Admission calendar")
    public static class AdmissionCalendarDto {
        @JsonProperty("application_deadline")
        private String applicationDeadline;
        @JsonProperty("interview_dates")
        private List<String> interviewDates;
        @JsonProperty("results_date")
        private String resultsDate;
    }

    /*
     * MAPPING METHODS FROM ENTITY
     */
    
    /**
     * Create DTO from public search entity
     */
    public static PublicTenantDetailDto fromSearchEntity(
            com.nexuscore.publiccontent.model.PublicTenantSearch searchEntity) {
        
        if (searchEntity == null) return null;
        
        return PublicTenantDetailDto.builder()
                .id(searchEntity.getId())
                .subdomain(searchEntity.getSubdomain())
                .systemName(searchEntity.getName())
                .displayName(searchEntity.getEffectiveName())
                .description(searchEntity.getPublicDescription())
                .logoUrl(searchEntity.getLogoUrl())
                .websiteUrl(searchEntity.getWebsiteUrl())
                .department(searchEntity.getDepartment())
                .city(searchEntity.getCity())
                .fullLocation(searchEntity.getFullLocation())
                .addressSummary(searchEntity.getAddressSummary())
                .contactPhone(searchEntity.getContactPhone())
                .contactEmail(searchEntity.getContactEmail())
                .planType(searchEntity.getPlanType())
                .isFeatured(searchEntity.getIsFeatured())
                .status(searchEntity.getIsActive() ? "active" : "inactive")
                .lastUpdated(searchEntity.getLastUpdated())
                .profileCompleteness(calculateProfileCompleteness(searchEntity))
                .build();
    }

    /**
     * Enrich DTO with campus information (cross-schema)
     */
    public static PublicTenantDetailDto enrichWithCampusInfo(
            PublicTenantDetailDto dto, 
            List<CampusDto> campuses) {
        
        if (dto == null) return null;
        
        dto.setCampuses(campuses != null ? campuses : new ArrayList<>());
        dto.setCampusCount(campuses != null ? campuses.size() : 0);
        
        if (campuses != null) {
            dto.setMainCampus(campuses.stream()
                    .filter(c -> Boolean.TRUE.equals(c.getIsMain()))
                    .findFirst()
                    .orElse(campuses.isEmpty() ? null : campuses.get(0)));
            
            Set<String> allLevels = new HashSet<>();
            campuses.forEach(campus -> {
                if (campus.getAcademicLevels() != null) {
                    allLevels.addAll(campus.getAcademicLevels());
                }
            });
            dto.setEducationalLevels(new ArrayList<>(allLevels));
        }
        
        return dto;
    }

    /**
     * Create complete DTO with all information (main method)
     */
    public static PublicTenantDetailDto createComplete(
            com.nexuscore.publiccontent.model.PublicTenantSearch searchEntity,
            List<CampusDto> campuses,
            Map<String, Object> additionalInfo) {
        
        PublicTenantDetailDto dto = fromSearchEntity(searchEntity);
        
        dto = enrichWithCampusInfo(dto, campuses);
        
        if (additionalInfo != null) {
            enrichWithAdditionalInfo(dto, additionalInfo);
        }
        
        return dto;
    }

    /**
     * Enrich with additional information from tenant config
     */
    private static void enrichWithAdditionalInfo(
            PublicTenantDetailDto dto, 
            Map<String, Object> additionalInfo) {

        
        if (additionalInfo.containsKey("mission")) {
            dto.setMission((String) additionalInfo.get("mission"));
        }
        
        if (additionalInfo.containsKey("vision")) {
            dto.setVision((String) additionalInfo.get("vision"));
        }
        
        if (additionalInfo.containsKey("values")) {
            @SuppressWarnings("unchecked")
            List<String> values = (List<String>) additionalInfo.get("values");
            dto.setValues(values);
        }
        
    }

    /*
     * CALCULATION AND VALIDATION METHODS
     */
    
    /**
     * Calculate profile completeness percentage
     */
    private static Double calculateProfileCompleteness(
            com.nexuscore.publiccontent.model.PublicTenantSearch entity) {
        
        int totalFields = 12;
        int completedFields = 0;
        
        if (entity.getEffectiveName() != null && !entity.getEffectiveName().isEmpty()) completedFields++;
        if (entity.getPublicDescription() != null && !entity.getPublicDescription().isEmpty()) completedFields++;
        if (entity.getLogoUrl() != null && !entity.getLogoUrl().isEmpty()) completedFields++;
        if (entity.getWebsiteUrl() != null && !entity.getWebsiteUrl().isEmpty()) completedFields++;
        if (entity.getCity() != null && !entity.getCity().isEmpty()) completedFields++;
        if (entity.getDepartment() != null && !entity.getDepartment().isEmpty()) completedFields++;
        if (entity.getAddressSummary() != null && !entity.getAddressSummary().isEmpty()) completedFields++;
        if (entity.getContactPhone() != null && !entity.getContactPhone().isEmpty()) completedFields++;
        if (entity.getContactEmail() != null && !entity.getContactEmail().isEmpty()) completedFields++;
        
        completedFields += 3;
        
        return Math.round((completedFields * 100.0 / totalFields) * 10.0) / 10.0;
    }

    /**
     * Check if has complete information for display
     */
    public boolean hasCompleteInformation() {
        return profileCompleteness != null && profileCompleteness >= 70.0;
    }

    /**
     * Check if has multimedia content
     */
    public boolean hasMultimediaContent() {
        return (logoUrl != null && !logoUrl.isEmpty()) ||
               (coverImageUrl != null && !coverImageUrl.isEmpty()) ||
               (galleryImages != null && !galleryImages.isEmpty()) ||
               (virtualTourUrl != null && !virtualTourUrl.isEmpty()) ||
               (promotionalVideoUrl != null && !promotionalVideoUrl.isEmpty());
    }

    /**
     * Check if has admission information
     */
    public boolean hasAdmissionInformation() {
        return admissionInfo != null || 
               admissionPortalUrl != null || 
               (requiredDocuments != null && !requiredDocuments.isEmpty());
    }

    /**
     * Get primary contact information
     */
    public String getPrimaryContactInfo() {
        if (contactPhone != null && contactEmail != null) {
            return contactPhone + " | " + contactEmail;
        } else if (contactPhone != null) {
            return contactPhone;
        } else if (contactEmail != null) {
            return contactEmail;
        }
        return "Información de contacto no disponible";
    }
}
