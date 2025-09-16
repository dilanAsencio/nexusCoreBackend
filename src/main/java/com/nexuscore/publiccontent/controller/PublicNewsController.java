package com.nexuscore.publiccontent.controller;

import com.nexuscore.common.exception.ApiResponse;
import com.nexuscore.publiccontent.dto.NewsArticleDetailDto;
import com.nexuscore.publiccontent.dto.NewsArticleResponseDto;
import com.nexuscore.publiccontent.dto.NewsSearchRequestDto;
import com.nexuscore.publiccontent.model.NewsArticle;
import com.nexuscore.publiccontent.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Public REST controller for news articles.
 * 
 * This controller provides public API endpoints for accessing news content
 * without authentication. All endpoints are designed for public consumption
 * and include appropriate caching headers.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/public/news")
@RequiredArgsConstructor
@Tag(name = "Public News API", description = "Public endpoints for news articles and content")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PublicNewsController {

    private final NewsService newsService;

    /*
     * PUBLIC NEWS ENDPOINTS
     */
    
    /**
     * Gets all published news articles with pagination.
     * 
     * @param page Page number (0-based, default: 0)
     * @param size Page size (default: 20, max: 100)
     * @return Page of published news articles
     */
    @GetMapping
    @Operation(
        summary = "Get published news articles",
        description = "Retrieves a paginated list of all published news articles"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved news articles",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Page<NewsArticleResponseDto>>> getPublishedNews(
            @Parameter(description = "Page number (0-based)") 
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") 
            @RequestParam(defaultValue = "20") int size) {
        
        log.debug("Getting published news - page: {}, size: {}", page, size);
        
        // Validate page size
        if (size > 100) {
            size = 100;
        }
        
        Page<NewsArticle> articles = newsService.getPublishedArticles(page, size);
        Page<NewsArticleResponseDto> responseDto = articles.map(this::mapToResponseDto);
        
        ApiResponse<Page<NewsArticleResponseDto>> response = ApiResponse.<Page<NewsArticleResponseDto>>builder()
                .success(true)
                .data(responseDto)
                .message("News articles retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(15)))
                .body(response);
    }

    /**
     * Gets featured news articles.
     * 
     * @param limit Maximum number of featured articles (default: 5, max: 20)
     * @return List of featured news articles
     */
    @GetMapping("/featured")
    @Operation(
        summary = "Get featured news articles",
        description = "Retrieves a list of featured news articles for homepage display"
    )
    public ResponseEntity<ApiResponse<List<NewsArticleResponseDto>>> getFeaturedNews(
            @Parameter(description = "Maximum number of articles") 
            @RequestParam(defaultValue = "5") int limit) {
        
        log.debug("Getting featured news - limit: {}", limit);
        
        // Validate limit
        if (limit > 20) {
            limit = 20;
        }
        
        List<NewsArticle> articles = newsService.getFeaturedArticles(limit);
        List<NewsArticleResponseDto> responseDto = articles.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
        
        ApiResponse<List<NewsArticleResponseDto>> response = ApiResponse.<List<NewsArticleResponseDto>>builder()
                .success(true)
                .data(responseDto)
                .message("Featured news articles retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(response);
    }

    /**
     * Gets recent news articles.
     * 
     * @param limit Maximum number of recent articles (default: 10, max: 50)
     * @return List of recent news articles
     */
    @GetMapping("/recent")
    @Operation(
        summary = "Get recent news articles",
        description = "Retrieves a list of recently published news articles"
    )
    public ResponseEntity<ApiResponse<List<NewsArticleResponseDto>>> getRecentNews(
            @Parameter(description = "Maximum number of articles") 
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("Getting recent news - limit: {}", limit);
        
        // Validate limit
        if (limit > 50) {
            limit = 50;
        }
        
        List<NewsArticle> articles = newsService.getRecentArticles(limit);
        List<NewsArticleResponseDto> responseDto = articles.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
        
        ApiResponse<List<NewsArticleResponseDto>> response = ApiResponse.<List<NewsArticleResponseDto>>builder()
                .success(true)
                .data(responseDto)
                .message("Recent news articles retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
                .body(response);
    }

    /**
     * Gets most viewed news articles.
     * 
     * @param limit Maximum number of popular articles (default: 10, max: 50)
     * @return List of most viewed news articles
     */
    @GetMapping("/popular")
    @Operation(
        summary = "Get popular news articles",
        description = "Retrieves a list of most viewed news articles"
    )
    public ResponseEntity<ApiResponse<List<NewsArticleResponseDto>>> getPopularNews(
            @Parameter(description = "Maximum number of articles") 
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("Getting popular news - limit: {}", limit);
        
        // Validate limit
        if (limit > 50) {
            limit = 50;
        }
        
        List<NewsArticle> articles = newsService.getMostViewedArticles(limit);
        List<NewsArticleResponseDto> responseDto = articles.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
        
        ApiResponse<List<NewsArticleResponseDto>> response = ApiResponse.<List<NewsArticleResponseDto>>builder()
                .success(true)
                .data(responseDto)
                .message("Popular news articles retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(30)))
                .body(response);
    }

    /**
     * Gets a specific news article by slug.
     * 
     * @param slug Article slug
     * @return News article details
     */
    @GetMapping("/{slug}")
    @Operation(
        summary = "Get news article by slug",
        description = "Retrieves a specific news article by its URL-friendly slug"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Article found and retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Article not found"
        )
    })
    public ResponseEntity<ApiResponse<NewsArticleDetailDto>> getNewsArticleBySlug(
            @Parameter(description = "Article slug") 
            @PathVariable String slug) {
        
        log.debug("Getting news article by slug: {}", slug);
        
        Optional<NewsArticle> articleOpt = newsService.getPublishedArticleBySlug(slug);
        
        if (articleOpt.isEmpty()) {
            ApiResponse<NewsArticleDetailDto> response = ApiResponse.<NewsArticleDetailDto>builder()
                    .success(false)
                    .message("Article not found")
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        NewsArticle article = articleOpt.get();
        NewsArticleDetailDto responseDto = mapToDetailDto(article);
        
        // Increment view count asynchronously
        newsService.incrementViewCount(article.getId());
        
        ApiResponse<NewsArticleDetailDto> response = ApiResponse.<NewsArticleDetailDto>builder()
                .success(true)
                .data(responseDto)
                .message("Article retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(15)))
                .body(response);
    }

    /**
     * Searches news articles.
     * 
     * @param searchRequest Search parameters
     * @return Page of matching news articles
     */
    @PostMapping("/search")
    @Operation(
        summary = "Search news articles",
        description = "Searches news articles based on various criteria"
    )
    public ResponseEntity<ApiResponse<Page<NewsArticleResponseDto>>> searchNews(
            @RequestBody NewsSearchRequestDto searchRequest) {
        
        log.debug("Searching news articles with criteria: {}", searchRequest);
        
        Page<NewsArticle> articles;
        
        // Apply search filters
        if (searchRequest.getSearch() != null && !searchRequest.getSearch().trim().isEmpty()) {
            articles = newsService.searchPublishedArticles(
                    searchRequest.getSearch(), 
                    searchRequest.getPage(), 
                    searchRequest.getSize()
            );
        } else if (searchRequest.getAuthor() != null && !searchRequest.getAuthor().trim().isEmpty()) {
            articles = newsService.getArticlesByAuthor(
                    searchRequest.getAuthor(), 
                    searchRequest.getPage(), 
                    searchRequest.getSize()
            );
        } else if (searchRequest.getTag() != null && !searchRequest.getTag().trim().isEmpty()) {
            articles = newsService.getArticlesByTag(
                    searchRequest.getTag(), 
                    searchRequest.getPage(), 
                    searchRequest.getSize()
            );
        } else {
            articles = newsService.getPublishedArticles(searchRequest.getPage(), searchRequest.getSize());
        }
        
        Page<NewsArticleResponseDto> responseDto = articles.map(this::mapToResponseDto);
        
        ApiResponse<Page<NewsArticleResponseDto>> response = ApiResponse.<Page<NewsArticleResponseDto>>builder()
                .success(true)
                .data(responseDto)
                .message("Search completed successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
                .body(response);
    }

    /**
     * Gets available tags for filtering.
     * 
     * @return List of available tags
     */
    @GetMapping("/tags")
    @Operation(
        summary = "Get available tags",
        description = "Retrieves a list of all available tags for filtering news articles"
    )
    public ResponseEntity<ApiResponse<List<String>>> getAvailableTags() {
        log.debug("Getting available tags");
        
        List<String> tags = newsService.getAvailableTags();
        
        ApiResponse<List<String>> response = ApiResponse.<List<String>>builder()
                .success(true)
                .data(tags)
                .message("Tags retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(response);
    }

    /**
     * Gets available authors for filtering.
     * 
     * @return List of available authors
     */
    @GetMapping("/authors")
    @Operation(
        summary = "Get available authors",
        description = "Retrieves a list of all available authors for filtering news articles"
    )
    public ResponseEntity<ApiResponse<List<String>>> getAvailableAuthors() {
        log.debug("Getting available authors");
        
        List<String> authors = newsService.getAvailableAuthors();
        
        ApiResponse<List<String>> response = ApiResponse.<List<String>>builder()
                .success(true)
                .data(authors)
                .message("Authors retrieved successfully")
                .build();
        
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(response);
    }

    /*
     * MAPPING METHODS
     */
    
    /**
     * Maps NewsArticle entity to NewsArticleResponseDto.
     * 
     * @param article NewsArticle entity
     * @return NewsArticleResponseDto
     */
    private NewsArticleResponseDto mapToResponseDto(NewsArticle article) {
        return NewsArticleResponseDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .summary(article.getSummary())
                .featuredImageUrl(article.getFeaturedImageUrl())
                .author(article.getAuthor())
                .isFeatured(article.getIsFeatured())
                .publishedAt(article.getPublishedAt())
                .slug(article.getSlug())
                .viewCount(article.getViewCount())
                .tags(article.getTags())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .readingTime(article.getEstimatedReadingTime())
                .isRecent(article.isRecentlyPublished())
                .build();
    }

    /**
     * Maps NewsArticle entity to NewsArticleDetailDto.
     * 
     * @param article NewsArticle entity
     * @return NewsArticleDetailDto
     */
    private NewsArticleDetailDto mapToDetailDto(NewsArticle article) {
        return NewsArticleDetailDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .summary(article.getSummary())
                .featuredImageUrl(article.getFeaturedImageUrl())
                .author(article.getAuthor())
                .isFeatured(article.getIsFeatured())
                .publishedAt(article.getPublishedAt())
                .slug(article.getSlug())
                .viewCount(article.getViewCount())
                .tags(article.getTags())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .readingTime(article.getEstimatedReadingTime())
                .isRecent(article.isRecentlyPublished())
                .displaySummary(article.getDisplaySummary())
                .build();
    }
}
