package com.nexuscore.publiccontent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.nexuscore.publiccontent.model.NewsArticle;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing NewsArticle entities in public schema.
 * 
 * Handles all database operations for news articles without tenant isolation.
 * Provides comprehensive query methods for public API endpoints and admin operations.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, UUID>, 
                                             JpaSpecificationExecutor<NewsArticle> {

    /*
     * BASIC QUERIES BY STATUS
     */
    
    /**
     * Find all published and active articles ordered by publication date descending
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findAllPublishedArticles(Pageable pageable);

    /**
     * Find all featured published articles ordered by publication date descending
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findAllFeaturedArticles(Pageable pageable);

    /**
     * Find all published articles without pagination (for RSS feeds, sitemaps, etc.)
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findAllPublishedArticlesList();

    /**
     * Find recent published articles (last N articles)
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findRecentPublishedArticles(Pageable pageable);

    /*
     * QUERIES BY SLUG AND IDENTIFICATION
     */
    
    /**
     * Find published article by slug (for public URL access)
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.slug = :slug AND n.isPublished = true AND n.isActive = true")
    Optional<NewsArticle> findBySlugAndPublished(@Param("slug") String slug);

    /**
     * Find any article by slug (including unpublished - for admin/preview)
     */
    Optional<NewsArticle> findBySlug(String slug);

    /**
     * Check if slug exists (for slug generation/validation)
     */
    boolean existsBySlug(String slug);

    /**
     * Check if slug exists excluding specific article ID
     */
    @Query("SELECT COUNT(n) > 0 FROM NewsArticle n " +
           "WHERE n.slug = :slug AND n.id <> :excludeId")
    boolean existsBySlugAndIdNot(@Param("slug") String slug, @Param("excludeId") UUID excludeId);

    /*
     * FULL-TEXT SEARCH QUERIES
     */
    
    /**
     * Search published articles by title and content
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "     OR LOWER(n.content) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "     OR LOWER(n.summary) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY " +
           "  CASE WHEN LOWER(n.title) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 ELSE 2 END, " +
           "  n.publishedAt DESC")
    Page<NewsArticle> searchPublishedArticles(@Param("query") String query, Pageable pageable);

    /**
     * Search published articles by tags
     */
    @Query(value = "SELECT n.* FROM public.news_articles n " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND n.tags::text ILIKE '%' || :tag || '%' " +
                   "ORDER BY n.published_at DESC", 
           nativeQuery = true)
    Page<NewsArticle> findByTagContaining(@Param("tag") String tag, Pageable pageable);

    /**
     * Find related articles by tags (excluding current article)
     */
    @Query(value = "SELECT n.* FROM public.news_articles n " +
                   "JOIN public.news_articles current ON current.id = :excludeId " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND n.id != :excludeId " +
                   "AND n.tags::text ILIKE '%' || current.tags::text || '%' " +
                   "ORDER BY n.published_at DESC", 
           nativeQuery = true)
    List<NewsArticle> findRelatedArticles(@Param("excludeId") UUID excludeId, Pageable pageable);

    /*
     * DATE AND PERIOD QUERIES
     */
    
    /**
     * Find published articles within date range
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findPublishedArticlesByDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable);

    /**
     * Find articles published after specific date
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt > :afterDate " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findPublishedArticlesAfter(@Param("afterDate") LocalDateTime afterDate);

    /**
     * Find articles published in current month
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND YEAR(n.publishedAt) = YEAR(CURRENT_DATE) " +
           "AND MONTH(n.publishedAt) = MONTH(CURRENT_DATE) " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findCurrentMonthArticles();

    /**
     * Find articles published in current year
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND YEAR(n.publishedAt) = YEAR(CURRENT_DATE) " +
           "ORDER BY n.publishedAt DESC")
    Page<NewsArticle> findCurrentYearArticles(Pageable pageable);

    /*
     * STATISTICS AND ANALYTICS QUERIES
     */
    
    /**
     * Count total published articles
     */
    @Query("SELECT COUNT(n) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true")
    Long countPublishedArticles();

    /**
     * Count featured articles
     */
    @Query("SELECT COUNT(n) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true")
    Long countFeaturedArticles();

    /**
     * Find most viewed articles
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.viewCount > 0 " +
           "ORDER BY n.viewCount DESC")
    List<NewsArticle> findMostViewedArticles(Pageable pageable);

    /**
     * Find articles with view count greater than threshold
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.viewCount >= :minViews " +
           "ORDER BY n.viewCount DESC")
    List<NewsArticle> findArticlesWithMinViews(@Param("minViews") Integer minViews);

    /**
     * Get total view count for all published articles
     */
    @Query("SELECT SUM(n.viewCount) FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true")
    Long getTotalViewCount();

    /*
     * UPDATE OPERATIONS
     */
    
    /**
     * Increment view count for specific article
     */
    @Modifying
    @Transactional
    @Query("UPDATE NewsArticle n SET n.viewCount = n.viewCount + 1 " +
           "WHERE n.id = :articleId")
    int incrementViewCount(@Param("articleId") UUID articleId);

    /**
     * Bulk update publication status
     */
    @Modifying
    @Transactional
    @Query("UPDATE NewsArticle n SET n.isPublished = :published, n.publishedAt = :publishedAt " +
           "WHERE n.id IN :articleIds")
    int updatePublicationStatus(@Param("articleIds") List<UUID> articleIds, 
                              @Param("published") Boolean published,
                              @Param("publishedAt") LocalDateTime publishedAt);

    /**
     * Update featured status for multiple articles
     */
    @Modifying
    @Transactional
    @Query("UPDATE NewsArticle n SET n.isFeatured = :featured " +
           "WHERE n.id IN :articleIds")
    int updateFeaturedStatus(@Param("articleIds") List<UUID> articleIds, 
                            @Param("featured") Boolean featured);

    /**
     * Soft delete articles by setting isActive to false
     */
    @Modifying
    @Transactional
    @Query("UPDATE NewsArticle n SET n.isActive = false " +
           "WHERE n.id IN :articleIds")
    int softDeleteArticles(@Param("articleIds") List<UUID> articleIds);

    /*
     * ADMIN QUERIES
     */
    
    /**
     * Find all articles regardless of status (for admin interface)
     */
    @Query("SELECT n FROM NewsArticle n ORDER BY n.createdAt DESC")
    Page<NewsArticle> findAllForAdmin(Pageable pageable);

    /**
     * Find articles by publication status
     */
    Page<NewsArticle> findByIsPublishedAndIsActive(Boolean isPublished, Boolean isActive, Pageable pageable);

    /**
     * Find articles by featured status
     */
    Page<NewsArticle> findByIsFeaturedAndIsPublishedAndIsActive(
        Boolean isFeatured, Boolean isPublished, Boolean isActive, Pageable pageable);

    /**
     * Find articles by author
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE LOWER(n.author) LIKE LOWER(CONCAT('%', :author, '%')) " +
           "ORDER BY n.createdAt DESC")
    Page<NewsArticle> findByAuthorContainingIgnoreCase(@Param("author") String author, Pageable pageable);

    /**
     * Find draft articles (unpublished)
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = false AND n.isActive = true " +
           "ORDER BY n.updatedAt DESC")
    Page<NewsArticle> findDraftArticles(Pageable pageable);

    /*
     * CUSTOM QUERIES FOR SPECIFIC ENDPOINTS
     */
    
    /**
     * Find latest N featured articles for homepage
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.isFeatured = true " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findLatestFeaturedForHomepage(Pageable pageable);

    /**
     * Find articles for RSS feed (with content)
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt >= :sinceDate " +
           "ORDER BY n.publishedAt DESC")
    List<NewsArticle> findForRSSFeed(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find articles for sitemap generation
     */
    @Query("SELECT n.slug, n.publishedAt, n.updatedAt FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true AND n.slug IS NOT NULL " +
           "ORDER BY n.publishedAt DESC")
    List<Object[]> findSlugsAndDatesForSitemap();

    /**
     * Find popular articles for "trending" section
     */
    @Query("SELECT n FROM NewsArticle n " +
           "WHERE n.isPublished = true AND n.isActive = true " +
           "AND n.publishedAt >= :sinceDate " +
           "AND n.viewCount > 0 " +
           "ORDER BY n.viewCount DESC, n.publishedAt DESC")
    List<NewsArticle> findTrendingArticles(@Param("sinceDate") LocalDateTime sinceDate, Pageable pageable);

    /*
     * NATIVE QUERIES FOR SPECIAL CASES
     */
    
    /**
     * Full-text search using PostgreSQL native features
     */
    @Query(value = "SELECT * FROM public.news_articles n " +
                   "WHERE n.is_published = true AND n.is_active = true " +
                   "AND (to_tsvector('spanish', n.title || ' ' || COALESCE(n.content, '') || ' ' || COALESCE(n.summary, '')) " +
                   "     @@ plainto_tsquery('spanish', :query)) " +
                   "ORDER BY ts_rank(to_tsvector('spanish', n.title || ' ' || COALESCE(n.content, '')), plainto_tsquery('spanish', :query)) DESC, " +
                   "         n.published_at DESC",
           nativeQuery = true)
    List<NewsArticle> fullTextSearchNative(@Param("query") String query, Pageable pageable);

    /**
     * Get monthly article statistics
     */
    @Query(value = "SELECT " +
                   "EXTRACT(YEAR FROM published_at) as year, " +
                   "EXTRACT(MONTH FROM published_at) as month, " +
                   "COUNT(*) as article_count, " +
                   "SUM(view_count) as total_views " +
                   "FROM public.news_articles " +
                   "WHERE is_published = true AND is_active = true " +
                   "GROUP BY EXTRACT(YEAR FROM published_at), EXTRACT(MONTH FROM published_at) " +
                   "ORDER BY year DESC, month DESC " +
                   "LIMIT 12",
           nativeQuery = true)
    List<Object[]> getMonthlyStatistics();

    /**
     * Get tag usage statistics
     */
    @Query(value = "SELECT " +
                   "tag, " +
                   "COUNT(*) as usage_count " +
                   "FROM public.news_articles, " +
                   "jsonb_array_elements_text(tags) as tag " +
                   "WHERE is_published = true AND is_active = true " +
                   "GROUP BY tag " +
                   "ORDER BY usage_count DESC " +
                   "LIMIT :limit",
           nativeQuery = true)
    List<Object[]> getPopularTags(@Param("limit") int limit);

    /**
     * Spring Data derived query methods
     */
    List<NewsArticle> findByIsPublishedTrueAndIsActiveTrueOrderByPublishedAtDesc();
    List<NewsArticle> findByIsFeaturedTrueAndIsPublishedTrueAndIsActiveTrueOrderByPublishedAtDesc();

    List<NewsArticle> findTop5ByIsPublishedTrueAndIsActiveTrueOrderByPublishedAtDesc();
    List<NewsArticle> findTop10ByIsPublishedTrueAndIsActiveTrueOrderByViewCountDescPublishedAtDesc();

    boolean existsBySlugAndIsActive(String slug, Boolean isActive);
    boolean existsByTitleIgnoreCase(String title);

    long countByIsPublishedTrueAndIsActiveTrue();
    long countByIsFeaturedTrueAndIsPublishedTrueAndIsActiveTrue();
    long countByAuthorIgnoreCase(String author);

    List<NewsArticle> findByIsPublishedTrueAndIsActiveTrueAndPublishedAtBetween(
        LocalDateTime start, LocalDateTime end);

    List<NewsArticle> findByIsPublishedTrueAndIsActiveTrueAndPublishedAtAfter(
        LocalDateTime afterDate);

    /**
     * Find distinct tags from published articles
     */
    @Query(value = "SELECT DISTINCT jsonb_array_elements_text(n.tags) as tag FROM public.news_articles n WHERE n.is_published = true AND n.is_active = true", 
           nativeQuery = true)
    List<String> findDistinctTags();

    /**
     * Find distinct authors from published articles
     */
    @Query("SELECT DISTINCT n.author FROM NewsArticle n WHERE n.isPublished = true AND n.isActive = true AND n.author IS NOT NULL")
    List<String> findDistinctAuthors();
}
