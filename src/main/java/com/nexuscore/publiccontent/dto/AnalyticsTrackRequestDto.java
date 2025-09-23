package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import java.util.*;

/**
 * DTO for tracking anonymous analytics events with GDPR compliance.
 * 
 * This DTO is designed for collecting anonymous user interaction data
 * without storing any personally identifiable information (PII).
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
@Schema(description = "Request to track anonymous analytics events for GDPR compliance")
public class AnalyticsTrackRequestDto {

    @NotBlank(message = "Event type is required")
    @Size(max = 50, message = "Event type must not exceed 50 characters")
    @Pattern(regexp = "^[a-z_]+$", message = "Event type must contain only lowercase letters and underscores")
    @Schema(
        description = "Type of event being tracked", 
        example = "page_view",
        required = true,
        allowableValues = {
            "page_view", "site_visit", "tenant_search", "tenant_view", "tenant_click",
            "news_view", "news_click", "testimonial_view", "download", "external_link_click",
            "contact_form_view", "admission_interest", "pre_register_start", "document_download",
            "api_call", "error_404", "error_500"
        }
    )
    @JsonProperty("event_type")
    private String eventType;

    @Schema(
        description = "ID of the related resource (tenant, news article, etc.)", 
        example = "550e8400-e29b-41d4-a716-446655440000"
    )
    @JsonProperty("resource_id")
    private UUID resourceId;

    @Size(max = 50, message = "Resource type must not exceed 50 characters")
    @Pattern(regexp = "^[a-z_]*$", message = "Resource type must contain only lowercase letters and underscores")
    @Schema(
        description = "Type of the related resource", 
        example = "tenant",
        allowableValues = {"tenant", "news_article", "testimonial", "document", "page", "form"}
    )
    @JsonProperty("resource_type")
    private String resourceType;

    @Size(max = 100, message = "Session ID must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "Session ID contains invalid characters")
    @Schema(
        description = "Anonymous session identifier (client-generated, temporary)", 
        example = "anon_abc123def456",
        maxLength = 100
    )
    @JsonProperty("session_id")
    private String sessionId;

    @Size(max = 500, message = "Referrer URL must not exceed 500 characters")
    @Schema(
        description = "Page referrer (will be processed to extract domain only for privacy)", 
        example = "https://google.com/search?q=colegios+bogota",
        maxLength = 500
    )
    @JsonProperty("referrer")
    private String referrer;

    @Size(max = 500, message = "Page path must not exceed 500 characters")
    @Pattern(regexp = "^[/a-zA-Z0-9._-]*$", message = "Page path contains invalid characters")
    @Schema(
        description = "Current page path (without domain or query parameters)", 
        example = "/colegios/colegio-san-patricio",
        maxLength = 500
    )
    @JsonProperty("page_path")
    private String pagePath;

    @Valid
    @Schema(
        description = "Additional event metadata (will be sanitized to remove sensitive data)",
        example = "{\"search_query\": \"colegios bogota\", \"button_clicked\": \"ver_mas\", \"time_on_page\": 45}"
    )
    @JsonProperty("metadata")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Size(max = 200, message = "Search query must not exceed 200 characters")
    @Schema(
        description = "Search query if this is a search-related event", 
        example = "colegios en bogotá",
        maxLength = 200
    )
    @JsonProperty("search_query")
    private String searchQuery;

    @Size(max = 100, message = "Button/element identifier must not exceed 100 characters")
    @Schema(
        description = "Identifier of button or element that triggered the event", 
        example = "hero_cta_button",
        maxLength = 100
    )
    @JsonProperty("element_clicked")
    private String elementClicked;

    @Size(max = 50, message = "Screen resolution must not exceed 50 characters")
    @Pattern(regexp = "^\\d+x\\d+$", message = "Screen resolution must be in format WIDTHxHEIGHT")
    @Schema(
        description = "Screen resolution of the device", 
        example = "1920x1080",
        maxLength = 50
    )
    @JsonProperty("screen_resolution")
    private String screenResolution;

    @Size(max = 50, message = "Viewport size must not exceed 50 characters")
    @Pattern(regexp = "^\\d+x\\d+$", message = "Viewport size must be in format WIDTHxHEIGHT")
    @Schema(
        description = "Browser viewport size", 
        example = "1200x800",
        maxLength = 50
    )
    @JsonProperty("viewport_size")
    private String viewportSize;

    @Size(max = 20, message = "Language code must not exceed 20 characters")
    @Pattern(regexp = "^[a-z]{2}(-[A-Z]{2})?$", message = "Language must be in format 'es' or 'es-CO'")
    @Schema(
        description = "Browser language setting", 
        example = "es-CO",
        maxLength = 20
    )
    @JsonProperty("browser_language")
    private String browserLanguage;

    @Schema(
        description = "Timezone offset from UTC in minutes", 
        example = "-300"
    )
    @JsonProperty("timezone_offset")
    private Integer timezoneOffset;

    @Min(value = 0, message = "Time on page cannot be negative")
    @Max(value = 86400, message = "Time on page cannot exceed 24 hours")
    @Schema(
        description = "Time spent on current page in seconds", 
        example = "45",
        minimum = "0",
        maximum = "86400"
    )
    @JsonProperty("time_on_page")
    private Integer timeOnPage;

    @Min(value = 0, message = "Scroll depth cannot be negative")
    @Max(value = 100, message = "Scroll depth cannot exceed 100%")
    @Schema(
        description = "Scroll depth percentage on the page", 
        example = "75",
        minimum = "0",
        maximum = "100"
    )
    @JsonProperty("scroll_depth")
    private Integer scrollDepth;

    @Min(value = 0, message = "Click count cannot be negative")
    @Schema(
        description = "Number of clicks/interactions on the page", 
        example = "3",
        minimum = "0"
    )
    @JsonProperty("click_count")
    private Integer clickCount;

    @Size(max = 10, message = "Error code must not exceed 10 characters")
    @Schema(
        description = "HTTP error code (for error events)", 
        example = "404",
        maxLength = 10
    )
    @JsonProperty("error_code")
    private String errorCode;

    @Size(max = 200, message = "Error message must not exceed 200 characters")
    @Schema(
        description = "Sanitized error message (no sensitive data)", 
        example = "Page not found",
        maxLength = 200
    )
    @JsonProperty("error_message")
    private String errorMessage;

    @Size(max = 100, message = "API endpoint must not exceed 100 characters")
    @Schema(
        description = "API endpoint that caused error (for api_call events)", 
        example = "/api/public/tenants",
        maxLength = 100
    )
    @JsonProperty("api_endpoint")
    private String apiEndpoint;

    /*
     * CUSTOM VALIDATIONS
     */
    
    /**
     * Validate that the event type is valid
     */
    @AssertTrue(message = "Invalid event type")
    private boolean isValidEventType() {
        if (eventType == null) return true; // @NotBlank will handle this
        
        Set<String> validTypes = Set.of(
            "page_view", "site_visit", "tenant_search", "tenant_view", "tenant_click",
            "news_view", "news_click", "testimonial_view", "download", "external_link_click",
            "contact_form_view", "admission_interest", "pre_register_start", "document_download",
            "api_call", "error_404", "error_500", "rate_limit_hit"
        );
        
        return validTypes.contains(eventType);
    }

    /**
     * Validate consistency between resource_id and resource_type
     */
    @AssertTrue(message = "Resource type is required when resource ID is provided")
    private boolean isResourceInfoConsistent() {
        if (resourceId != null) {
            return resourceType != null && !resourceType.trim().isEmpty();
        }
        return true;
    }

    /**
     * Validate that error events have error information
     */
    @AssertTrue(message = "Error events should include error information")
    private boolean isErrorEventValid() {
        if (eventType != null && (eventType.equals("error_404") || eventType.equals("error_500"))) {
            return errorCode != null || errorMessage != null;
        }
        return true;
    }

    /*
     * HELPER METHODS FOR CONSTRUCTION
     */
    
    /**
     * Add metadata safely (without sensitive data)
     */
    public void addMetadata(String key, Object value) {
        if (isValidMetadataKey(key) && isValidMetadataValue(value)) {
            if (this.metadata == null) {
                this.metadata = new HashMap<>();
            }
            this.metadata.put(key, value);
        }
    }

    /**
     * Get specific metadata
     */
    public Object getMetadata(String key) {
        return metadata != null ? metadata.get(key) : null;
    }

    /**
     * Check if a metadata key is valid (not sensitive)
     */
    private boolean isValidMetadataKey(String key) {
        if (key == null || key.trim().isEmpty()) return false;
        
        Set<String> allowedKeys = Set.of(
            "search_query", "page_path", "button_clicked", "form_field", "feature_used",
            "browser_language", "screen_resolution", "viewport_size", "time_on_page",
            "scroll_depth", "click_count", "error_code", "api_endpoint", "response_time"
        );
        
        return allowedKeys.contains(key);
    }

    /**
     * Check if a metadata value is valid (not sensitive)
     */
    private boolean isValidMetadataValue(Object value) {
        if (value == null) return true;
        
        String stringValue = value.toString().toLowerCase();
        
        java.util.regex.Pattern sensitivePattern = java.util.regex.Pattern.compile(".*(?:email|phone|nombre|cedula|password|token|@|\\d{7,}).*");
        return !sensitivePattern.matcher(stringValue).matches();
    }

    /**
     * Generate anonymous session ID if missing
     */
    public void generateSessionIdIfMissing() {
        if (this.sessionId == null || this.sessionId.trim().isEmpty()) {
            this.sessionId = "anon_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }
    }

    /**
     * Clean and sanitize all fields
     */
    public void sanitize() {
        if (metadata != null) {
            metadata.entrySet().removeIf(entry -> 
                !isValidMetadataKey(entry.getKey()) || !isValidMetadataValue(entry.getValue()));
        }
        
        if (searchQuery != null && !isValidMetadataValue(searchQuery)) {
            searchQuery = "sanitized_query";
        }
        
        generateSessionIdIfMissing();
    }

    
    /**
     * Builder for page view event
     */
    public static AnalyticsTrackRequestDto pageView(String pagePath) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("page_view")
                .pagePath(pagePath)
                .build();
    }

    /**
     * Builder for tenant search event
     */
    public static AnalyticsTrackRequestDto tenantSearch(String searchQuery) {
        AnalyticsTrackRequestDto dto = AnalyticsTrackRequestDto.builder()
                .eventType("tenant_search")
                .searchQuery(searchQuery)
                .build();
        
        dto.addMetadata("search_query", searchQuery);
        return dto;
    }

    /**
     * Builder for tenant view event
     */
    public static AnalyticsTrackRequestDto tenantView(UUID tenantId) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("tenant_view")
                .resourceId(tenantId)
                .resourceType("tenant")
                .build();
    }

    /**
     * Builder for tenant click event
     */
    public static AnalyticsTrackRequestDto tenantClick(UUID tenantId, String elementClicked) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("tenant_click")
                .resourceId(tenantId)
                .resourceType("tenant")
                .elementClicked(elementClicked)
                .build();
    }

    /**
     * Builder for news view event
     */
    public static AnalyticsTrackRequestDto newsView(UUID newsId) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("news_view")
                .resourceId(newsId)
                .resourceType("news_article")
                .build();
    }

    /**
     * Builder for error event
     */
    public static AnalyticsTrackRequestDto error(String errorType, String errorCode, String message) {
        return AnalyticsTrackRequestDto.builder()
                .eventType(errorType)
                .errorCode(errorCode)
                .errorMessage(message)
                .build();
    }

    /**
     * Builder for admission interest event
     */
    public static AnalyticsTrackRequestDto admissionInterest(UUID tenantId) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("admission_interest")
                .resourceId(tenantId)
                .resourceType("tenant")
                .build();
    }

    /**
     * Builder for download event
     */
    public static AnalyticsTrackRequestDto download(String downloadType, UUID resourceId) {
        return AnalyticsTrackRequestDto.builder()
                .eventType("download")
                .resourceId(resourceId)
                .resourceType("document")
                .elementClicked(downloadType)
                .build();
    }
    
    /**
     * Check if this is a resource event (has resource_id)
     */
    public boolean isResourceEvent() {
        return resourceId != null && resourceType != null;
    }

    /**
     * Check if this is a search event
     */
    public boolean isSearchEvent() {
        return "tenant_search".equals(eventType) && searchQuery != null;
    }

    /**
     * Check if this is an error event
     */
    public boolean isErrorEvent() {
        return eventType != null && 
               (eventType.startsWith("error_") || "rate_limit_hit".equals(eventType));
    }

    /**
     * Check if this is an interaction event (with clicked element)
     */
    public boolean isInteractionEvent() {
        return elementClicked != null && !elementClicked.trim().isEmpty();
    }

    /**
     * Check if has engagement metrics
     */
    public boolean hasEngagementMetrics() {
        return timeOnPage != null || scrollDepth != null || clickCount != null;
    }

    /**
     * Check if has device information
     */
    public boolean hasDeviceInfo() {
        return screenResolution != null || viewportSize != null || browserLanguage != null;
    }

    /**
     * Get event processing priority
     */
    public int getProcessingPriority() {
        if (isErrorEvent()) return 1;
        if (isResourceEvent()) return 2;
        if (isSearchEvent()) return 3;
        return 4;
    }

    /*
     * TO STRING AND LOGGING METHODS
     */
    
    @Override
    public String toString() {
        return "AnalyticsTrackRequestDto{" +
                "eventType='" + eventType + '\'' +
                ", resourceType='" + resourceType + '\'' +
                ", hasMetadata=" + (metadata != null && !metadata.isEmpty()) +
                ", hasResourceId=" + (resourceId != null) +
                ", hasSessionId=" + (sessionId != null) +
                '}';
    }

    /**
     * Safe representation for logs (without sensitive data)
     */
    public String toLogString() {
        return String.format(
            "Analytics[%s] resource=%s:%s session=%s metadata_keys=%s", 
            eventType,
            resourceType != null ? resourceType : "none",
            resourceId != null ? resourceId.toString().substring(0, 8) + "..." : "none",
            sessionId != null ? sessionId.substring(0, 8) + "..." : "none",
            metadata != null ? metadata.keySet() : "[]"
        );
    }

    /**
     * Create event summary for debugging
     */
    public String createEventSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Event: ").append(eventType);
        
        if (isResourceEvent()) {
            summary.append(" | Resource: ").append(resourceType).append("(").append(resourceId).append(")");
        }
        
        if (searchQuery != null) {
            summary.append(" | Query: ").append(searchQuery.substring(0, Math.min(20, searchQuery.length())));
        }
        
        if (elementClicked != null) {
            summary.append(" | Element: ").append(elementClicked);
        }
        
        if (hasEngagementMetrics()) {
            summary.append(" | Engagement: ").append(timeOnPage).append("s");
        }
        
        return summary.toString();
    }
}
