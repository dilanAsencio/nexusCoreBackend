package com.nexuscore.publiccontent.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.nexuscore.publiccontent.dto.NewsArticleResponseDto;
import com.nexuscore.publiccontent.model.NewsArticle;
import com.nexuscore.publiccontent.repository.NewsArticleRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-only public news service.
 * <p>
 * Provides public access to published and featured news articles with
 * pagination and mapping to response DTOs. Enforces public visibility
 * (isPublished = true, isActive = true) and prepares hooks for caching.
 * </p>
 *
 * <ul>
 *   <li>List published news</li>
 *   <li>List featured news</li>
 *   <li>Find by id or slug</li>
 *   <li>Simple full-text search over title/summary/content</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NewsService {

    private final NewsArticleRepository newsArticleRepository;

    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 50;

    /**
     * Get published & active news articles with pagination.
     *
     * @param pageable page request (sorting by publishedAt desc recommended)
     * @return page of NewsArticleResponseDto
     */
    @Cacheable(value = "public-news", keyGenerator = "publicApiKeyGenerator")
    public Page<NewsArticleResponseDto> getPublished(Pageable pageable) {
        log.debug("Fetching published news. pageable={}", pageable);
        
        Page<NewsArticle> page = newsArticleRepository.findAllPublishedArticles(pageable);
        
        log.info("Fetched {} news items (page {} of {})",
                page.getNumberOfElements(), page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get a limited list of featured news (published & active).
     *
     * @param limit maximum number of featured articles
     * @return list of NewsArticleResponseDto
     */
    @Cacheable(value = "public-news-featured", key = "#limit")
    public List<NewsArticleResponseDto> getFeatured(int limit) {
        log.debug("Fetching featured news. limit={}", limit);
        
        int safeLimit = validateLimit(limit);
        List<NewsArticle> articles = newsArticleRepository.findLatestFeaturedForHomepage(
                org.springframework.data.domain.PageRequest.of(0, safeLimit));
        
        if (articles.size() > safeLimit) {
            articles = articles.subList(0, safeLimit);
        }
        
        List<NewsArticleResponseDto> result = articles.stream()
                .map(this::mapToDto)
                .toList();
        
        log.info("Fetched {} featured news", result.size());
        
        return result;
    }

    /**
     * Find a published news article by its slug.
     *
     * @param slug unique slug
     * @return optional NewsArticleResponseDto if exists and is published
     */
    @Cacheable(value = "public-news-by-slug", key = "#slug")
    public Optional<NewsArticleResponseDto> findBySlug(String slug) {
        log.debug("Finding news by slug: {}", slug);
        
        if (slug == null || slug.trim().isEmpty()) {
            log.warn("News slug is null or empty");
            return Optional.empty();
        }
        
        Optional<NewsArticle> article = newsArticleRepository.findBySlugAndPublished(slug.trim());
        
        if (article.isEmpty()) {
            log.warn("News not found for slug={}", slug);
            return Optional.empty();
        }
        
        log.info("Found news for slug: {}", slug);
        return Optional.of(mapToDto(article.get()));
    }

    /**
     * Find a published news article by id.
     *
     * @param id article id
     * @return optional NewsArticleResponseDto if exists and is published
     */
    public Optional<NewsArticleResponseDto> findById(UUID id) {
        log.debug("Finding news by id: {}", id);
        
        if (id == null) {
            log.warn("News id is null");
            return Optional.empty();
        }
        
        Optional<NewsArticle> article = newsArticleRepository.findById(id)
                .filter(a -> a.getIsPublished() && a.getIsActive());
        
        if (article.isEmpty()) {
            log.warn("News not found for id={}", id);
            return Optional.empty();
        }
        
        log.info("Found news for id: {}", id);
        return Optional.of(mapToDto(article.get()));
    }

    /**
     * Basic full-text search in published news (title/summary/content).
     *
     * @param query text query
     * @param pageable pagination
     * @return page of NewsArticleResponseDto
     */
    public Page<NewsArticleResponseDto> search(String query, Pageable pageable) {
        log.debug("Searching news. query='{}', pageable={}", query, pageable);
        
        if (query == null || query.isBlank()) {
            log.warn("Search query is null or blank");
            return Page.empty(pageable);
        }
        
        Page<NewsArticle> page = newsArticleRepository.searchPublishedArticles(query.trim(), pageable);
        
        log.info("Search '{}' returned {} items", query, page.getNumberOfElements());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get recent published news articles.
     *
     * @param limit maximum number of recent articles
     * @return list of recent NewsArticleResponseDto
     */
    public List<NewsArticleResponseDto> getRecent(int limit) {
        log.debug("Fetching recent news. limit={}", limit);
        
        int safeLimit = validateLimit(limit);
        List<NewsArticle> articles = newsArticleRepository.findRecentPublishedArticles(
                org.springframework.data.domain.PageRequest.of(0, safeLimit));
        
        List<NewsArticleResponseDto> result = articles.stream()
                .map(this::mapToDto)
                .toList();
        
        log.info("Fetched {} recent news", result.size());
        
        return result;
    }

    /**
     * Get high view count news articles.
     *
     * @param limit maximum number of popular articles
     * @return list of popular NewsArticleResponseDto
     */
    public List<NewsArticleResponseDto> getPopular(int limit) {
        log.debug("Fetching popular news. limit={}", limit);
        
        int safeLimit = validateLimit(limit);
        List<NewsArticle> articles = newsArticleRepository.findMostViewedArticles(
                org.springframework.data.domain.PageRequest.of(0, safeLimit));
        
        List<NewsArticleResponseDto> result = articles.stream()
                .map(this::mapToDto)
                .toList();
        
        log.info("Fetched {} popular news", result.size());
        
        return result;
    }

    /**
     * Get news articles by tag.
     *
     * @param tag tag to search for
     * @param pageable pagination
     * @return page of NewsArticleResponseDto
     */
    public Page<NewsArticleResponseDto> getByTag(String tag, Pageable pageable) {
        log.debug("Fetching news by tag: {}, pageable={}", tag, pageable);
        
        if (tag == null || tag.trim().isEmpty()) {
            log.warn("Tag is null or empty");
            return Page.empty(pageable);
        }
        
        Page<NewsArticle> page = newsArticleRepository.findByTagContaining(tag.trim(), pageable);
        
        log.info("Found {} news articles for tag: {}", page.getNumberOfElements(), tag);
        
        return page.map(this::mapToDto);
    }

    /**
     * Get news articles by author.
     *
     * @param author author name to search for
     * @param pageable pagination
     * @return page of NewsArticleResponseDto
     */
    public Page<NewsArticleResponseDto> getByAuthor(String author, Pageable pageable) {
        log.debug("Fetching news by author: {}, pageable={}", author, pageable);
        
        if (author == null || author.trim().isEmpty()) {
            log.warn("Author is null or empty");
            return Page.empty(pageable);
        }
        
        Page<NewsArticle> page = newsArticleRepository.findByAuthorContainingIgnoreCase(author.trim(), pageable);
        
        log.info("Found {} news articles for author: {}", page.getNumberOfElements(), author);
        
        return page.map(this::mapToDto);
    }

    /**
     * Get news statistics.
     *
     * @return map containing news statistics
     */
    public java.util.Map<String, Object> getStatistics() {
        log.debug("Getting news statistics");
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        Long totalPublished = newsArticleRepository.countPublishedArticles();
        Long totalFeatured = newsArticleRepository.countFeaturedArticles();
        
        stats.put("totalPublished", totalPublished);
        stats.put("totalFeatured", totalFeatured);
        
        log.info("Retrieved news statistics: {} published, {} featured", totalPublished, totalFeatured);
        
        return stats;
    }

    /**
     * Increment view count for a news article (async operation).
     *
     * @param articleId article id to increment views
     */
    @Async
    public void incrementViewCount(UUID articleId) {
        log.debug("Incrementing view count for article: {}", articleId);
        try {
            newsArticleRepository.incrementViewCount(articleId);
            log.info("View count incremented for article: {}", articleId);
        } catch (Exception e) {
            log.error("Failed to increment view count for article: {}", articleId, e);
        }
    }

    /**
     * Get all available tags from published articles.
     *
     * @return list of distinct tags
     */
    @Cacheable(value = "news-tags", key = "'all'")
    public List<String> getAvailableTags() {
        log.debug("Getting available news tags");
        List<String> tags = newsArticleRepository.findDistinctTags();
        log.info("Found {} distinct news tags", tags.size());
        return tags;
    }

    /**
     * Get all available authors from published articles.
     *
     * @return list of distinct authors
     */
    @Cacheable(value = "news-authors", key = "'all'")
    public List<String> getAvailableAuthors() {
        log.debug("Getting available news authors");
        List<String> authors = newsArticleRepository.findDistinctAuthors();
        log.info("Found {} distinct news authors", authors.size());
        return authors;
    }

    /*
     * PRIVATE UTILITY METHODS
     */

    /**
     * Map NewsArticle entity to NewsArticleResponseDto.
     *
     * @param entity source entity
     * @return response dto
     */
    private NewsArticleResponseDto mapToDto(NewsArticle entity) {
        return NewsArticleResponseDto.fromEntityForList(entity);
    }

    /**
     * Validate and normalize limit parameter.
     *
     * @param limit input limit
     * @return validated limit within bounds
     */
    private int validateLimit(int limit) {
        if (limit < MIN_LIMIT) {
            log.warn("Limit {} is below minimum {}, using {}", limit, MIN_LIMIT, MIN_LIMIT);
            return MIN_LIMIT;
        }
        if (limit > MAX_LIMIT) {
            log.warn("Limit {} exceeds maximum {}, using {}", limit, MAX_LIMIT, MAX_LIMIT);
            return MAX_LIMIT;
        }
        return limit;
    }
}