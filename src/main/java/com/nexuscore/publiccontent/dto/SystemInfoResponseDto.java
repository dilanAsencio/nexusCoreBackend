package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * DTO for general system information in public API.
 * 
 * This DTO provides comprehensive system information including organization details,
 * contact information, technical specifications, and operational statistics.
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
@Schema(description = "General system information for public display")
public class SystemInfoResponseDto {

    @Schema(
        description = "System name", 
        example = "NexusCore Académico",
        required = true
    )
    @JsonProperty("system_name")
    private String systemName;

    @Schema(
        description = "System version", 
        example = "2.1.0"
    )
    @JsonProperty("version")
    private String version;

    @Schema(
        description = "Brief system description", 
        example = "Comprehensive academic management platform for educational institutions"
    )
    @JsonProperty("description")
    private String description;

    @Schema(
        description = "System tagline or slogan", 
        example = "Transforming Education Through Technology"
    )
    @JsonProperty("tagline")
    private String tagline;

    @Schema(
        description = "Current system status", 
        example = "operational",
        allowableValues = {"operational", "maintenance", "limited", "offline"}
    )
    @JsonProperty("status")
    private String status;

    @Schema(
        description = "System uptime information", 
        example = "99.9% uptime in the last 30 days"
    )
    @JsonProperty("uptime_info")
    private String uptimeInfo;

    @Schema(
        description = "Company or organization name", 
        example = "NexusCore Technologies"
    )
    @JsonProperty("organization_name")
    private String organizationName;

    @Schema(
        description = "Organization description", 
        example = "Leading provider of educational technology solutions in Latin America"
    )
    @JsonProperty("organization_description")
    private String organizationDescription;

    @Schema(
        description = "Year the organization was founded", 
        example = "2020"
    )
    @JsonProperty("founded_year")
    private Integer foundedYear;

    @Schema(
        description = "Organization's mission statement"
    )
    @JsonProperty("mission_statement")
    private String missionStatement;

    @Schema(
        description = "Countries where the system is available"
    )
    @JsonProperty("available_countries")
    @Builder.Default
    private List<String> availableCountries = new ArrayList<>();

    @Schema(
        description = "General contact email", 
        example = "info@nexuscore.com"
    )
    @JsonProperty("contact_email")
    private String contactEmail;

    @Schema(
        description = "Support email", 
        example = "support@nexuscore.com"
    )
    @JsonProperty("support_email")
    private String supportEmail;

    @Schema(
        description = "Sales contact email", 
        example = "sales@nexuscore.com"
    )
    @JsonProperty("sales_email")
    private String salesEmail;

    @Schema(
        description = "Main phone number", 
        example = "+57 (1) 234-5678"
    )
    @JsonProperty("phone_number")
    private String phoneNumber;

    @Schema(
        description = "WhatsApp contact number", 
        example = "+57 300 123 4567"
    )
    @JsonProperty("whatsapp_number")
    private String whatsappNumber;

    @Schema(
        description = "Physical address"
    )
    @JsonProperty("address")
    private AddressDto address;

    @Schema(
        description = "Office hours information"
    )
    @JsonProperty("office_hours")
    private OfficeHoursDto officeHours;

    @Schema(
        description = "Main website URL", 
        example = "https://nexuscore.com"
    )
    @JsonProperty("website_url")
    private String websiteUrl;

    @Schema(
        description = "Documentation URL", 
        example = "https://docs.nexuscore.com"
    )
    @JsonProperty("documentation_url")
    private String documentationUrl;

    @Schema(
        description = "Support center URL", 
        example = "https://support.nexuscore.com"
    )
    @JsonProperty("support_center_url")
    private String supportCenterUrl;

    @Schema(
        description = "Blog or news URL", 
        example = "https://blog.nexuscore.com"
    )
    @JsonProperty("blog_url")
    private String blogUrl;

    @Schema(
        description = "Terms of service URL", 
        example = "https://nexuscore.com/terms"
    )
    @JsonProperty("terms_url")
    private String termsUrl;

    @Schema(
        description = "Privacy policy URL", 
        example = "https://nexuscore.com/privacy"
    )
    @JsonProperty("privacy_url")
    private String privacyUrl;

    @Schema(
        description = "API documentation URL", 
        example = "https://api.nexuscore.com/docs"
    )
    @JsonProperty("api_docs_url")
    private String apiDocsUrl;

