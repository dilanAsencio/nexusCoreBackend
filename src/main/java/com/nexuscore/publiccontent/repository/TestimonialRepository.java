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
import com.nexuscore.publiccontent.model.Testimonial;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for managing Testimonial entities in public schema.
 * 
 * Handles both tenant-specific and global testimonials.
 * Global testimonials have tenant_id = null.
 * Provides comprehensive query methods for public API endpoints and admin
 * operations.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface TestimonialRepository extends JpaRepository<Testimonial, UUID>,
              JpaSpecificationExecutor<Testimonial> {

       /*
        * BASIC QUERIES FOR PUBLIC TESTIMONIALS
        */

       /**
        * Find all approved and active testimonials ordered by display order and
        * creation date
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findAllApprovedTestimonials(Pageable pageable);

       /**
        * Find all featured approved testimonials
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true AND t.isFeatured = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findAllFeaturedTestimonials(Pageable pageable);

       /**
        * Find approved testimonials without pagination (for widgets, carousels)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       List<Testimonial> findAllApprovedTestimonialsList();

       /**
        * Find recent approved testimonials (latest N testimonials)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.createdAt DESC")
       List<Testimonial> findRecentApprovedTestimonials(Pageable pageable);

       /*
        * MULTI-TENANT QUERIES (SPECIFIC AND GLOBAL)
        */

       /**
        * Find approved testimonials for specific tenant
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId AND t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findApprovedTestimonialsByTenant(@Param("tenantId") UUID tenantId, Pageable pageable);

       /**
        * Find global testimonials (tenant_id is null)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.tenantId IS NULL AND t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findGlobalTestimonials(Pageable pageable);

       /**
        * Find testimonials for specific tenant OR global testimonials
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE (t.tenantId = :tenantId OR t.tenantId IS NULL) " +
                     "AND t.isApproved = true AND t.isActive = true " +
                     "ORDER BY " +
                     "  CASE WHEN t.tenantId = :tenantId THEN 0 ELSE 1 END, " +
                     "  t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findTestimonialsByTenantOrGlobal(@Param("tenantId") UUID tenantId, Pageable pageable);

       /**
        * Find featured testimonials for specific tenant
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId AND t.isApproved = true AND t.isActive = true AND t.isFeatured = true "
                     +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       List<Testimonial> findFeaturedTestimonialsByTenant(@Param("tenantId") UUID tenantId, Pageable pageable);

       /**
        * Find featured testimonials (tenant-specific OR global)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE (t.tenantId = :tenantId OR t.tenantId IS NULL) " +
                     "AND t.isApproved = true AND t.isActive = true AND t.isFeatured = true " +
                     "ORDER BY " +
                     "  CASE WHEN t.tenantId = :tenantId THEN 0 ELSE 1 END, " +
                     "  t.displayOrder ASC, t.createdAt DESC")
       List<Testimonial> findFeaturedTestimonialsByTenantOrGlobal(@Param("tenantId") UUID tenantId, Pageable pageable);

       /*
        * RATING AND QUALITY QUERIES
        */

       /**
        * Find approved testimonials with high rating (4-5 stars)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.rating >= 4 " +
                     "ORDER BY t.rating DESC, t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findHighRatingTestimonials(Pageable pageable);

       /**
        * Find approved testimonials by specific rating
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.rating = :rating " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> findTestimonialsByRating(@Param("rating") Integer rating, Pageable pageable);

       /**
        * Find approved testimonials with rating greater than or equal to minimum
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.rating >= :minRating " +
                     "ORDER BY t.rating DESC, t.displayOrder ASC, t.createdAt DESC")
       List<Testimonial> findTestimonialsWithMinRating(@Param("minRating") Integer minRating, Pageable pageable);

       /**
        * Find best testimonials (5 stars, featured, for homepage)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.rating = 5 AND t.isFeatured = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       List<Testimonial> findBestTestimonials(Pageable pageable);

       /*
        * SEARCH QUERIES
        */

       /**
        * Search approved testimonials by content
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND LOWER(t.content) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> searchTestimonialsByContent(@Param("query") String query, Pageable pageable);

       /**
        * Search approved testimonials by author name
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND LOWER(t.authorName) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> searchTestimonialsByAuthor(@Param("query") String query, Pageable pageable);

       /**
        * Search approved testimonials by author role
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND LOWER(t.authorRole) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> searchTestimonialsByRole(@Param("query") String query, Pageable pageable);

       /**
        * Full text search in content, author name, and role
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND (LOWER(t.content) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(t.authorName) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(t.authorRole) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "ORDER BY " +
                     "  CASE WHEN LOWER(t.authorName) LIKE LOWER(CONCAT('%', :query, '%')) THEN 1 " +
                     "       WHEN LOWER(t.authorRole) LIKE LOWER(CONCAT('%', :query, '%')) THEN 2 " +
                     "       ELSE 3 END, " +
                     "  t.displayOrder ASC, t.createdAt DESC")
       Page<Testimonial> fullTextSearchTestimonials(@Param("query") String query, Pageable pageable);

       /*
        * DATE QUERIES
        */

       /**
        * Find approved testimonials created within date range
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.createdAt BETWEEN :startDate AND :endDate " +
                     "ORDER BY t.createdAt DESC")
       Page<Testimonial> findTestimonialsByDateRange(
                     @Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate,
                     Pageable pageable);

       /**
        * Find recent testimonials (last N days)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.createdAt >= :sinceDate " +
                     "ORDER BY t.createdAt DESC")
       List<Testimonial> findRecentTestimonials(@Param("sinceDate") LocalDateTime sinceDate);

       /**
        * Find testimonials created this month
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND YEAR(t.createdAt) = YEAR(CURRENT_DATE) " +
                     "AND MONTH(t.createdAt) = MONTH(CURRENT_DATE) " +
                     "ORDER BY t.createdAt DESC")
       List<Testimonial> findCurrentMonthTestimonials();

       /**
        * Find testimonials created this year
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND YEAR(t.createdAt) = YEAR(CURRENT_DATE) " +
                     "ORDER BY t.createdAt DESC")
       Page<Testimonial> findCurrentYearTestimonials(Pageable pageable);

       /*
        * STATISTICS QUERIES
        */

       /**
        * Count total approved testimonials
        */
       @Query("SELECT COUNT(t) FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true")
       Long countApprovedTestimonials();

       /**
        * Count approved testimonials by tenant
        */
       @Query("SELECT COUNT(t) FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId AND t.isApproved = true AND t.isActive = true")
       Long countApprovedTestimonialsByTenant(@Param("tenantId") UUID tenantId);

       /**
        * Count global testimonials
        */
       @Query("SELECT COUNT(t) FROM Testimonial t " +
                     "WHERE t.tenantId IS NULL AND t.isApproved = true AND t.isActive = true")
       Long countGlobalTestimonials();

       /**
        * Count featured testimonials
        */
       @Query("SELECT COUNT(t) FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true AND t.isFeatured = true")
       Long countFeaturedTestimonials();

       /**
        * Get average rating for approved testimonials
        */
       @Query("SELECT AVG(t.rating) FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true AND t.rating IS NOT NULL")
       Double getAverageRating();

       /**
        * Get average rating by tenant
        */
       @Query("SELECT AVG(t.rating) FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId AND t.isApproved = true AND t.isActive = true AND t.rating IS NOT NULL")
       Double getAverageRatingByTenant(@Param("tenantId") UUID tenantId);

       /**
        * Get rating distribution
        */
       @Query("SELECT t.rating, COUNT(t) FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true AND t.rating IS NOT NULL " +
                     "GROUP BY t.rating ORDER BY t.rating DESC")
       List<Object[]> getRatingDistribution();

       /*
        * UPDATE OPERATIONS
        */

       /**
        * Approve testimonials
        */
       @Modifying
       @Transactional
       @Query("UPDATE Testimonial t SET t.isApproved = true " +
                     "WHERE t.id IN :testimonialIds")
       int approveTestimonials(@Param("testimonialIds") List<UUID> testimonialIds);

       /**
        * Reject testimonials
        */
       @Modifying
       @Transactional
       @Query("UPDATE Testimonial t SET t.isApproved = false, t.isFeatured = false " +
                     "WHERE t.id IN :testimonialIds")
       int rejectTestimonials(@Param("testimonialIds") List<UUID> testimonialIds);

       /**
        * Update featured status
        */
       @Modifying
       @Transactional
       @Query("UPDATE Testimonial t SET t.isFeatured = :featured " +
                     "WHERE t.id IN :testimonialIds AND t.isApproved = true")
       int updateFeaturedStatus(@Param("testimonialIds") List<UUID> testimonialIds,
                     @Param("featured") Boolean featured);

       /**
        * Update display order
        */
       @Modifying
       @Transactional
       @Query("UPDATE Testimonial t SET t.displayOrder = :displayOrder " +
                     "WHERE t.id = :testimonialId")
       int updateDisplayOrder(@Param("testimonialId") UUID testimonialId,
                     @Param("displayOrder") Integer displayOrder);

       /**
        * Soft delete testimonials
        */
       @Modifying
       @Transactional
       @Query("UPDATE Testimonial t SET t.isActive = false, t.isFeatured = false " +
                     "WHERE t.id IN :testimonialIds")
       int softDeleteTestimonials(@Param("testimonialIds") List<UUID> testimonialIds);

       /*
        * ADMIN QUERIES
        */

       /**
        * Find all testimonials regardless of status (for admin interface)
        */
       @Query("SELECT t FROM Testimonial t ORDER BY t.createdAt DESC")
       Page<Testimonial> findAllForAdmin(Pageable pageable);

       /**
        * Find testimonials by approval status
        */
       Page<Testimonial> findByIsApprovedAndIsActive(Boolean isApproved, Boolean isActive, Pageable pageable);

       /**
        * Find pending testimonials (not approved yet)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = false AND t.isActive = true " +
                     "ORDER BY t.createdAt ASC")
       Page<Testimonial> findPendingTestimonials(Pageable pageable);

       /**
        * Find testimonials by tenant for admin
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId " +
                     "ORDER BY t.createdAt DESC")
       Page<Testimonial> findByTenantForAdmin(@Param("tenantId") UUID tenantId, Pageable pageable);

       /**
        * Find testimonials by featured status for admin
        */
       Page<Testimonial> findByIsFeaturedAndIsActive(Boolean isFeatured, Boolean isActive, Pageable pageable);

       /**
        * Find testimonials by author name for admin
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE LOWER(t.authorName) LIKE LOWER(CONCAT('%', :authorName, '%')) " +
                     "ORDER BY t.createdAt DESC")
       Page<Testimonial> findByAuthorNameContainingIgnoreCase(@Param("authorName") String authorName,
                     Pageable pageable);

       /*
        * CUSTOM QUERIES FOR SPECIFIC ENDPOINTS
        */

       /**
        * Find testimonials for homepage carousel (featured, high rating)
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true AND t.isFeatured = true " +
                     "AND (t.rating IS NULL OR t.rating >= 4) " +
                     "ORDER BY t.displayOrder ASC, t.rating DESC, t.createdAt DESC")
       List<Testimonial> findForHomepageCarousel(Pageable pageable);

       /**
        * Find testimonials for tenant detail page
        */
       @Query("SELECT t FROM Testimonial t " +
                     "WHERE t.tenantId = :tenantId AND t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.isFeatured DESC, t.displayOrder ASC, t.rating DESC, t.createdAt DESC")
       List<Testimonial> findForTenantDetailPage(@Param("tenantId") UUID tenantId, Pageable pageable);

       /**
        * Find random testimonials for widgets (without specific order)
        */
       @Query(value = "SELECT * FROM public.testimonials t " +
                     "WHERE t.is_approved = true AND t.is_active = true " +
                     "AND (t.rating IS NULL OR t.rating >= 4) " +
                     "ORDER BY RANDOM() " +
                     "LIMIT :limit", nativeQuery = true)
       List<Testimonial> findRandomTestimonials(@Param("limit") int limit);

       /**
        * Find diverse testimonials (different roles)
        */
       @Query("SELECT DISTINCT ON (t.authorRole) t " +
                     "FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "AND t.authorRole IS NOT NULL " +
                     "ORDER BY t.authorRole, t.rating DESC, t.createdAt DESC")
       List<Testimonial> findDiverseTestimonials();

       /**
        * Find testimonials for public API (with minimal info)
        */
       @Query("SELECT new map(" +
                     "t.id as id, " +
                     "t.authorName as authorName, " +
                     "t.authorRole as authorRole, " +
                     "t.content as content, " +
                     "t.rating as rating, " +
                     "t.isFeatured as isFeatured, " +
                     "t.tenantId as tenantId" +
                     ") FROM Testimonial t " +
                     "WHERE t.isApproved = true AND t.isActive = true " +
                     "ORDER BY t.displayOrder ASC, t.createdAt DESC")
       Page<Object> findForPublicAPI(Pageable pageable);

       /*
        * NATIVE QUERIES FOR SPECIAL CASES
        */

       /**
        * Full-text search using PostgreSQL native features
        */
       @Query(value = "SELECT * FROM public.testimonials t " +
                     "WHERE t.is_approved = true AND t.is_active = true " +
                     "AND (to_tsvector('spanish', t.content || ' ' || t.author_name || ' ' || COALESCE(t.author_role, '')) "
                     +
                     "     @@ plainto_tsquery('spanish', :query)) " +
                     "ORDER BY ts_rank(to_tsvector('spanish', t.content), plainto_tsquery('spanish', :query)) DESC, " +
                     "         t.display_order ASC, t.created_at DESC", nativeQuery = true)
       List<Testimonial> fullTextSearchNative(@Param("query") String query, Pageable pageable);

       /**
        * Get testimonial statistics by month
        */
       @Query(value = "SELECT " +
                     "EXTRACT(YEAR FROM created_at) as year, " +
                     "EXTRACT(MONTH FROM created_at) as month, " +
                     "COUNT(*) as testimonial_count, " +
                     "AVG(rating) as avg_rating, " +
                     "COUNT(CASE WHEN is_featured = true THEN 1 END) as featured_count " +
                     "FROM public.testimonials " +
                     "WHERE is_approved = true AND is_active = true " +
                     "GROUP BY EXTRACT(YEAR FROM created_at), EXTRACT(MONTH FROM created_at) " +
                     "ORDER BY year DESC, month DESC " +
                     "LIMIT 12", nativeQuery = true)
       List<Object[]> getMonthlyStatistics();

       /**
        * Get author role statistics
        */
       @Query(value = "SELECT " +
                     "author_role, " +
                     "COUNT(*) as count, " +
                     "AVG(rating) as avg_rating " +
                     "FROM public.testimonials " +
                     "WHERE is_approved = true AND is_active = true " +
                     "AND author_role IS NOT NULL " +
                     "GROUP BY author_role " +
                     "ORDER BY count DESC", nativeQuery = true)
       List<Object[]> getAuthorRoleStatistics();

       /**
        * Get testimonials by tenant with statistics
        */
       @Query(value = "SELECT " +
                     "t.tenant_id, " +
                     "COUNT(*) as total_testimonials, " +
                     "AVG(t.rating) as avg_rating, " +
                     "COUNT(CASE WHEN t.is_featured = true THEN 1 END) as featured_count " +
                     "FROM public.testimonials t " +
                     "WHERE t.is_approved = true AND t.is_active = true " +
                     "AND t.tenant_id IS NOT NULL " +
                     "GROUP BY t.tenant_id " +
                     "ORDER BY avg_rating DESC, total_testimonials DESC", nativeQuery = true)
       List<Object[]> getTenantTestimonialStatistics();

       /**
        * Spring Data derived query methods
        */
       List<Testimonial> findByIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAscCreatedAtDesc();

       List<Testimonial> findByIsFeaturedTrueAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();

       List<Testimonial> findByTenantIdAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc(UUID tenantId);

       List<Testimonial> findByTenantIdIsNullAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();

       List<Testimonial> findByRatingAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc(Integer rating);

       List<Testimonial> findByRatingGreaterThanEqualAndIsApprovedTrueAndIsActiveTrueOrderByRatingDesc(
                     Integer minRating);

       List<Testimonial> findTop5ByIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();

       List<Testimonial> findTop10ByIsFeaturedTrueAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();

       List<Testimonial> findFirst3ByTenantIdAndIsApprovedTrueAndIsActiveTrueOrderByRatingDescCreatedAtDesc(
                     UUID tenantId);

       boolean existsByTenantIdAndIsApprovedTrueAndIsActiveTrue(UUID tenantId);

       boolean existsByAuthorNameIgnoreCaseAndIsActiveTrue(String authorName);

       long countByIsApprovedTrueAndIsActiveTrue();

       long countByTenantIdAndIsApprovedTrueAndIsActiveTrue(UUID tenantId);

       long countByIsFeaturedTrueAndIsApprovedTrueAndIsActiveTrue();

       long countByRatingAndIsApprovedTrueAndIsActiveTrue(Integer rating);

       List<Testimonial> findByIsApprovedTrueAndIsActiveTrueAndCreatedAtBetween(
                     LocalDateTime start, LocalDateTime end);

       List<Testimonial> findByIsApprovedTrueAndIsActiveTrueAndCreatedAtAfter(LocalDateTime afterDate);
}
