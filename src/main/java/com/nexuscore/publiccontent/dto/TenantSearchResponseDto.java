package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DTO for educational institution search response data in public API.
 * 
 * This DTO is used for public search endpoints and includes computed fields
 * useful for frontend display with search optimization and location information.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)  // Solo incluir campos no-null
@Schema(description = "Educational institution information for public search API")
public class TenantSearchResponseDto {

    @Schema(
        description = "Unique identifier of the educational institution", 
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    @JsonProperty("id")
    private UUID id;

    @Schema(
        description = "Unique subdomain for the institution", 
        example = "colegio-san-patricio",
        required = true,
        maxLength = 100
    )
    @JsonProperty("subdomain")
    private String subdomain;

    @Schema(
        description = "System internal name of the institution", 
        example = "Colegio San Patricio SAS",
        maxLength = 100
    )
    @JsonProperty("system_name")
    private String systemName;

    @Schema(
        description = "Public display name of the institution", 
        example = "Colegio San Patricio",
        required = true,
        maxLength = 200
    )
    @JsonProperty("display_name")
    private String displayName;

    @Schema(
        description = "Public description of the institution", 
        example = "Institución educativa católica con 50 años de tradición académica y formación integral..."
    )
    @JsonProperty("description")
    private String description;

    @Schema(
        description = "Excerpt of description for listing views (computed field)", 
        example = "Institución educativa católica con 50 años de tradición...",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("description_excerpt")
    private String descriptionExcerpt;

    @Schema(
        description = "URL of the institution's logo", 
        example = "https://images.nexuscore.com/logos/colegio-san-patricio.png",
        maxLength = 500
    )
    @JsonProperty("logo_url")
    private String logoUrl;

    @Schema(
        description = "Institution's website URL", 
        example = "https://colegiosanpatricio.edu.co",
        maxLength = 255
    )
    @JsonProperty("website_url")
    private String websiteUrl;

    @Schema(
        description = "Department/State where the institution is located", 
        example = "Bogotá D.C.",
        maxLength = 100
    )
    @JsonProperty("department")
    private String department;

    @Schema(
        description = "City where the institution is located", 
        example = "Bogotá",
        maxLength = 100
    )
    @JsonProperty("city")
    private String city;

    @Schema(
        description = "Full location string (computed field)", 
        example = "Bogotá, Bogotá D.C.",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("full_location")
    private String fullLocation;

    @Schema(
        description = "Summary of the institution's address", 
        example = "Zona norte de Bogotá, cerca al Parque de la 93"
    )
    @JsonProperty("address_summary")
    private String addressSummary;

    @Schema(
        description = "Public contact phone number", 
        example = "+57 (1) 234-5678",
        maxLength = 50
    )
    @JsonProperty("contact_phone")
    private String contactPhone;

    @Schema(
        description = "Public contact email", 
        example = "admisiones@colegiosanpatricio.edu.co",
        maxLength = 255
    )
    @JsonProperty("contact_email")
    private String contactEmail;

    @Schema(
        description = "Whether institution has complete contact information (computed field)", 
        example = "true",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("has_contact_info")
    private Boolean hasContactInfo;

    @Schema(
        description = "Subscription plan type", 
        example = "Oro",
        allowableValues = {"Bronce", "Plata", "Oro"}
    )
    @JsonProperty("plan_type")
    private String planType;

    @Schema(
        description = "Whether the institution is active", 
        example = "true"
    )
    @JsonProperty("is_active")
    private Boolean isActive;

    @Schema(
        description = "Whether the institution is visible in public searches", 
        example = "true"
    )
    @JsonProperty("is_public_visible")
    private Boolean isPublicVisible;

    @Schema(
        description = "Whether this institution is featured", 
        example = "true"
    )
    @JsonProperty("is_featured")
    private Boolean isFeatured;

    @Schema(
        description = "Featured order (lower numbers appear first)", 
        example = "1",
        minimum = "0"
    )
    @JsonProperty("featured_order")
    private Integer featuredOrder;

    @Schema(
        description = "Search relevance score for current query (computed field)", 
        example = "0.85",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("relevance_score")
    private Double relevanceScore;

    @Schema(
        description = "Optimized name for search (computed field)", 
        example = "Colegio San Patricio",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("search_name")
    private String searchName;

    @Schema(
        description = "Last time this information was updated", 
        example = "2024-01-15T14:30:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("last_updated")
    private LocalDateTime lastUpdated;

    @Schema(
        description = "Time since last update (computed field)", 
        example = "hace 2 días",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("updated_time_ago")
    private String updatedTimeAgo;

    @Schema(
        description = "Public URL to access institution details", 
        example = "https://nexuscore.com/colegios/colegio-san-patricio",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("public_url")
    private String publicUrl;

    @Schema(
        description = "URL to start admission process", 
        example = "https://nexuscore.com/admissions/colegio-san-patricio",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("admission_url")
    private String admissionUrl;

    @Schema(
        description = "Formatted website URL with protocol (computed field)", 
        example = "https://colegiosanpatricio.edu.co",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("formatted_website_url")
    private String formattedWebsiteUrl;

    /*
     * MAPPING METHODS FROM ENTITY
     */
    
    /**
     * Crear DTO para listado de búsqueda
     */
    public static TenantSearchResponseDto fromEntity(com.nexuscore.publiccontent.model.PublicTenantSearch entity) {
        return fromEntity(entity, null, null);
    }

    /**
     * Crear DTO con query de búsqueda para calcular relevancia
     */
    public static TenantSearchResponseDto fromEntity(
            com.nexuscore.publiccontent.model.PublicTenantSearch entity, 
            String searchQuery) {
        return fromEntity(entity, searchQuery, null);
    }

    /**
     * Crear DTO completo con query y URL base
     */
    public static TenantSearchResponseDto fromEntity(
            com.nexuscore.publiccontent.model.PublicTenantSearch entity, 
            String searchQuery,
            String baseUrl) {
        
        if (entity == null) return null;
        
        return TenantSearchResponseDto.builder()
                .id(entity.getId())
                .subdomain(entity.getSubdomain())
                .systemName(entity.getName())
                .displayName(entity.getEffectiveName())
                .description(entity.getPublicDescription())
                .descriptionExcerpt(entity.getTruncatedDescription())
                .logoUrl(entity.getLogoUrl())
                .websiteUrl(entity.getWebsiteUrl())
                .department(entity.getDepartment())
                .city(entity.getCity())
                .fullLocation(entity.getFullLocation())
                .addressSummary(entity.getAddressSummary())
                .contactPhone(entity.getContactPhone())
                .contactEmail(entity.getContactEmail())
                .hasContactInfo(entity.hasCompleteContactInfo())
                .planType(entity.getPlanType())
                .isActive(entity.getIsActive())
                .isPublicVisible(entity.getIsPublicVisible())
                .isFeatured(entity.getIsFeatured())
                .featuredOrder(entity.getFeaturedOrder())
                .relevanceScore(calculateRelevanceScore(entity, searchQuery))
                .searchName(entity.getSearchName())
                .lastUpdated(entity.getLastUpdated())
                .updatedTimeAgo(calculateTimeAgo(entity.getLastUpdated()))
                .publicUrl(generatePublicUrl(entity.getSubdomain(), baseUrl))
                .admissionUrl(generateAdmissionUrl(entity.getSubdomain(), baseUrl))
                .formattedWebsiteUrl(formatWebsiteUrl(entity.getWebsiteUrl()))
                .build();
    }

    /**
     * Crear lista de DTOs para resultados de búsqueda
     */
    public static List<TenantSearchResponseDto> fromEntities(
            List<com.nexuscore.publiccontent.model.PublicTenantSearch> entities) {
        return fromEntities(entities, null, null);
    }

    /**
     * Crear lista de DTOs con query y URL base
     */
    public static List<TenantSearchResponseDto> fromEntities(
            List<com.nexuscore.publiccontent.model.PublicTenantSearch> entities,
            String searchQuery,
            String baseUrl) {
        
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }
        
        return entities.stream()
                .map(entity -> fromEntity(entity, searchQuery, baseUrl))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /*
     * COMPUTED FIELD CALCULATION METHODS
     */
    
    /**
     * Calcular score de relevancia para búsqueda
     */
    private static Double calculateRelevanceScore(
            com.nexuscore.publiccontent.model.PublicTenantSearch entity, 
            String searchQuery) {
        
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            // Sin query, score base por featured
            return entity.isFeaturedTenant() ? 1.0 : 0.5;
        }
        
        return entity.calculateRelevanceScore(searchQuery);
    }

    /**
     * Calcular tiempo relativo desde última actualización
     */
    private static String calculateTimeAgo(LocalDateTime lastUpdated) {
        if (lastUpdated == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(lastUpdated, now).toMinutes();
        
        if (minutes < 1) return "hace menos de 1 minuto";
        if (minutes == 1) return "hace 1 minuto";
        if (minutes < 60) return "hace " + minutes + " minutos";
        
        long hours = minutes / 60;
        if (hours == 1) return "hace 1 hora";
        if (hours < 24) return "hace " + hours + " horas";
        
        long days = hours / 24;
        if (days == 1) return "hace 1 día";
        if (days < 30) return "hace " + days + " días";
        
        long months = days / 30;
        if (months == 1) return "hace 1 mes";
        if (months < 12) return "hace " + months + " meses";
        
        long years = days / 365;
        return "hace " + years + (years == 1 ? " año" : " años");
    }

    /**
     * Generar URL pública del colegio
     */
    private static String generatePublicUrl(String subdomain, String baseUrl) {
        if (subdomain == null || subdomain.trim().isEmpty()) {
            return null;
        }
        
        String base = baseUrl != null ? baseUrl : "https://nexuscore.com";
        return base + "/colegios/" + subdomain;
    }

    /**
     * Generar URL de proceso de admisiones
     */
    private static String generateAdmissionUrl(String subdomain, String baseUrl) {
        if (subdomain == null || subdomain.trim().isEmpty()) {
            return null;
        }
        
        String base = baseUrl != null ? baseUrl : "https://nexuscore.com";
        return base + "/admissions/" + subdomain;
    }

    /**
     * Formatear URL del sitio web con protocolo
     */
    private static String formatWebsiteUrl(String websiteUrl) {
        if (websiteUrl == null || websiteUrl.trim().isEmpty()) {
            return null;
        }
        
        String url = websiteUrl.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return "https://" + url;
        }
        return url;
    }

    /*
     * VALIDATION AND UTILITY METHODS
     */
    
    /**
     * Verificar si tiene logo
     */
    public boolean hasLogo() {
        return logoUrl != null && !logoUrl.trim().isEmpty();
    }

    /**
     * Verificar si tiene sitio web
     */
    public boolean hasWebsite() {
        return websiteUrl != null && !websiteUrl.trim().isEmpty();
    }

    /**
     * Verificar si tiene ubicación completa
     */
    public boolean hasCompleteLocation() {
        return (city != null && !city.trim().isEmpty()) &&
               (department != null && !department.trim().isEmpty());
    }

    /**
     * Verificar si es institución destacada
     */
    public boolean isFeaturedInstitution() {
        return Boolean.TRUE.equals(isFeatured) && featuredOrder != null && featuredOrder > 0;
    }

    /**
     * Verificar si es visible públicamente
     */
    public boolean isPubliclySearchable() {
        return Boolean.TRUE.equals(isActive) && Boolean.TRUE.equals(isPublicVisible);
    }

    /**
     * Obtener nombre efectivo (displayName o systemName como fallback)
     */
    public String getEffectiveName() {
        return (displayName != null && !displayName.trim().isEmpty()) 
               ? displayName : systemName;
    }

    /**
     * Obtener descripción con longitud personalizada
     */
    public String getCustomExcerpt(int maxLength) {
        if (description == null || description.trim().isEmpty()) {
            return "Institución educativa";
        }
        
        if (description.length() <= maxLength) {
            return description;
        }
        
        return description.substring(0, maxLength - 3) + "...";
    }

    /**
     * Verificar si tiene información actualizada (últimos 30 días)
     */
    public boolean isRecentlyUpdated() {
        if (lastUpdated == null) {
            return false;
        }
        
        LocalDateTime monthAgo = LocalDateTime.now().minusDays(30);
        return lastUpdated.isAfter(monthAgo);
    }

    /**
     * Obtener nivel de completitud del perfil (0.0 - 1.0)
     */
    public Double getProfileCompleteness() {
        int totalFields = 8;
        int completedFields = 0;
        
        if (displayName != null && !displayName.trim().isEmpty()) completedFields++;
        if (description != null && !description.trim().isEmpty()) completedFields++;
        if (hasLogo()) completedFields++;
        if (hasWebsite()) completedFields++;
        if (hasCompleteLocation()) completedFields++;
        if (hasContactInfo != null && hasContactInfo) completedFields++;
        if (addressSummary != null && !addressSummary.trim().isEmpty()) completedFields++;
        if (contactPhone != null && contactEmail != null) completedFields++;
        
        return (double) completedFields / totalFields;
    }

    /*
     * NESTED DTOs FOR SPECIFIC RESPONSES
     */
    
    /**
     * DTO mínimo para autocomplete y sugerencias
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Minimal tenant information for autocomplete")
    public static class Minimal {
        @Schema(description = "Tenant ID", required = true)
        @JsonProperty("id")
        private UUID id;
        
        @Schema(description = "Display name", required = true)
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Subdomain", required = true)
        @JsonProperty("subdomain")
        private String subdomain;
        
        @Schema(description = "City location")
        @JsonProperty("city")
        private String city;
        
        @Schema(description = "Whether institution is featured")
        @JsonProperty("is_featured")
        private Boolean isFeatured;
        
        @Schema(description = "Logo URL")
        @JsonProperty("logo_url")
        private String logoUrl;
        
        public static Minimal fromEntity(com.nexuscore.publiccontent.model.PublicTenantSearch entity) {
            if (entity == null) return null;
            
            return Minimal.builder()
                    .id(entity.getId())
                    .name(entity.getEffectiveName())
                    .subdomain(entity.getSubdomain())
                    .city(entity.getCity())
                    .isFeatured(entity.getIsFeatured())
                    .logoUrl(entity.getLogoUrl())
                    .build();
        }
    }

    /**
     * DTO para mapas y ubicaciones
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Tenant location information for maps")
    public static class Location {
        @Schema(description = "Tenant ID", required = true)
        @JsonProperty("id")
        private UUID id;
        
        @Schema(description = "Institution name", required = true)
        @JsonProperty("name")
        private String name;
        
        @Schema(description = "Full location string")
        @JsonProperty("location")
        private String location;
        
        @Schema(description = "City")
        @JsonProperty("city")
        private String city;
        
        @Schema(description = "Department")
        @JsonProperty("department")
        private String department;
        
        @Schema(description = "Address summary")
        @JsonProperty("address_summary")
        private String addressSummary;
        
        @Schema(description = "Contact information")
        @JsonProperty("contact_phone")
        private String contactPhone;
        
        @Schema(description = "Logo URL for map marker")
        @JsonProperty("logo_url")
        private String logoUrl;
        
        public static Location fromEntity(com.nexuscore.publiccontent.model.PublicTenantSearch entity) {
            if (entity == null) return null;
            
            return Location.builder()
                    .id(entity.getId())
                    .name(entity.getEffectiveName())
                    .location(entity.getFullLocation())
                    .city(entity.getCity())
                    .department(entity.getDepartment())
                    .addressSummary(entity.getAddressSummary())
                    .contactPhone(entity.getContactPhone())
                    .logoUrl(entity.getLogoUrl())
                    .build();
        }
    }

    /*
     * CUSTOM BUILDER FOR DIFFERENT CONTEXTS
     */
    
    /**
     * Builder fluido para diferentes tipos de respuesta
     */
    public static class ResponseBuilder {
        
        public static TenantSearchResponseDto forSearchResults(
                com.nexuscore.publiccontent.model.PublicTenantSearch entity, 
                String query) {
            return fromEntity(entity, query, null);
        }
        
        public static TenantSearchResponseDto forFeaturedList(
                com.nexuscore.publiccontent.model.PublicTenantSearch entity) {
            TenantSearchResponseDto dto = fromEntity(entity);
            // Solo campos necesarios para lista destacada
            dto.setSystemName(null);
            dto.setLastUpdated(null);
            dto.setUpdatedTimeAgo(null);
            return dto;
        }
        
        public static List<TenantSearchResponseDto> forHomepageCarousel(
                List<com.nexuscore.publiccontent.model.PublicTenantSearch> entities) {
            return entities.stream()
                    .limit(6)  // Máximo 6 para carousel
                    .map(entity -> {
                        TenantSearchResponseDto dto = fromEntity(entity);
                        // Descripción corta para carousel
                        dto.setDescriptionExcerpt(dto.getCustomExcerpt(100));
                        return dto;
                    })
                    .collect(Collectors.toList());
        }
        
        public static List<Minimal> forAutocomplete(
                List<com.nexuscore.publiccontent.model.PublicTenantSearch> entities) {
            return entities.stream()
                    .limit(10)  // Máximo 10 sugerencias
                    .map(Minimal::fromEntity)
                    .collect(Collectors.toList());
        }
        
        public static List<Location> forMapView(
                List<com.nexuscore.publiccontent.model.PublicTenantSearch> entities) {
            return entities.stream()
                    .filter(entity -> entity.hasCompleteLocation())
                    .map(Location::fromEntity)
                    .collect(Collectors.toList());
        }
    }
}
