package com.nexuscore.publiccontent.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.nexuscore.publiccontent.dto.TestimonialResponseDto;
import com.nexuscore.publiccontent.model.Testimonial;
import com.nexuscore.publiccontent.repository.TestimonialRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-only public testimonials service.
 * <p>
 * Exposes approved and active testimonials for public consumption.
 * Supports pagination, featured selection and tenant-scoped queries.
 * </p>
 *
 * <ul>
 *   <li>List approved testimonials</li>
 *   <li>Featured testimonials</li>
 *   <li>Tenant-specific testimonials</li>
 *   <li>Rating aggregates</li>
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
public class TestimonialService {

    private final TestimonialRepository testimonialRepository;

    // Constants for limits
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 50;

    /**
     * Get approved & active testimonials with pagination.
     *
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    @Cacheable(value = "public-testimonials", keyGenerator = "publicApiKeyGenerator")
    public Page<TestimonialResponseDto> getApproved(Pageable pageable) {
        log.debug("Fetching approved testimonials. pageable={}", pageable);
        
        Page<Testimonial> page = testimonialRepository.findAllApprovedTestimonials(pageable);
        
        log.info("Fetched {} testimonials (page {} of {})", 
                page.getNumberOfElements(), page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get featured testimonials (approved & active) limited by size.
     *
     * @param limit maximum number of items (1..50)
     * @return list of TestimonialResponseDto
     */
    @Cacheable(value = "public-testimonials-featured", key = "#limit")
    public List<TestimonialResponseDto> getFeatured(int limit) {
        log.debug("Fetching featured testimonials. limit={}", limit);
        
        int safeLimit = validateLimit(limit);
        List<Testimonial> testimonials = testimonialRepository.findByIsFeaturedTrueAndIsApprovedTrueAndIsActiveTrueOrderByDisplayOrderAsc();
        
        // Limit results if needed
        if (testimonials.size() > safeLimit) {
            testimonials = testimonials.subList(0, safeLimit);
        }
        
        List<TestimonialResponseDto> result = testimonials.stream()
                .map(this::mapToDto)
                .toList();
        
        log.info("Fetched {} featured testimonials", result.size());
        
        return result;
    }

    /**
     * Get testimonials for a specific tenant (approved & active).
     *
     * @param tenantId tenant uuid
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getByTenant(UUID tenantId, Pageable pageable) {
        log.debug("Fetching tenant testimonials. tenantId={}, pageable={}", tenantId, pageable);
        
        if (tenantId == null) {
            log.warn("Tenant ID is null");
            return Page.empty(pageable);
        }
        
        Page<Testimonial> page = testimonialRepository.findApprovedTestimonialsByTenant(tenantId, pageable);
        
        log.info("Fetched {} testimonials for tenant {} (page {} of {})", 
                page.getNumberOfElements(), tenantId, page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get average rating for a tenant based on approved testimonials.
     *
     * @param tenantId tenant uuid
     * @return average rating (0..5) or empty if no data
     */
    public Optional<Double> getAverageRating(UUID tenantId) {
        log.debug("Calculating average rating for tenant: {}", tenantId);
        
        if (tenantId == null) {
            log.warn("Tenant ID is null for average rating calculation");
            return Optional.empty();
        }
        
        Double avg = testimonialRepository.getAverageRatingByTenant(tenantId);
        Optional<Double> avgOptional = avg != null ? Optional.of(avg) : Optional.empty();
        
        log.info("Average rating for tenant {} is {}", tenantId, avgOptional.orElse(null));
        
        return avgOptional;
    }

