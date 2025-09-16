package com.nexuscore.publiccontent.repository;

import com.nexuscore.publiccontent.model.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for the NewsArticle entity.
 * Provides CRUD operations and specific queries for public news content.
 * 
 * All queries are designed for public access without tenant filtering
 * since news articles are system-wide content.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, UUID>, JpaSpecificationExecutor<NewsArticle> {

    /*
     * PUBLIC CONTENT QUERIES - Only published and active articles
     */
    
    /**
     * Finds all published and active articles with pagination.
     * Used for public API endpoints.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findPublishedArticles(Pageable pageable);

    /**
     * Finds all featured and published articles.
     * Used for homepage highlights.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findFeaturedArticles();

    /**
     * Finds featured articles with pagination.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findFeaturedArticles(Pageable pageable);

    /**
     * Finds the most recent published articles.
     * Used for latest news sections.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findRecentArticles(Pageable pageable);

    /**
     * Finds the most viewed published articles.
     * Used for popular content sections.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.viewCount DESC, n.publishedAt DESC")
    List<NewsArticle> findMostViewedArticles(Pageable pageable);

    /**
     * Finds recently published articles (within specified days).
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt >= :since " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findRecentArticlesSince(@Param("since") LocalDateTime since);

    /*
     * SEARCH AND FILTERING QUERIES
     */
    
    /**
     * Full-text search in title, content, and summary.
     * Used for public search functionality.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(n.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(n.summary) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> searchPublishedArticles(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Search articles by author.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND LOWER(n.author) LIKE LOWER(CONCAT('%', :author, '%')) " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findByAuthor(@Param("author") String author, Pageable pageable);

    /**
     * Find articles by tag (JSONB array search).
     * Uses native query for PostgreSQL JSONB operations.
     */
    @Query(value = "SELECT * FROM public.news_articles n " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND n.tags @> :tagJson " +
                   "ORDER BY n.published_at DESC", 
           nativeQuery = true)
    Page<NewsArticle> findByTag(@Param("tagJson") String tagJson, Pageable pageable);

    /**
     * Find articles containing any of the specified tags.
     */
    @Query(value = "SELECT * FROM public.news_articles n " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND n.tags ?| :tags " +
                   "ORDER BY n.published_at DESC", 
           nativeQuery = true)
    Page<NewsArticle> findByAnyTag(@Param("tags") String[] tags, Pageable pageable);

    /**
     * Find articles published in a date range.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findByPublishedDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    /*
     * SINGLE ARTICLE QUERIES
     */
    
    /**
     * Finds a published article by slug.
     * Used for individual article pages.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.slug = :slug AND n.isPublished = true AND n.isActive = true")
    Optional<NewsArticle> findPublishedBySlug(@Param("slug") String slug);

    /**
     * Finds an article by ID (for admin operations).
     * This method doesn't filter by published status.
     */
    Optional<NewsArticle> findById(UUID id);

    /**
     * Finds an article by slug (for admin operations).
     * This method doesn't filter by published status.
     */
    Optional<NewsArticle> findBySlug(String slug);

    /*
     * ANALYTICS AND STATISTICS QUERIES
     */
    
    /**
     * Counts total published articles.
     */
    @Query("SELECT COUNT(n) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true")
    long countPublishedArticles();

    /**
     * Counts featured articles.
     */
    @Query("SELECT COUNT(n) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true")
    long countFeaturedArticles();

    /**
     * Gets total view count of all published articles.
     */
    @Query("SELECT COALESCE(SUM(n.viewCount), 0) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true")
    long getTotalViewCount();

    /**
     * Gets average view count of published articles.
     */
    @Query("SELECT COALESCE(AVG(n.viewCount), 0) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true")
    double getAverageViewCount();

    /**
     * Finds articles with view count above average.
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.viewCount > (SELECT COALESCE(AVG(n2.viewCount), 0) FROM NewsArticle n2 " +
           "WHERE n2.isPublished = true AND n2.isActive = true) " +
           "ORDER BY n.viewCount DESC")
    List<NewsArticle> findAboveAverageViewCount();

    /**
     * Gets unique tags from all published articles.
     * Uses native query for PostgreSQL JSONB operations.
     */
    @Query(value = "SELECT DISTINCT jsonb_array_elements_text(n.tags) as tag " +
                   "FROM public.news_articles n " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND n.tags IS NOT NULL " +
                   "ORDER BY tag", 
           nativeQuery = true)
    List<String> findDistinctTags();

    /**
     * Gets unique authors from all published articles.
     */
    @Query("SELECT DISTINCT n.author FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.author IS NOT NULL " +
           "ORDER BY n.author")
    List<String> findDistinctAuthors();

    /*
     * ADMIN QUERIES - All articles regardless of status
     */
    
    /**
     * Finds all articles with pagination (for admin).
     */
    Page<NewsArticle> findAll(Pageable pageable);

    /**
     * Finds articles by publication status.
     */
    Page<NewsArticle> findByIsPublished(Boolean isPublished, Pageable pageable);

    /**
     * Finds articles by active status.
     */
    Page<NewsArticle> findByIsActive(Boolean isActive, Pageable pageable);

    /**
     * Finds articles by featured status.
     */
    Page<NewsArticle> findByIsFeatured(Boolean isFeatured, Pageable pageable);

    /**
     * Finds articles by multiple status filters.
     */
    Page<NewsArticle> findByIsPublishedAndIsActiveAndIsFeatured(
            Boolean isPublished, Boolean isActive, Boolean isFeatured, Pageable pageable);

    /*
     * UPDATE OPERATIONS
     */
    
    /**
     * Increments the view count of an article.
     * Used for analytics tracking.
     */
    @Modifying
    @Query("UPDATE NewsArticle n SET n.viewCount = n.viewCount + 1 " +
           "WHERE n.id = :articleId")
    void incrementViewCount(@Param("articleId") UUID articleId);

    /**
     * Updates the featured status of an article.
     */
    @Modifying
    @Query("UPDATE NewsArticle n SET n.isFeatured = :isFeatured " +
           "WHERE n.id = :articleId")
    void updateFeaturedStatus(@Param("articleId") UUID articleId, @Param("isFeatured") Boolean isFeatured);

    /**
     * Updates the published status of an article.
     */
    @Modifying
    @Query("UPDATE NewsArticle n SET n.isPublished = :isPublished, " +
           "n.publishedAt = CASE WHEN :isPublished = true AND n.publishedAt IS NULL " +
           "THEN CURRENT_TIMESTAMP ELSE n.publishedAt END " +
           "WHERE n.id = :articleId")
    void updatePublishedStatus(@Param("articleId") UUID articleId, @Param("isPublished") Boolean isPublished);

    /**
     * Updates the active status of an article.
     */
    @Modifying
    @Query("UPDATE NewsArticle n SET n.isActive = :isActive " +
           "WHERE n.id = :articleId")
    void updateActiveStatus(@Param("articleId") UUID articleId, @Param("isActive") Boolean isActive);

    /*
     * VALIDATION QUERIES
     */
    
    /**
     * Checks if a slug exists (for validation).
     */
    boolean existsBySlug(String slug);

    /**
     * Checks if a slug exists excluding a specific article (for updates).
     */
    @Query("SELECT COUNT(n) > 0 FROM NewsArticle n " +
           "WHERE n.slug = :slug AND n.id != :excludeId")
    boolean existsBySlugAndIdNot(@Param("slug") String slug, @Param("excludeId") UUID excludeId);

    /*
     * CLEANUP QUERIES
     */
    
    /**
     * Finds articles that are inactive and old (for cleanup).
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isActive = false AND n.updatedAt < :cutoffDate")
    List<NewsArticle> findInactiveArticlesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Counts articles by status for admin dashboard.
     */
    @Query("SELECT n.isPublished, n.isActive, COUNT(n) FROM NewsArticle n " +
           "GROUP BY n.isPublished, n.isActive")
    List<Object[]> countArticlesByStatus();
}
