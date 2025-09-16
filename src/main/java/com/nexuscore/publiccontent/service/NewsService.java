package com.nexuscore.publiccontent.service;

import com.nexuscore.publiccontent.model.NewsArticle;
import com.nexuscore.publiccontent.repository.NewsArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing public news content.
 * 
 * This service handles all operations related to news articles that are
 * accessible through public API endpoints without authentication.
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

    /*
     * PUBLIC CONTENT METHODS - For public API endpoints
     */
    
    /**
     * Gets all published articles with pagination.
     * Cached for 15 minutes to improve performance.
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of published articles
     */
    @Cacheable(value = "published-news", key = "#page + '-' + #size")
    public Page<NewsArticle> getPublishedArticles(int page, int size) {
        log.debug("Getting published articles - page: {}, size: {}", page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return newsArticleRepository.findPublishedArticles(pageable);
    }

    /**
     * Gets featured articles for homepage display.
     * Cached for 1 hour as featured articles change less frequently.
     * 
     * @param limit Maximum number of featured articles to return
     * @return List of featured articles
     */
    @Cacheable(value = "featured-news", key = "#limit")
    public List<NewsArticle> getFeaturedArticles(int limit) {
        log.debug("Getting featured articles - limit: {}", limit);
        
        Pageable pageable = PageRequest.of(0, limit, Sort.by("publishedAt").descending());
        return newsArticleRepository.findFeaturedArticles(pageable).getContent();
    }

    /**
     * Gets recent articles for latest news sections.
     * Cached for 5 minutes as this content changes frequently.
     * 
     * @param limit Maximum number of recent articles to return
     * @return List of recent articles
     */
    @Cacheable(value = "recent-news", key = "#limit")
    public List<NewsArticle> getRecentArticles(int limit) {
        log.debug("Getting recent articles - limit: {}", limit);
        
        Pageable pageable = PageRequest.of(0, limit, Sort.by("publishedAt").descending());
        return newsArticleRepository.findRecentArticles(pageable);
    }

    /**
     * Gets most viewed articles for popular content sections.
     * Cached for 30 minutes as view counts change moderately.
     * 
     * @param limit Maximum number of popular articles to return
     * @return List of most viewed articles
     */
    @Cacheable(value = "popular-news", key = "#limit")
    public List<NewsArticle> getMostViewedArticles(int limit) {
        log.debug("Getting most viewed articles - limit: {}", limit);
        
        Pageable pageable = PageRequest.of(0, limit, Sort.by("viewCount").descending()
                .and(Sort.by("publishedAt").descending()));
        return newsArticleRepository.findMostViewedArticles(pageable);
    }

    /**
     * Gets a published article by slug.
     * Used for individual article pages.
     * 
     * @param slug Article slug
     * @return Optional containing the article if found and published
     */
    public Optional<NewsArticle> getPublishedArticleBySlug(String slug) {
        log.debug("Getting published article by slug: {}", slug);
        
        if (!StringUtils.hasText(slug)) {
            return Optional.empty();
        }
        
        return newsArticleRepository.findPublishedBySlug(slug);
    }

    /**
     * Searches published articles by text.
     * 
     * @param searchTerm Search term
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of matching articles
     */
    public Page<NewsArticle> searchPublishedArticles(String searchTerm, int page, int size) {
        log.debug("Searching published articles - term: {}, page: {}, size: {}", searchTerm, page, size);
        
        if (!StringUtils.hasText(searchTerm)) {
            return getPublishedArticles(page, size);
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return newsArticleRepository.searchPublishedArticles(searchTerm, pageable);
    }

    /**
     * Gets articles by author.
     * 
     * @param author Author name
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of articles by the author
     */
    public Page<NewsArticle> getArticlesByAuthor(String author, int page, int size) {
        log.debug("Getting articles by author: {}, page: {}, size: {}", author, page, size);
        
        if (!StringUtils.hasText(author)) {
            return getPublishedArticles(page, size);
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return newsArticleRepository.findByAuthor(author, pageable);
    }

    /**
     * Gets articles by tag.
     * 
     * @param tag Tag to search for
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of articles with the tag
     */
    public Page<NewsArticle> getArticlesByTag(String tag, int page, int size) {
        log.debug("Getting articles by tag: {}, page: {}, size: {}", tag, page, size);
        
        if (!StringUtils.hasText(tag)) {
            return getPublishedArticles(page, size);
        }
        
        String tagJson = "[\"" + tag + "\"]";
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return newsArticleRepository.findByTag(tagJson, pageable);
    }

    /**
     * Gets articles published in a date range.
     * 
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of articles in the date range
     */
    public Page<NewsArticle> getArticlesByDateRange(LocalDateTime startDate, LocalDateTime endDate, 
                                                   int page, int size) {
        log.debug("Getting articles by date range: {} to {}, page: {}, size: {}", 
                 startDate, endDate, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        return newsArticleRepository.findByPublishedDateRange(startDate, endDate, pageable);
    }

    /**
     * Increments the view count of an article.
     * Used for analytics tracking when articles are viewed.
     * 
     * @param articleId Article ID
     */
    @Transactional
    public void incrementViewCount(UUID articleId) {
        log.debug("Incrementing view count for article: {}", articleId);
        
        try {
            newsArticleRepository.incrementViewCount(articleId);
            // Evict cache entries that might be affected by view count changes
            evictPopularNewsCache();
        } catch (Exception e) {
            log.warn("Failed to increment view count for article {}: {}", articleId, e.getMessage());
        }
    }

    /**
     * Gets available tags for filtering.
     * Cached for 1 hour as tags don't change frequently.
     * 
     * @return List of available tags
     */
    @Cacheable(value = "news-tags")
    public List<String> getAvailableTags() {
        log.debug("Getting available tags");
        return newsArticleRepository.findDistinctTags();
    }

    /**
     * Gets available authors for filtering.
     * Cached for 1 hour as authors don't change frequently.
     * 
     * @return List of available authors
     */
    @Cacheable(value = "news-authors")
    public List<String> getAvailableAuthors() {
        log.debug("Getting available authors");
        return newsArticleRepository.findDistinctAuthors();
    }

    /*
     * ADMIN METHODS - For content management
     */
    
    /**
     * Gets all articles with pagination (for admin).
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @return Page of all articles
     */
    public Page<NewsArticle> getAllArticles(int page, int size) {
        log.debug("Getting all articles - page: {}, size: {}", page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return newsArticleRepository.findAll(pageable);
    }

    /**
     * Gets an article by ID (for admin).
     * 
     * @param id Article ID
     * @return Optional containing the article if found
     */
    public Optional<NewsArticle> getArticleById(UUID id) {
        log.debug("Getting article by ID: {}", id);
        return newsArticleRepository.findById(id);
    }

    /**
     * Creates a new article.
     * 
     * @param article Article to create
     * @return Created article
     */
    @Transactional
    @CacheEvict(value = {"published-news", "featured-news", "recent-news", "popular-news", 
                        "news-tags", "news-authors"}, allEntries = true)
    public NewsArticle createArticle(NewsArticle article) {
        log.info("Creating new article: {}", article.getTitle());
        
        validateArticleForCreation(article);
        NewsArticle savedArticle = newsArticleRepository.save(article);
        
        log.info("Article created successfully with ID: {}", savedArticle.getId());
        return savedArticle;
    }

    /**
     * Updates an existing article.
     * 
     * @param article Article to update
     * @return Updated article
     */
    @Transactional
    @CacheEvict(value = {"published-news", "featured-news", "recent-news", "popular-news", 
                        "news-tags", "news-authors"}, allEntries = true)
    public NewsArticle updateArticle(NewsArticle article) {
        log.info("Updating article: {}", article.getId());
        
        validateArticleForUpdate(article);
        NewsArticle savedArticle = newsArticleRepository.save(article);
        
        log.info("Article updated successfully: {}", savedArticle.getId());
        return savedArticle;
    }

    /**
     * Updates the featured status of an article.
     * 
     * @param articleId Article ID
     * @param isFeatured New featured status
     */
    @Transactional
    @CacheEvict(value = {"featured-news"}, allEntries = true)
    public void updateFeaturedStatus(UUID articleId, boolean isFeatured) {
        log.info("Updating featured status for article {}: {}", articleId, isFeatured);
        
        newsArticleRepository.updateFeaturedStatus(articleId, isFeatured);
    }

    /**
     * Updates the published status of an article.
     * 
     * @param articleId Article ID
     * @param isPublished New published status
     */
    @Transactional
    @CacheEvict(value = {"published-news", "featured-news", "recent-news"}, allEntries = true)
    public void updatePublishedStatus(UUID articleId, boolean isPublished) {
        log.info("Updating published status for article {}: {}", articleId, isPublished);
        
        newsArticleRepository.updatePublishedStatus(articleId, isPublished);
    }

    /**
     * Updates the active status of an article.
     * 
     * @param articleId Article ID
     * @param isActive New active status
     */
    @Transactional
    @CacheEvict(value = {"published-news", "featured-news", "recent-news", "popular-news"}, allEntries = true)
    public void updateActiveStatus(UUID articleId, boolean isActive) {
        log.info("Updating active status for article {}: {}", articleId, isActive);
        
        newsArticleRepository.updateActiveStatus(articleId, isActive);
    }

    /**
     * Deletes an article.
     * 
     * @param articleId Article ID
     */
    @Transactional
    @CacheEvict(value = {"published-news", "featured-news", "recent-news", "popular-news", 
                        "news-tags", "news-authors"}, allEntries = true)
    public void deleteArticle(UUID articleId) {
        log.info("Deleting article: {}", articleId);
        
        if (!newsArticleRepository.existsById(articleId)) {
            throw new IllegalArgumentException("Article not found with ID: " + articleId);
        }
        
        newsArticleRepository.deleteById(articleId);
        log.info("Article deleted successfully: {}", articleId);
    }

    /*
     * ANALYTICS METHODS
     */
    
    /**
     * Gets article statistics.
     * 
     * @return Article statistics
     */
    public NewsStatistics getStatistics() {
        log.debug("Getting news statistics");
        
        long totalPublished = newsArticleRepository.countPublishedArticles();
        long totalFeatured = newsArticleRepository.countFeaturedArticles();
        long totalViews = newsArticleRepository.getTotalViewCount();
        double averageViews = newsArticleRepository.getAverageViewCount();
        
        return NewsStatistics.builder()
                .totalPublishedArticles(totalPublished)
                .totalFeaturedArticles(totalFeatured)
                .totalViewCount(totalViews)
                .averageViewCount(averageViews)
                .build();
    }

    /*
     * CACHE MANAGEMENT METHODS
     */
    
    /**
     * Evicts all news-related caches.
     * Used when content is updated.
     */
    @CacheEvict(value = {"published-news", "featured-news", "recent-news", "popular-news", 
                        "news-tags", "news-authors"}, allEntries = true)
    public void evictAllCaches() {
        log.info("Evicting all news caches");
    }

    /**
     * Evicts popular news cache.
     * Used when view counts change.
     */
    @CacheEvict(value = "popular-news", allEntries = true)
    public void evictPopularNewsCache() {
        log.debug("Evicting popular news cache");
    }

    /*
     * VALIDATION METHODS
     */
    
    /**
     * Validates article data for creation.
     * 
     * @param article Article to validate
     */
    private void validateArticleForCreation(NewsArticle article) {
        if (article == null) {
            throw new IllegalArgumentException("Article cannot be null");
        }
        
        if (!StringUtils.hasText(article.getTitle())) {
            throw new IllegalArgumentException("Article title is required");
        }
        
        if (!StringUtils.hasText(article.getContent())) {
            throw new IllegalArgumentException("Article content is required");
        }
        
        // Check slug uniqueness
        if (StringUtils.hasText(article.getSlug()) && 
            newsArticleRepository.existsBySlug(article.getSlug())) {
            throw new IllegalArgumentException("Article slug already exists: " + article.getSlug());
        }
    }

    /**
     * Validates article data for update.
     * 
     * @param article Article to validate
     */
    private void validateArticleForUpdate(NewsArticle article) {
        if (article == null || article.getId() == null) {
            throw new IllegalArgumentException("Article and ID cannot be null");
        }
        
        if (!newsArticleRepository.existsById(article.getId())) {
            throw new IllegalArgumentException("Article not found with ID: " + article.getId());
        }
        
        if (!StringUtils.hasText(article.getTitle())) {
            throw new IllegalArgumentException("Article title is required");
        }
        
        if (!StringUtils.hasText(article.getContent())) {
            throw new IllegalArgumentException("Article content is required");
        }
        
        // Check slug uniqueness excluding current article
        if (StringUtils.hasText(article.getSlug()) && 
            newsArticleRepository.existsBySlugAndIdNot(article.getSlug(), article.getId())) {
            throw new IllegalArgumentException("Article slug already exists: " + article.getSlug());
        }
    }

    /*
     * INNER CLASSES
     */
    
    /**
     * Statistics data for news articles.
     */
    @lombok.Data
    @lombok.Builder
    public static class NewsStatistics {
        private long totalPublishedArticles;
        private long totalFeaturedArticles;
        private long totalViewCount;
        private double averageViewCount;
    }
}
