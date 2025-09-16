package com.nexuscore.publiccontent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for detailed news article data in public API.
 * 
 * This DTO includes the full article content and is used for individual
 * article pages where the complete content is needed.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for detailed news article data")
public class NewsArticleDetailDto {

    @Schema(description = "Article unique identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Article title", example = "Nuevas funcionalidades en NexusCore Académico")
    private String title;

    @Schema(description = "Full article content", example = "En esta actualización presentamos...")
    private String content;

    @Schema(description = "Article summary or excerpt", example = "Descubre las últimas mejoras...")
    private String summary;

    @Schema(description = "URL of the featured image", example = "https://example.com/images/featured.jpg")
    @JsonProperty("featured_image_url")
    private String featuredImageUrl;

    @Schema(description = "Article author name", example = "Equipo NexusCore")
    private String author;

    @Schema(description = "Whether the article is featured", example = "true")
    @JsonProperty("is_featured")
    private Boolean isFeatured;

    @Schema(description = "Article publication date", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("published_at")
    private LocalDateTime publishedAt;

    @Schema(description = "URL-friendly article slug", example = "nuevas-funcionalidades-nexuscore")
    private String slug;

    @Schema(description = "Number of views", example = "1250")
    @JsonProperty("view_count")
    private Integer viewCount;

    @Schema(description = "Article tags", example = "[\"actualizaciones\", \"funcionalidades\", \"sistema\"]")
    private List<String> tags;

    @Schema(description = "Article creation date", example = "2025-01-15T09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Schema(description = "Article last update date", example = "2025-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @Schema(description = "Estimated reading time in minutes", example = "5")
    @JsonProperty("reading_time")
    private Integer readingTime;

    @Schema(description = "Whether the article was published recently (within 7 days)", example = "true")
    @JsonProperty("is_recent")
    private Boolean isRecent;

    @Schema(description = "Display summary for list views", example = "Descubre las últimas mejoras...")
    @JsonProperty("display_summary")
    private String displaySummary;
}
