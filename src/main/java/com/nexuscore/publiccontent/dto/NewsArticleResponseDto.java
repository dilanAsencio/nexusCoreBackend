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
 * DTO for news article response data in public API.
 * 
 * This DTO is used for public endpoints and includes computed fields
 * useful for frontend display with multiple levels of detail.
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
@Schema(description = "News article information for public API")
public class NewsArticleResponseDto {

    @Schema(
        description = "Unique identifier of the news article", 
        example = "550e8400-e29b-41d4-a716-446655440000",
        required = true
    )
    @JsonProperty("id")
    private UUID id;

    @Schema(
        description = "Title of the news article", 
        example = "NexusCore Académico presenta nuevas funcionalidades",
        required = true,
        maxLength = 200
    )
    @JsonProperty("title")
    private String title;

    @Schema(
        description = "Summary or excerpt of the article", 
        example = "Descubre las últimas mejoras en nuestro sistema de gestión académica...",
        maxLength = 500
    )
    @JsonProperty("summary")
    private String summary;

    @Schema(
        description = "Full content of the article (only in detailed view)", 
        example = "El sistema NexusCore Académico ha implementado nuevas funcionalidades..."
    )
    @JsonProperty("content")
    private String content;  // Solo se incluye en vista detallada

    @Schema(
        description = "URL of the featured image", 
        example = "https://images.nexuscore.com/news/featured-image-1.jpg",
        maxLength = 500
    )
    @JsonProperty("featured_image_url")
    private String featuredImageUrl;

    @Schema(
        description = "Author of the article", 
        example = "Equipo NexusCore",
        maxLength = 100
    )
    @JsonProperty("author")
    private String author;

    @Schema(
        description = "Whether this article is featured", 
        example = "true"
    )
    @JsonProperty("is_featured")
    private Boolean isFeatured;

    @Schema(
        description = "Publication status of the article", 
        example = "true"
    )
    @JsonProperty("is_published")
    private Boolean isPublished;

    @Schema(
        description = "URL-friendly identifier for the article", 
        example = "nexuscore-presenta-nuevas-funcionalidades",
        maxLength = 200
    )
    @JsonProperty("slug")
    private String slug;

    @Schema(
        description = "Number of times this article has been viewed", 
        example = "1250",
        minimum = "0"
    )
    @JsonProperty("view_count")
    private Integer viewCount;

