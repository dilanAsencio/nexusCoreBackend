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
 * DTO for testimonial response data in public API.
 * 
 * This DTO is used for public endpoints and includes computed fields
 * useful for frontend display with multi-tenant support and rating system.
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
@Schema(description = "Testimonial information for public API")
public class TestimonialResponseDto {

    @Schema(
        description = "Unique identifier of the testimonial", 
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    @JsonProperty("id")
    private UUID id;

    @Schema(
        description = "ID of the educational institution (null for global testimonials)", 
        example = "123e4567-e89b-12d3-a456-426614174000"
    )
    @JsonProperty("tenant_id")
    private UUID tenantId;

    @Schema(
        description = "Name of the educational institution (computed field)", 
        example = "Colegio San Patricio",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("institution_name")
    private String institutionName;

    @Schema(
        description = "Whether this is a global testimonial (applies to entire system)", 
        example = "false",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("is_global")
    private Boolean isGlobal;

    @Schema(
        description = "Full name of the person giving the testimonial", 
        example = "María Elena Rodríguez",
        required = true,
        maxLength = 100
    )
    @JsonProperty("author_name")
    private String authorName;

    @Schema(
        description = "Role or relationship of the author", 
        example = "Madre de familia",
        maxLength = 100
    )
    @JsonProperty("author_role")
    private String authorRole;

    @Schema(
        description = "URL of the author's photo", 
        example = "https://images.nexuscore.com/testimonials/author-photo-1.jpg",
        maxLength = 500
    )
    @JsonProperty("author_photo_url")
    private String authorPhotoUrl;

    @Schema(
        description = "Full author information with role (computed field)", 
        example = "María Elena Rodríguez - Madre de familia",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("author_full_info")
    private String authorFullInfo;

    @Schema(
        description = "Full testimonial content", 
        example = "Estamos muy satisfechos con el sistema NexusCore. La facilidad para hacer seguimiento académico y la comunicación con el colegio ha mejorado significativamente.",
        required = true,
        maxLength = 2000
    )
    @JsonProperty("content")
    private String content;

    @Schema(
        description = "Excerpt of the testimonial for listing views (computed field)", 
        example = "Estamos muy satisfechos con el sistema NexusCore...",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("content_excerpt")
    private String contentExcerpt;

    @Schema(
        description = "Word count of the testimonial (computed field)", 
        example = "45",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("word_count")
    private Integer wordCount;

    @Schema(
        description = "Rating given by the author (1-5 scale)", 
        example = "5",
        minimum = "1",
        maximum = "5"
    )
    @JsonProperty("rating")
    private Integer rating;

    @Schema(
        description = "Visual representation of rating using stars (computed field)", 
        example = "★★★★★",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("rating_stars")
    private String ratingStars;

    @Schema(
        description = "Rating as percentage (computed field)", 
        example = "100.0",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("rating_percentage")
    private Double ratingPercentage;

    @Schema(
        description = "Whether this is a high rating (4-5 stars)", 
        example = "true",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("is_high_rating")
    private Boolean isHighRating;

    @Schema(
        description = "Whether this testimonial is featured", 
        example = "true"
    )
    @JsonProperty("is_featured")
    private Boolean isFeatured;

    @Schema(
        description = "Whether this testimonial is approved for public display", 
        example = "true"
    )
    @JsonProperty("is_approved")
    private Boolean isApproved;

    @Schema(
        description = "Display order for sorting (lower numbers first)", 
        example = "1",
        minimum = "0"
    )
    @JsonProperty("display_order")
    private Integer displayOrder;

    @Schema(
        description = "Whether this testimonial is active", 
        example = "true"
    )
    @JsonProperty("is_active")
    private Boolean isActive;

    @Schema(
        description = "Date and time when the testimonial was created", 
        example = "2024-01-15T14:30:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Schema(
        description = "Date and time when the testimonial was last updated", 
        example = "2024-01-15T16:00:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @Schema(
        description = "Relative time since testimonial creation (computed field)", 
        example = "hace 3 días",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("created_time_ago")
    private String createdTimeAgo;

    /*
     * MAPPING METHODS FROM ENTITY
     */
    
    /**
     * Crear DTO para vista de listado público
     */
    public static TestimonialResponseDto fromEntityForPublic(com.nexuscore.publiccontent.model.Testimonial entity) {
        return fromEntityForPublic(entity, null);
    }

    /**
     * Crear DTO para vista de listado público con información del tenant
     */
    public static TestimonialResponseDto fromEntityForPublic(
            com.nexuscore.publiccontent.model.Testimonial entity, 
            String institutionName) {
        
        if (entity == null) return null;
        
        return TestimonialResponseDto.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .institutionName(institutionName)
                .isGlobal(entity.getTenantId() == null)
                .authorName(entity.getAuthorName())
                .authorRole(entity.getAuthorRole())
                .authorPhotoUrl(entity.getAuthorPhotoUrl())
                .authorFullInfo(entity.getFullAuthorInfo())
                .content(entity.getContent())
                .contentExcerpt(entity.getContentSummary())
                .wordCount(calculateWordCount(entity.getContent()))
                .rating(entity.getRating())
                .ratingStars(entity.getRatingStars())
                .ratingPercentage(entity.getRatingPercentage())
                .isHighRating(entity.isHighRating())
                .isFeatured(entity.getIsFeatured())
                .isApproved(entity.getIsApproved())
                .displayOrder(entity.getDisplayOrder())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdTimeAgo(calculateTimeAgo(entity.getCreatedAt()))
                .build();
    }

    /**
     * Crear DTO con extracto limitado para widgets
     */
    public static TestimonialResponseDto fromEntityForWidget(
            com.nexuscore.publiccontent.model.Testimonial entity, 
            int maxExcerptLength) {
        
        TestimonialResponseDto dto = fromEntityForPublic(entity);
        if (dto != null) {
            // Limitar extracto para widget
            if (dto.getContentExcerpt() != null && dto.getContentExcerpt().length() > maxExcerptLength) {
                dto.setContentExcerpt(dto.getContentExcerpt().substring(0, maxExcerptLength - 3) + "...");
            }
            
            // Solo campos esenciales para widget
            dto.setCreatedAt(null);
            dto.setUpdatedAt(null);
            dto.setCreatedTimeAgo(null);
            dto.setWordCount(null);
            dto.setDisplayOrder(null);
            dto.setIsActive(null);
        }
        
        return dto;
    }

    /**
     * Crear lista de DTOs para listado público
     */
    public static List<TestimonialResponseDto> fromEntitiesForPublic(
            List<com.nexuscore.publiccontent.model.Testimonial> entities) {
        
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }
        
        return entities.stream()
                .map(TestimonialResponseDto::fromEntityForPublic)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Crear lista de DTOs con información de instituciones
     */
    public static List<TestimonialResponseDto> fromEntitiesWithInstitutions(
            List<com.nexuscore.publiccontent.model.Testimonial> entities,
            Map<UUID, String> tenantNames) {
        
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }
        
        return entities.stream()
                .map(entity -> {
                    String institutionName = entity.getTenantId() != null ? 
                        tenantNames.get(entity.getTenantId()) : null;
                    return fromEntityForPublic(entity, institutionName);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /*
     * COMPUTED FIELD CALCULATION METHODS
     */
    
    /**
     * Calcular tiempo relativo desde creación
     */
    private static String calculateTimeAgo(LocalDateTime createdAt) {
        if (createdAt == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(createdAt, now).toMinutes();
        
        if (minutes < 1) return "hace menos de 1 minuto";
        if (minutes == 1) return "hace 1 minuto";
        if (minutes < 60) return "hace " + minutes + " minutos";
        
        long hours = minutes / 60;
        if (hours == 1) return "hace 1 hora";
        if (hours < 24) return "hace " + hours + " horas";
        
        long days = hours / 24;
        if (days == 1) return "hace 1 día";
        if (days < 7) return "hace " + days + " días";
        
        long weeks = days / 7;
        if (weeks == 1) return "hace 1 semana";
        if (weeks < 4) return "hace " + weeks + " semanas";
        
        long months = days / 30;
        if (months == 1) return "hace 1 mes";
        if (months < 12) return "hace " + months + " meses";
        
        long years = days / 365;
        return "hace " + years + (years == 1 ? " año" : " años");
    }

    /**
     * Calcular número de palabras
     */
    private static Integer calculateWordCount(String content) {
        if (content == null || content.trim().isEmpty()) {
            return 0;
        }
        
        String[] words = content.trim().split("\\s+");
        return words.length;
    }

    /*
     * VALIDATION AND UTILITY METHODS
     */
    
    /**
     * Verificar si tiene foto del autor
     */
    public boolean hasAuthorPhoto() {
        return authorPhotoUrl != null && !authorPhotoUrl.trim().isEmpty();
    }

    /**
     * Verificar si tiene rating
     */
    public boolean hasRating() {
        return rating != null && rating >= 1 && rating <= 5;
    }

    /**
     * Verificar si es testimonio visible públicamente
     */
    public boolean isPubliclyVisible() {
        return Boolean.TRUE.equals(isApproved) && Boolean.TRUE.equals(isActive);
    }

    /**
     * Verificar si es testimonio destacado y visible
     */
    public boolean isFeaturedAndVisible() {
        return Boolean.TRUE.equals(isFeatured) && isPubliclyVisible();
    }

    /**
     * Obtener extracto con longitud personalizada
     */
    public String getCustomExcerpt(int maxLength) {
        if (content == null || content.trim().isEmpty()) {
            return "";
        }
        
        if (content.length() <= maxLength) {
            return content;
        }
        
        return content.substring(0, maxLength - 3) + "...";
    }

    /**
     * Verificar si es testimonio reciente (últimos 30 días)
     */
    public boolean isRecent() {
        if (createdAt == null) {
            return false;
        }
        
        LocalDateTime monthAgo = LocalDateTime.now().minusDays(30);
        return createdAt.isAfter(monthAgo);
    }

    /**
     * Obtener inicial del nombre del autor
     */
    public String getAuthorInitial() {
        if (authorName == null || authorName.trim().isEmpty()) {
            return "?";
        }
        
        return authorName.trim().substring(0, 1).toUpperCase();
    }

    /*
     * NESTED DTOs FOR SPECIFIC RESPONSES
     */
    
    /**
     * DTO mínimo para widgets o listados compactos
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Minimal testimonial information for widgets")
    public static class Minimal {
        @Schema(description = "Testimonial ID", required = true)
        @JsonProperty("id")
        private UUID id;
        
        @Schema(description = "Author name", required = true)
        @JsonProperty("author_name")
        private String authorName;
        
        @Schema(description = "Author role")
        @JsonProperty("author_role")
        private String authorRole;
        
        @Schema(description = "Short content excerpt")
        @JsonProperty("excerpt")
        private String excerpt;
        
        @Schema(description = "Rating stars")
        @JsonProperty("rating_stars")
        private String ratingStars;
        
        @Schema(description = "Whether testimonial is featured")
        @JsonProperty("is_featured")
        private Boolean isFeatured;
        
        public static Minimal fromEntity(com.nexuscore.publiccontent.model.Testimonial entity) {
            if (entity == null) return null;
            
            return Minimal.builder()
                    .id(entity.getId())
                    .authorName(entity.getAuthorName())
                    .authorRole(entity.getAuthorRole())
                    .excerpt(entity.getContentSummary(80))  // Extracto muy corto
                    .ratingStars(entity.getRatingStars())
                    .isFeatured(entity.getIsFeatured())
                    .build();
        }
    }

    /**
     * DTO para estadísticas de testimonios
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Testimonial statistics")
    public static class Stats {
        @Schema(description = "Average rating", example = "4.8")
        @JsonProperty("average_rating")
        private Double averageRating;
        
        @Schema(description = "Total number of testimonials", example = "150")
        @JsonProperty("total_count")
        private Integer totalCount;
        
        @Schema(description = "Number of featured testimonials", example = "12")
        @JsonProperty("featured_count")
        private Integer featuredCount;
        
        @Schema(description = "Rating distribution", example = "{\"5\": 120, \"4\": 25, \"3\": 3, \"2\": 1, \"1\": 1}")
        @JsonProperty("rating_distribution")
        private Map<Integer, Integer> ratingDistribution;
        
        public static Stats fromEntities(List<com.nexuscore.publiccontent.model.Testimonial> entities) {
            if (entities == null || entities.isEmpty()) {
                return Stats.builder()
                        .averageRating(0.0)
                        .totalCount(0)
                        .featuredCount(0)
                        .ratingDistribution(new HashMap<>())
                        .build();
            }
            
            // Calcular estadísticas
            double avgRating = entities.stream()
                    .filter(t -> t.getRating() != null)
                    .mapToInt(com.nexuscore.publiccontent.model.Testimonial::getRating)
                    .average()
                    .orElse(0.0);
            
            int featuredCount = (int) entities.stream()
                    .filter(t -> Boolean.TRUE.equals(t.getIsFeatured()))
                    .count();
            
            Map<Integer, Integer> distribution = new HashMap<>();
            entities.stream()
                    .filter(t -> t.getRating() != null)
                    .forEach(t -> distribution.merge(t.getRating(), 1, Integer::sum));
            
            return Stats.builder()
                    .averageRating(Math.round(avgRating * 10.0) / 10.0)
                    .totalCount(entities.size())
                    .featuredCount(featuredCount)
                    .ratingDistribution(distribution)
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
        
        public static TestimonialResponseDto forHomePage(com.nexuscore.publiccontent.model.Testimonial entity) {
            return fromEntityForWidget(entity, 120);  // Extracto corto para home
        }
        
        public static TestimonialResponseDto forInstitutionDetail(
                com.nexuscore.publiccontent.model.Testimonial entity, 
                String institutionName) {
            return fromEntityForPublic(entity, institutionName);
        }
        
        public static List<TestimonialResponseDto> forCarousel(
                List<com.nexuscore.publiccontent.model.Testimonial> entities) {
            return entities.stream()
                    .map(entity -> fromEntityForWidget(entity, 150))
                    .limit(5)  // Máximo 5 para carousel
                    .collect(Collectors.toList());
        }
        
        public static List<TestimonialResponseDto> forFeaturedSection(
                List<com.nexuscore.publiccontent.model.Testimonial> entities) {
            return entities.stream()
                    .filter(entity -> Boolean.TRUE.equals(entity.getIsFeatured()))
                    .map(TestimonialResponseDto::fromEntityForPublic)
                    .collect(Collectors.toList());
        }
    }
}