    @Schema(
        description = "Social media links"
    )
    @JsonProperty("social_media")
    private SocialMediaDto socialMedia;

    @Schema(
        description = "Total number of registered institutions", 
        example = "500"
    )
    @JsonProperty("total_institutions")
    private Integer totalInstitutions;

    @Schema(
        description = "Total number of active students", 
        example = "150000"
    )
    @JsonProperty("total_students")
    private Integer totalStudents;

    @Schema(
        description = "Number of countries served", 
        example = "8"
    )
    @JsonProperty("countries_served")
    private Integer countriesServed;

    @Schema(
        description = "Years of operation", 
        example = "4"
    )
    @JsonProperty("years_of_operation")
    private Integer yearsOfOperation;

    @Schema(
        description = "System reliability percentage", 
        example = "99.9"
    )
    @JsonProperty("reliability_percentage")
    private Double reliabilityPercentage;

    @Schema(
        description = "Last system update date"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("last_update")
    private LocalDateTime lastUpdate;

    @Schema(
        description = "Available system modules"
    )
    @JsonProperty("available_modules")
    @Builder.Default
    private List<ModuleInfoDto> availableModules = new ArrayList<>();

    @Schema(
        description = "Key system features"
    )
    @JsonProperty("key_features")
    @Builder.Default
    private List<String> keyFeatures = new ArrayList<>();

    @Schema(
        description = "Supported languages"
    )
    @JsonProperty("supported_languages")
    @Builder.Default
    private List<LanguageDto> supportedLanguages = new ArrayList<>();

    @Schema(
        description = "Integration capabilities"
    )
    @JsonProperty("integrations")
    @Builder.Default
    private List<String> integrations = new ArrayList<>();

    @Schema(
        description = "Security certifications"
    )
    @JsonProperty("security_certifications")
    @Builder.Default
    private List<String> securityCertifications = new ArrayList<>();

    @Schema(
        description = "API version", 
        example = "v1.0"
    )
    @JsonProperty("api_version")
    private String apiVersion;

    @Schema(
        description = "Minimum supported browser versions"
    )
    @JsonProperty("browser_requirements")
    private BrowserRequirementsDto browserRequirements;

    @Schema(
        description = "System timezone", 
        example = "America/Bogota"
    )
    @JsonProperty("system_timezone")
    private String systemTimezone;

    @Schema(
        description = "Default currency", 
        example = "COP"
    )
    @JsonProperty("default_currency")
    private String defaultCurrency;

    @Schema(
        description = "Rate limiting information for public APIs"
    )
    @JsonProperty("rate_limits")
    private RateLimitsDto rateLimits;

    @Schema(
        description = "Maintenance windows information"
    )
    @JsonProperty("maintenance_schedule")
    private MaintenanceScheduleDto maintenanceSchedule;

    /*
     * NESTED DTOs
     */
    
    /**
     * Physical address information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Physical address information")
    public static class AddressDto {
        @Schema(description = "Street address", example = "Carrera 15 #93-47")
        @JsonProperty("street")
        private String street;
        
        @Schema(description = "City", example = "Bogotá")
        @JsonProperty("city")
        private String city;
        
        @Schema(description = "State or department", example = "Bogotá D.C.")
        @JsonProperty("state")
        private String state;
        
        @Schema(description = "Postal code", example = "110221")
        @JsonProperty("postal_code")
        private String postalCode;
        
        @Schema(description = "Country", example = "Colombia")
        @JsonProperty("country")
        private String country;
    }

    /**
     * Office hours information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Office hours information")
    public static class OfficeHoursDto {
        @Schema(description = "Monday to Friday hours", example = "8:00 AM - 6:00 PM")
        @JsonProperty("weekdays")
        private String weekdays;
        
        @Schema(description = "Saturday hours", example = "9:00 AM - 1:00 PM")
        @JsonProperty("saturday")
        private String saturday;
        
        @Schema(description = "Sunday hours", example = "Closed")
        @JsonProperty("sunday")
        private String sunday;
        
        @Schema(description = "Timezone for office hours", example = "America/Bogota")
        @JsonProperty("timezone")
        private String timezone;
    }

    /**
     * Social media links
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
        
        @Schema(description = "Twitter profile URL")
        @JsonProperty("twitter")
        private String twitter;
        
        @Schema(description = "LinkedIn profile URL")
        @JsonProperty("linkedin")
        private String linkedin;
        
        @Schema(description = "Instagram profile URL")
        @JsonProperty("instagram")
        private String instagram;
        
        @Schema(description = "YouTube channel URL")
        @JsonProperty("youtube")
        private String youtube;
    }

    /**
     * System module information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "System module information")
    public static class ModuleInfoDto {
        @Schema(description = "Module name", example = "Admissions")
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Module code", example = "ADM")
        @JsonProperty("code")
        private String code;
        
        @Schema(description = "Module description")
        @JsonProperty("description")
        private String description;
        
        @Schema(description = "Whether module is available", example = "true")
        @JsonProperty("is_available")
        private Boolean isAvailable;
    }

    /**
     * Language support information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Language support information")
    public static class LanguageDto {
        @Schema(description = "Language code", example = "es")
        @JsonProperty("code")
        private String code;
        
        @Schema(description = "Language name", example = "Español")
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Language name in English", example = "Spanish")
        @JsonProperty("english_name")
        private String englishName;
        
        @Schema(description = "Whether this is the default language", example = "true")
        @JsonProperty("is_default")
        private Boolean isDefault;
    }

    /**
     * Browser requirements
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Browser requirements")
    public static class BrowserRequirementsDto {
        @Schema(description = "Minimum Chrome version", example = "90")
        @JsonProperty("chrome")
        private String chrome;
        
        @Schema(description = "Minimum Firefox version", example = "88")
        @JsonProperty("firefox")
        private String firefox;
        
        @Schema(description = "Minimum Safari version", example = "14")
        @JsonProperty("safari")
        private String safari;
        
        @Schema(description = "Minimum Edge version", example = "90")
        @JsonProperty("edge")
        private String edge;
    }

    /**
     * Rate limits information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "API rate limits information")
    public static class RateLimitsDto {
        @Schema(description = "Requests per minute for public endpoints", example = "100")
        @JsonProperty("public_requests_per_minute")
        private Integer publicRequestsPerMinute;
        
        @Schema(description = "Search requests per minute", example = "50")
        @JsonProperty("search_requests_per_minute")
        private Integer searchRequestsPerMinute;
        
        @Schema(description = "Analytics tracking requests per minute", example = "200")
        @JsonProperty("analytics_requests_per_minute")
        private Integer analyticsRequestsPerMinute;
        
        @Schema(description = "Rate limit reset window in seconds", example = "60")
        @JsonProperty("reset_window_seconds")
        private Integer resetWindowSeconds;
    }

    /**
     * Maintenance schedule information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Maintenance schedule information")
    public static class MaintenanceScheduleDto {
        @Schema(description = "Regular maintenance window", example = "Sundays 2:00-4:00 AM")
        @JsonProperty("regular_window")
        private String regularWindow;
        
        @Schema(description = "Next scheduled maintenance")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("next_maintenance")
        private LocalDateTime nextMaintenance;
        
        @Schema(description = "Estimated duration in minutes", example = "120")
        @JsonProperty("estimated_duration")
        private Integer estimatedDuration;
        
        @Schema(description = "Maintenance timezone", example = "America/Bogota")
        @JsonProperty("timezone")
        private String timezone;
    }

    /*
     * CONSTRUCTION METHODS FROM CONFIGURATIONS
     */
    
    /**
     * Create SystemInfoResponseDto from system configurations
     */
    public static SystemInfoResponseDto fromConfigurations(Map<String, Object> configurations) {
        SystemInfoResponseDtoBuilder builder = SystemInfoResponseDto.builder();
        
        builder.systemName(getConfigString(configurations, "system.name", "NexusCore Académico"));
        builder.version(getConfigString(configurations, "system.version", "1.0.0"));
        builder.description(getConfigString(configurations, "system.description"));
        builder.tagline(getConfigString(configurations, "system.tagline"));
        builder.status(getConfigString(configurations, "system.status", "operational"));
        builder.uptimeInfo(getConfigString(configurations, "system.uptime_info"));
        
        builder.organizationName(getConfigString(configurations, "organization.name"));
        builder.organizationDescription(getConfigString(configurations, "organization.description"));
        builder.foundedYear(getConfigInteger(configurations, "organization.founded_year"));
        builder.missionStatement(getConfigString(configurations, "organization.mission"));
        
        builder.contactEmail(getConfigString(configurations, "contact.email"));
        builder.supportEmail(getConfigString(configurations, "contact.support_email"));
        builder.salesEmail(getConfigString(configurations, "contact.sales_email"));
        builder.phoneNumber(getConfigString(configurations, "contact.phone"));
        builder.whatsappNumber(getConfigString(configurations, "contact.whatsapp"));
        
        builder.websiteUrl(getConfigString(configurations, "urls.website"));
        builder.documentationUrl(getConfigString(configurations, "urls.documentation"));
        builder.supportCenterUrl(getConfigString(configurations, "urls.support"));
        builder.blogUrl(getConfigString(configurations, "urls.blog"));
        builder.termsUrl(getConfigString(configurations, "urls.terms"));
        builder.privacyUrl(getConfigString(configurations, "urls.privacy"));
        builder.apiDocsUrl(getConfigString(configurations, "urls.api_docs"));
        
        builder.apiVersion(getConfigString(configurations, "technical.api_version", "v1"));
        builder.systemTimezone(getConfigString(configurations, "technical.timezone", "America/Bogota"));
        builder.defaultCurrency(getConfigString(configurations, "technical.currency", "COP"));
        
        return builder.build();
    }

    /**
     * Helper method to get string configuration value
     */
    private static String getConfigString(Map<String, Object> configs, String key, String defaultValue) {
        Object value = configs.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    /**
     * Helper method to get string configuration value without default
     */
    private static String getConfigString(Map<String, Object> configs, String key) {
        return getConfigString(configs, key, null);
    }

    /**
     * Helper method to get integer configuration value
     */
    private static Integer getConfigInteger(Map<String, Object> configs, String key) {
        Object value = configs.get(key);
        if (value == null) return null;
        
        try {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Helper method to get double configuration value
     */
    private static Double getConfigDouble(Map<String, Object> configs, String key) {
        Object value = configs.get(key);
        if (value == null) return null;
        
        try {
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            }
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Create with statistics from database counts
     */
    public static SystemInfoResponseDto withStatistics(
            SystemInfoResponseDto baseInfo, 
            Map<String, Integer> statistics) {
        
        if (statistics != null) {
            baseInfo.setTotalInstitutions(statistics.get("total_institutions"));
            baseInfo.setTotalStudents(statistics.get("total_students"));
            baseInfo.setCountriesServed(statistics.get("countries_served"));
            baseInfo.setYearsOfOperation(calculateYearsOfOperation(baseInfo.getFoundedYear()));
        }
        
        return baseInfo;
    }

    /**
     * Calculate years of operation from founded year
     */
    private static Integer calculateYearsOfOperation(Integer foundedYear) {
        if (foundedYear == null) return null;
        
        int currentYear = LocalDateTime.now().getYear();
        return Math.max(0, currentYear - foundedYear);
    }

    /*
     * HELPER AND UTILITY METHODS
     */
    
    /**
     * Check if system has complete contact information
     */
    public boolean hasCompleteContactInfo() {
        return (contactEmail != null && !contactEmail.trim().isEmpty()) ||
               (phoneNumber != null && !phoneNumber.trim().isEmpty()) ||
               (address != null && address.getStreet() != null);
    }

    /**
     * Check if system has social media presence
     */
    public boolean hasSocialMediaPresence() {
        return socialMedia != null && (
               socialMedia.getFacebook() != null ||
               socialMedia.getTwitter() != null ||
               socialMedia.getLinkedin() != null ||
               socialMedia.getInstagram() != null ||
               socialMedia.getYoutube() != null
        );
    }

    /**
     * Check if system is currently operational
     */
    public boolean isOperational() {
        return "operational".equals(status);
    }

    /**
     * Check if system has maintenance scheduled
     */
    public boolean hasScheduledMaintenance() {
        return maintenanceSchedule != null && 
               maintenanceSchedule.getNextMaintenance() != null &&
               maintenanceSchedule.getNextMaintenance().isAfter(LocalDateTime.now());
    }

    /**
     * Get next maintenance window description
     */
    public String getNextMaintenanceDescription() {
        if (!hasScheduledMaintenance()) {
            return "No scheduled maintenance";
        }
        
        LocalDateTime nextMaint = maintenanceSchedule.getNextMaintenance();
        Integer duration = maintenanceSchedule.getEstimatedDuration();
        
        StringBuilder desc = new StringBuilder();
        desc.append("Next maintenance: ").append(nextMaint.toString());
        
        if (duration != null) {
            desc.append(" (estimated ").append(duration).append(" minutes)");
        }
        
        return desc.toString();
    }

    /**
     * Get system age in years
     */
    public String getSystemAge() {
        if (foundedYear == null) {
            return "Unknown";
        }
        
        int years = calculateYearsOfOperation(foundedYear);
        if (years == 0) {
            return "Less than 1 year";
        } else if (years == 1) {
            return "1 year";
        } else {
            return years + " years";
        }
    }

    /**
     * Get reliability description
     */
    public String getReliabilityDescription() {
        if (reliabilityPercentage == null) {
            return "Reliability data not available";
        }
        
        if (reliabilityPercentage >= 99.9) {
            return "Excellent reliability (" + reliabilityPercentage + "%)";
        } else if (reliabilityPercentage >= 99.0) {
            return "High reliability (" + reliabilityPercentage + "%)";
        } else if (reliabilityPercentage >= 95.0) {
            return "Good reliability (" + reliabilityPercentage + "%)";
        } else {
            return "Reliability needs improvement (" + reliabilityPercentage + "%)";
        }
    }

    /**
     * Get main contact information formatted
     */
    public String getFormattedContactInfo() {
        List<String> contacts = new ArrayList<>();
        
        if (contactEmail != null && !contactEmail.trim().isEmpty()) {
            contacts.add("Email: " + contactEmail);
        }
        
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            contacts.add("Phone: " + phoneNumber);
        }
        
        if (whatsappNumber != null && !whatsappNumber.trim().isEmpty()) {
            contacts.add("WhatsApp: " + whatsappNumber);
        }
        
        return contacts.isEmpty() ? "No contact information available" : String.join(" | ", contacts);
    }

    /**
     * Check if system supports a specific language
     */
    public boolean supportsLanguage(String languageCode) {
        return supportedLanguages != null && 
               supportedLanguages.stream()
               .anyMatch(lang -> languageCode.equals(lang.getCode()));
    }

    /**
     * Get default language information
     */
    public LanguageDto getDefaultLanguage() {
        if (supportedLanguages == null) return null;
        
        return supportedLanguages.stream()
               .filter(lang -> Boolean.TRUE.equals(lang.getIsDefault()))
               .findFirst()
               .orElse(supportedLanguages.isEmpty() ? null : supportedLanguages.get(0));
    }

    /*
     * BUILDER METHODS FOR COMMON CONFIGURATIONS
     */
    
    /**
     * Create minimal system info with basic details
     */
    public static SystemInfoResponseDto createMinimal() {
        return SystemInfoResponseDto.builder()
                .systemName("NexusCore Académico")
                .version("1.0.0")
                .status("operational")
                .apiVersion("v1")
                .systemTimezone("America/Bogota")
                .defaultCurrency("COP")
                .build();
    }

    /**
     * Create demo system info for testing
     */
    public static SystemInfoResponseDto createDemo() {
        return SystemInfoResponseDto.builder()
                .systemName("NexusCore Académico")
                .version("2.1.0")
                .description("Comprehensive academic management platform for educational institutions")
                .tagline("Transforming Education Through Technology")
                .status("operational")
                .organizationName("NexusCore Technologies")
                .foundedYear(2020)
                .contactEmail("info@nexuscore.com")
                .supportEmail("support@nexuscore.com")
                .phoneNumber("+57 (1) 234-5678")
                .websiteUrl("https://nexuscore.com")
                .apiVersion("v1")
                .systemTimezone("America/Bogota")
                .defaultCurrency("COP")
                .totalInstitutions(500)
                .totalStudents(150000)
                .countriesServed(8)
                .reliabilityPercentage(99.9)
                .availableCountries(Arrays.asList("Colombia", "Mexico", "Peru", "Chile"))
                .keyFeatures(Arrays.asList(
                    "Student Management", "Academic Planning", "Admissions Process", 
                    "Asset Control", "Transportation Management", "Payment Processing"
                ))
                .build();
    }

    /**
     * Add default rate limits
     */
    public SystemInfoResponseDto withDefaultRateLimits() {
        this.rateLimits = RateLimitsDto.builder()
                .publicRequestsPerMinute(100)
                .searchRequestsPerMinute(50)
                .analyticsRequestsPerMinute(200)
                .resetWindowSeconds(60)
                .build();
        return this;
    }

    /**
     * Add default browser requirements
     */
    public SystemInfoResponseDto withDefaultBrowserRequirements() {
        this.browserRequirements = BrowserRequirementsDto.builder()
                .chrome("90")
                .firefox("88")
                .safari("14")
                .edge("90")
                .build();
        return this;
    }
}
