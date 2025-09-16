package com.nexuscore.publiccontent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * DTO for news article search request parameters.
 * 
 * This DTO is used for search and filtering operations in the public API.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO for news article search request")
public class NewsSearchRequestDto {

    @Schema(description = "Search term for title, content, or summary", example = "funcionalidades")
    private String search;

    @Schema(description = "Author name to filter by", example = "Equipo NexusCore")
    private String author;

    @Schema(description = "Tag to filter by", example = "actualizaciones")
    private String tag;

    @Schema(description = "Whether to show only featured articles", example = "false")
    @Builder.Default
    private Boolean featured = false;

    @Schema(description = "Page number (0-based)", example = "0", minimum = "0")
    @Min(value = 0, message = "Page number must be 0 or greater")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "Page size", example = "20", minimum = "1", maximum = "100")
    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size cannot exceed 100")
    @Builder.Default
    private Integer size = 20;

    @Schema(description = "Sort field", example = "publishedAt", allowableValues = {"publishedAt", "viewCount", "title"})
    @Builder.Default
    private String sortBy = "publishedAt";

    @Schema(description = "Sort direction", example = "desc", allowableValues = {"asc", "desc"})
    @Builder.Default
    private String sortDirection = "desc";
}