    @Schema(
        description = "Tags associated with the article", 
        example = "[\"tecnología\", \"educación\", \"novedades\"]"
    )
    @JsonProperty("tags")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    @Schema(
        description = "Date and time when the article was published", 
        example = "2024-01-15T10:30:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("published_at")
    private LocalDateTime publishedAt;

    @Schema(
        description = "Date and time when the article was created", 
        example = "2024-01-15T08:00:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Schema(
        description = "Date and time when the article was last updated", 
        example = "2024-01-15T12:00:00"
    )
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @Schema(
        description = "Display summary for listing views (computed field)", 
        example = "Descubre las últimas mejoras en nuestro sistema...",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("display_summary")
    private String displaySummary;

    @Schema(
        description = "Relative time since publication (computed field)", 
        example = "hace 2 días",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("published_time_ago")
    private String publishedTimeAgo;

    @Schema(
        description = "Estimated reading time in minutes (computed field)", 
        example = "3 minutos de lectura",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("reading_time")
    private String readingTime;

    @Schema(
        description = "Public URL to access this article", 
        example = "https://nexuscore.com/news/nexuscore-presenta-nuevas-funcionalidades",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("public_url")
    private String publicUrl;

    /*
     * MAPPING METHODS FROM ENTITY
     */
    
    /**
     * Crear DTO para vista de listado (sin contenido completo)
     */
    public static NewsArticleResponseDto fromEntityForList(com.nexuscore.publiccontent.model.NewsArticle entity) {
        if (entity == null) return null;
        
        return NewsArticleResponseDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .summary(entity.getSummary())
                .featuredImageUrl(entity.getFeaturedImageUrl())
                .author(entity.getAuthor())
                .isFeatured(entity.getIsFeatured())
                .isPublished(entity.getIsPublished())
                .slug(entity.getSlug())
                .viewCount(entity.getViewCount())
                .tags(entity.getTags() != null ? new ArrayList<>(entity.getTags()) : new ArrayList<>())
                .publishedAt(entity.getPublishedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                // Campos computados
                .displaySummary(entity.getDisplaySummary())
                .publishedTimeAgo(calculateTimeAgo(entity.getPublishedAt()))
                .readingTime(calculateReadingTime(entity.getContent()))
                .publicUrl(generatePublicUrl(entity.getSlug()))
                // NO incluir content para listados
                .build();
    }

    /**
     * Crear DTO para vista detallada (con contenido completo)
     */
    public static NewsArticleResponseDto fromEntityForDetail(com.nexuscore.publiccontent.model.NewsArticle entity) {
        if (entity == null) return null;
        
        NewsArticleResponseDto dto = fromEntityForList(entity);
        // Agregar contenido completo para vista detallada
        dto.setContent(entity.getContent());
        
        return dto;
    }

    /**
     * Crear lista de DTOs para listado
     */
    public static List<NewsArticleResponseDto> fromEntitiesForList(List<com.nexuscore.publiccontent.model.NewsArticle> entities) {
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }
        
        return entities.stream()
                .map(NewsArticleResponseDto::fromEntityForList)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /*
     * COMPUTED FIELD CALCULATION METHODS
     */
    
    /**
     * Calcular tiempo relativo desde publicación
     */
    private static String calculateTimeAgo(LocalDateTime publishedAt) {
        if (publishedAt == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(publishedAt, now).toMinutes();
        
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
     * Calcular tiempo estimado de lectura
     */
    private static String calculateReadingTime(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "1 minuto de lectura";
        }
        
        // Promedio: 200 palabras por minuto
        String[] words = content.trim().split("\\s+");
        int wordCount = words.length;
        int minutes = Math.max(1, (int) Math.ceil(wordCount / 200.0));
        
        return minutes + (minutes == 1 ? " minuto de lectura" : " minutos de lectura");
    }

    /**
     * Generar URL pública del artículo
     */
    private static String generatePublicUrl(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            return null;
        }
        
        // TODO: Configurar base URL desde configuración del sistema
        return "https://nexuscore.com/news/" + slug;
    }

    /*
     * VALIDATION AND UTILITY METHODS
     */
    
    /**
     * Verificar si tiene contenido para mostrar
     */
    public boolean hasContent() {
        return content != null && !content.trim().isEmpty();
    }

    /**
     * Verificar si tiene imagen destacada
     */
    public boolean hasFeaturedImage() {
        return featuredImageUrl != null && !featuredImageUrl.trim().isEmpty();
    }

    /**
     * Verificar si tiene tags
     */
    public boolean hasTags() {
        return tags != null && !tags.isEmpty();
    }

    /**
     * Obtener resumen efectivo (summary o extracto del content)
     */
    public String getEffectiveSummary() {
        if (summary != null && !summary.trim().isEmpty()) {
            return summary;
        }
        
        if (displaySummary != null && !displaySummary.trim().isEmpty()) {
            return displaySummary;
        }
        
        return "Artículo sin resumen disponible";
    }

    /**
     * Verificar si el artículo está publicado recientemente (últimos 7 días)
     */
    public boolean isRecent() {
        if (publishedAt == null) {
            return false;
        }
        
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        return publishedAt.isAfter(weekAgo);
    }

    /**
     * Obtener primer tag (para mostrar categoría principal)
     */
    public String getPrimaryTag() {
        return (tags != null && !tags.isEmpty()) ? tags.get(0) : null;
    }

    /*
     * NESTED DTOs FOR COMPLEX RESPONSES
     */
    
    /**
     * DTO específico para listados mínimos (solo campos esenciales)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Minimal news article information for compact listings")
    public static class Minimal {
        @Schema(description = "Article ID", required = true)
        @JsonProperty("id")
        private UUID id;
        
        @Schema(description = "Article title", required = true)
        @JsonProperty("title")
        private String title;
        
        @Schema(description = "Article slug", required = true)
        @JsonProperty("slug")
        private String slug;
        
        @Schema(description = "Whether article is featured")
        @JsonProperty("is_featured")
        private Boolean isFeatured;
        
        @Schema(description = "Publication date")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @JsonProperty("published_at")
        private LocalDateTime publishedAt;
        
        public static Minimal fromEntity(com.nexuscore.publiccontent.model.NewsArticle entity) {
            if (entity == null) return null;
            
            return Minimal.builder()
                    .id(entity.getId())
                    .title(entity.getTitle())
                    .slug(entity.getSlug())
                    .isFeatured(entity.getIsFeatured())
                    .publishedAt(entity.getPublishedAt())
                    .build();
        }
    }

    /**
     * DTO para metadatos del artículo (estadísticas)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "News article metadata and statistics")
    public static class Metadata {
        @Schema(description = "View count", example = "1250")
        @JsonProperty("view_count")
        private Integer viewCount;
        
        @Schema(description = "Reading time estimate", example = "3 minutos de lectura")
        @JsonProperty("reading_time")
        private String readingTime;
        
        @Schema(description = "Time since publication", example = "hace 2 días")
        @JsonProperty("published_time_ago")
        private String publishedTimeAgo;
        
        @Schema(description = "Article tags")
        @JsonProperty("tags")
        private List<String> tags;
        
        public static Metadata fromEntity(com.nexuscore.publiccontent.model.NewsArticle entity) {
            return Metadata.builder()
                    .viewCount(entity.getViewCount())
                    .readingTime(calculateReadingTime(entity.getContent()))
                    .publishedTimeAgo(calculateTimeAgo(entity.getPublishedAt()))
                    .tags(entity.getTags())
                    .build();
        }
    }

    /*
     * CUSTOM BUILDER FOR DIFFERENT VIEWS
     */
    
    /**
     * Builder fluido para diferentes tipos de respuesta
     */
    public static class ResponseBuilder {
        
        public static NewsArticleResponseDto forPublicList(com.nexuscore.publiccontent.model.NewsArticle entity) {
            return fromEntityForList(entity);
        }
        
        public static NewsArticleResponseDto forPublicDetail(com.nexuscore.publiccontent.model.NewsArticle entity) {
            return fromEntityForDetail(entity);
        }
        
        public static NewsArticleResponseDto forFeaturedWidget(com.nexuscore.publiccontent.model.NewsArticle entity) {
            NewsArticleResponseDto dto = fromEntityForList(entity);
            
            // Para widget destacado, limitar el resumen
            if (dto.getDisplaySummary() != null && dto.getDisplaySummary().length() > 100) {
                dto.setDisplaySummary(dto.getDisplaySummary().substring(0, 100) + "...");
            }
            
            // Solo incluir campos necesarios para widget
            dto.setCreatedAt(null);
            dto.setUpdatedAt(null);
            dto.setViewCount(null);
            
            return dto;
        }
        
        public static List<NewsArticleResponseDto> forRssFeed(List<com.nexuscore.publiccontent.model.NewsArticle> entities) {
            return entities.stream()
                    .map(entity -> {
                        NewsArticleResponseDto dto = fromEntityForDetail(entity);
                        // Para RSS, incluir contenido completo pero limpiar HTML si existe
                        if (dto.getContent() != null) {
                            dto.setContent(dto.getContent().replaceAll("<[^>]*>", ""));
                        }
                        return dto;
                    })
                    .collect(Collectors.toList());
        }
    }
}