    /**
     * Get most recent approved testimonials globally.
     *
     * @param pageable pagination
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getRecent(Pageable pageable) {
        log.debug("Fetching recent testimonials. pageable={}", pageable);
        
        List<Testimonial> testimonials = testimonialRepository.findRecentApprovedTestimonials(pageable);
        Page<Testimonial> page = new org.springframework.data.domain.PageImpl<>(testimonials, pageable, testimonials.size());
        
        log.info("Fetched {} recent testimonials (page {} of {})", 
                page.getNumberOfElements(), page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get high-rating testimonials (4+ stars) with pagination.
     *
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getHighRating(Pageable pageable) {
        log.debug("Fetching high-rating testimonials. pageable={}", pageable);
        
        Page<Testimonial> page = testimonialRepository.findHighRatingTestimonials(pageable);
        
        log.info("Fetched {} high-rating testimonials (page {} of {})", 
                page.getNumberOfElements(), page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get testimonials by rating range.
     *
     * @param minRating minimum rating (inclusive)
     * @param maxRating maximum rating (inclusive)
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getByRatingRange(Integer minRating, Integer maxRating, Pageable pageable) {
        log.debug("Fetching testimonials by rating range. min={}, max={}, pageable={}", minRating, maxRating, pageable);
        
        if (minRating == null || maxRating == null) {
            log.warn("Rating range parameters are null");
            return Page.empty(pageable);
        }
        
        if (minRating > maxRating) {
            log.warn("Invalid rating range: min {} > max {}", minRating, maxRating);
            return Page.empty(pageable);
        }
        
        Page<Testimonial> page = testimonialRepository.findTestimonialsByRating(minRating, pageable);
        
        log.info("Fetched {} testimonials in rating range {}-{} (page {} of {})", 
                page.getNumberOfElements(), minRating, maxRating, page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get testimonials by author name (partial match).
     *
     * @param authorName author name to search for
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getByAuthor(String authorName, Pageable pageable) {
        log.debug("Fetching testimonials by author. authorName={}, pageable={}", authorName, pageable);
        
        if (authorName == null || authorName.trim().isEmpty()) {
            log.warn("Author name is null or empty");
            return Page.empty(pageable);
        }
        
        Page<Testimonial> page = testimonialRepository.searchTestimonialsByAuthor(authorName.trim(), pageable);
        
        log.info("Fetched {} testimonials for author '{}' (page {} of {})", 
                page.getNumberOfElements(), authorName, page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get testimonials by author role.
     *
     * @param authorRole author role to filter by
     * @param pageable pagination info
     * @return page of TestimonialResponseDto
     */
    public Page<TestimonialResponseDto> getByAuthorRole(String authorRole, Pageable pageable) {
        log.debug("Fetching testimonials by author role. authorRole={}, pageable={}", authorRole, pageable);
        
        if (authorRole == null || authorRole.trim().isEmpty()) {
            log.warn("Author role is null or empty");
            return Page.empty(pageable);
        }
        
        Page<Testimonial> page = testimonialRepository.searchTestimonialsByRole(authorRole.trim(), pageable);
        
        log.info("Fetched {} testimonials for author role '{}' (page {} of {})", 
                page.getNumberOfElements(), authorRole, page.getNumber(), page.getTotalPages());
        
        return page.map(this::mapToDto);
    }

    /**
     * Get testimonials statistics for a tenant.
     *
     * @param tenantId tenant uuid
     * @return map containing testimonial statistics
     */
    public java.util.Map<String, Object> getTenantStatistics(UUID tenantId) {
        log.debug("Getting testimonial statistics for tenant: {}", tenantId);
        
        if (tenantId == null) {
            log.warn("Tenant ID is null for statistics calculation");
            return java.util.Map.of();
        }
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        Long totalCount = testimonialRepository.countApprovedTestimonialsByTenant(tenantId);
        Long featuredCount = testimonialRepository.countFeaturedTestimonials(); // Para featured globales
        Double avgRatingValue = testimonialRepository.getAverageRatingByTenant(tenantId);
        Optional<Double> avgRating = avgRatingValue != null ? Optional.of(avgRatingValue) : Optional.empty();
        
        stats.put("totalCount", totalCount);
        stats.put("featuredCount", featuredCount);
        stats.put("averageRating", avgRating.orElse(0.0));
        stats.put("hasTestimonials", totalCount > 0);
        
        log.info("Retrieved testimonial statistics for tenant {}: {} total, {} featured, avg rating: {}", 
                tenantId, totalCount, featuredCount, avgRating.orElse(0.0));
        
        return stats;
    }

    /**
     * Get global testimonials statistics.
     *
     * @return map containing global testimonial statistics
     */
    public java.util.Map<String, Object> getGlobalStatistics() {
        log.debug("Getting global testimonial statistics");
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        Long totalCount = testimonialRepository.countApprovedTestimonials();
        Long featuredCount = testimonialRepository.countFeaturedTestimonials();
        Double globalAvgRatingValue = testimonialRepository.getAverageRating();
        Optional<Double> globalAvgRating = globalAvgRatingValue != null ? Optional.of(globalAvgRatingValue) : Optional.empty();
        
        stats.put("totalCount", totalCount);
        stats.put("featuredCount", featuredCount);
        stats.put("globalAverageRating", globalAvgRating.orElse(0.0));
        stats.put("hasTestimonials", totalCount > 0);
        
        log.info("Retrieved global testimonial statistics: {} total, {} featured, global avg rating: {}", 
                totalCount, featuredCount, globalAvgRating.orElse(0.0));
        
        return stats;
    }

    /*
     * PRIVATE UTILITY METHODS
     */

    /**
     * Map Testimonial entity to TestimonialResponseDto.
     *
     * @param entity source entity
     * @return response dto
     */
    private TestimonialResponseDto mapToDto(Testimonial entity) {
        return TestimonialResponseDto.fromEntityForPublic(entity);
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
