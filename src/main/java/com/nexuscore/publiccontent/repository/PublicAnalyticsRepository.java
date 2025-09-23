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
import com.nexuscore.publiccontent.model.PublicAnalytics;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for managing PublicAnalytics entities in public schema.
 * 
 * Handles anonymous analytics tracking for GDPR compliance.
 * No tenant isolation - tracks global system usage.
 * Provides comprehensive analytics queries for dashboards and reporting.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface PublicAnalyticsRepository extends JpaRepository<PublicAnalytics, UUID>, 
                                                 JpaSpecificationExecutor<PublicAnalytics> {

    /*
     * BASIC EVENT TYPE QUERIES
     */
    
    /**
     * Find events by type within date range
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.eventType = :eventType " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY pa.createdAt DESC")
    Page<PublicAnalytics> findByEventTypeAndDateRange(
        @Param("eventType") String eventType, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable);

    /**
     * Find recent events by type (last N hours)
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.eventType = :eventType " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    List<PublicAnalytics> findRecentEventsByType(
        @Param("eventType") String eventType, 
        @Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find events by multiple types
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.eventType IN :eventTypes " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    List<PublicAnalytics> findByEventTypesAndSinceDate(
        @Param("eventTypes") List<String> eventTypes, 
        @Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find high-volume events (for optimization analysis)
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.eventType IN ('page_view', 'api_call', 'tenant_search') " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    List<PublicAnalytics> findHighVolumeEvents(@Param("sinceDate") LocalDateTime sinceDate, Pageable pageable);

    /**
     * Find error events for monitoring
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.eventType IN ('error_404', 'error_500', 'rate_limit_hit') " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    List<PublicAnalytics> findErrorEvents(@Param("sinceDate") LocalDateTime sinceDate);

    /*
     * RESOURCE QUERIES
     */
    
    /**
     * Find events for specific resource
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.resourceId = :resourceId " +
           "AND pa.resourceType = :resourceType " +
           "ORDER BY pa.createdAt DESC")
    Page<PublicAnalytics> findByResource(
        @Param("resourceId") UUID resourceId, 
        @Param("resourceType") String resourceType, 
        Pageable pageable);

    /**
     * Find events for resource within date range
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.resourceId = :resourceId " +
           "AND pa.resourceType = :resourceType " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY pa.createdAt DESC")
    List<PublicAnalytics> findByResourceAndDateRange(
        @Param("resourceId") UUID resourceId, 
        @Param("resourceType") String resourceType, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);

    /**
     * Find events by resource type
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.resourceType = :resourceType " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    Page<PublicAnalytics> findByResourceType(
        @Param("resourceType") String resourceType, 
        @Param("sinceDate") LocalDateTime sinceDate, 
        Pageable pageable);

    /**
     * Find most accessed resources by type
     */
    @Query("SELECT pa.resourceId, pa.resourceType, COUNT(pa) as accessCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.resourceType = :resourceType " +
           "AND pa.resourceId IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.resourceId, pa.resourceType " +
           "ORDER BY accessCount DESC")
    List<Object[]> findMostAccessedResourcesByType(
        @Param("resourceType") String resourceType, 
        @Param("sinceDate") LocalDateTime sinceDate, 
        Pageable pageable);

    /**
     * Count events for specific resource
     */
    @Query("SELECT COUNT(pa) FROM PublicAnalytics pa " +
           "WHERE pa.resourceId = :resourceId " +
           "AND pa.resourceType = :resourceType " +
           "AND pa.createdAt >= :sinceDate")
    Long countEventsByResource(
        @Param("resourceId") UUID resourceId, 
        @Param("resourceType") String resourceType, 
        @Param("sinceDate") LocalDateTime sinceDate);

    /*
     * SESSION AND USER QUERIES
     */
    
    /**
     * Find events by session ID
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.sessionId = :sessionId " +
           "ORDER BY pa.createdAt ASC")
    List<PublicAnalytics> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * Find unique sessions in date range
     */
    @Query("SELECT DISTINCT pa.sessionId FROM PublicAnalytics pa " +
           "WHERE pa.sessionId IS NOT NULL " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate")
    List<String> findUniqueSessionsInDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate);

    /**
     * Count unique sessions by date
     */
    @Query(value = "SELECT DATE(created_at) as date, COUNT(DISTINCT session_id) as uniqueSessions " +
                   "FROM public.public_analytics " +
                   "WHERE session_id IS NOT NULL " +
                   "AND created_at >= :sinceDate " +
                   "GROUP BY DATE(created_at) " +
                   "ORDER BY date DESC", 
           nativeQuery = true)
    List<Object[]> countUniqueSessionsByDate(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find session duration analysis
     */
    @Query("SELECT pa.sessionId, " +
           "MIN(pa.createdAt) as firstEvent, " +
           "MAX(pa.createdAt) as lastEvent, " +
           "COUNT(pa) as eventCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.sessionId IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.sessionId " +
           "HAVING COUNT(pa) > 1 " +
           "ORDER BY eventCount DESC")
    List<Object[]> findSessionAnalytics(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find abandoned sessions (single event sessions)
     */
    @Query("SELECT pa.sessionId, pa.eventType, pa.createdAt " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.sessionId IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.sessionId, pa.eventType, pa.createdAt " +
           "HAVING COUNT(pa) = 1 " +
           "ORDER BY pa.createdAt DESC")
    List<Object[]> findAbandonedSessions(@Param("sinceDate") LocalDateTime sinceDate);

    /*
     * GEOGRAPHIC QUERIES
     */
    
    /**
     * Find events by country
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.countryCode = :countryCode " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    Page<PublicAnalytics> findByCountryCode(
        @Param("countryCode") String countryCode, 
        @Param("sinceDate") LocalDateTime sinceDate, 
        Pageable pageable);

    /**
     * Get country statistics
     */
    @Query("SELECT pa.countryCode, COUNT(pa) as eventCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.countryCode IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.countryCode " +
           "ORDER BY eventCount DESC")
    List<Object[]> getCountryStatistics(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get top countries by unique sessions
     */
    @Query("SELECT pa.countryCode, COUNT(DISTINCT pa.sessionId) as uniqueSessions " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.countryCode IS NOT NULL " +
           "AND pa.sessionId IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.countryCode " +
           "ORDER BY uniqueSessions DESC")
    List<Object[]> getTopCountriesByUniqueSessions(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find international vs domestic traffic
     */
    @Query("SELECT " +
           "CASE WHEN pa.countryCode = :domesticCountry THEN 'domestic' ELSE 'international' END as trafficType, " +
           "COUNT(pa) as eventCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.countryCode IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY CASE WHEN pa.countryCode = :domesticCountry THEN 'domestic' ELSE 'international' END")
    List<Object[]> getDomesticVsInternationalTraffic(
        @Param("domesticCountry") String domesticCountry, 
        @Param("sinceDate") LocalDateTime sinceDate);

    /*
     * REFERRER QUERIES
     */
    
    /**
     * Find events by referrer domain
     */
    @Query("SELECT pa FROM PublicAnalytics pa " +
           "WHERE pa.referrerDomain = :referrerDomain " +
           "AND pa.createdAt >= :sinceDate " +
           "ORDER BY pa.createdAt DESC")
    Page<PublicAnalytics> findByReferrerDomain(
        @Param("referrerDomain") String referrerDomain, 
        @Param("sinceDate") LocalDateTime sinceDate, 
        Pageable pageable);

    /**
     * Get top referrer domains
     */
    @Query("SELECT pa.referrerDomain, COUNT(pa) as referralCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.referrerDomain IS NOT NULL " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.referrerDomain " +
           "ORDER BY referralCount DESC")
    List<Object[]> getTopReferrerDomains(@Param("sinceDate") LocalDateTime sinceDate, Pageable pageable);

    /**
     * Find direct vs referral traffic
     */
    @Query("SELECT " +
           "CASE WHEN pa.referrerDomain IS NULL THEN 'direct' ELSE 'referral' END as trafficSource, " +
           "COUNT(pa) as eventCount " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.createdAt >= :sinceDate " +
           "GROUP BY CASE WHEN pa.referrerDomain IS NULL THEN 'direct' ELSE 'referral' END")
    List<Object[]> getDirectVsReferralTraffic(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find search engine referrals
     */
    @Query("SELECT pa.referrerDomain, COUNT(pa) as searchReferrals " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.referrerDomain IN ('google.com', 'bing.com', 'yahoo.com', 'duckduckgo.com') " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.referrerDomain " +
           "ORDER BY searchReferrals DESC")
    List<Object[]> getSearchEngineReferrals(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Find social media referrals
     */
    @Query("SELECT pa.referrerDomain, COUNT(pa) as socialReferrals " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.referrerDomain IN ('facebook.com', 'twitter.com', 'linkedin.com', 'instagram.com', 'youtube.com') " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.referrerDomain " +
           "ORDER BY socialReferrals DESC")
    List<Object[]> getSocialMediaReferrals(@Param("sinceDate") LocalDateTime sinceDate);

    /*
     * TEMPORAL STATISTICS QUERIES
     */
    
    /**
     * Get hourly event counts
     */
    @Query(value = "SELECT EXTRACT(hour FROM created_at) as hour, COUNT(*) as eventCount " +
                   "FROM public.public_analytics " +
                   "WHERE DATE(created_at) = :date " +
                   "GROUP BY EXTRACT(hour FROM created_at) " +
                   "ORDER BY hour ASC", 
           nativeQuery = true)
    List<Object[]> getHourlyEventCounts(@Param("date") LocalDate date);

    /**
     * Get daily event counts
     */
    @Query(value = "SELECT DATE(created_at) as date, COUNT(*) as eventCount " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate " +
                   "GROUP BY DATE(created_at) " +
                   "ORDER BY date DESC", 
           nativeQuery = true)
    List<Object[]> getDailyEventCounts(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get weekly event counts
     */
    @Query(value = "SELECT EXTRACT(week FROM created_at) as week, EXTRACT(year FROM created_at) as year, COUNT(*) as eventCount " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate " +
                   "GROUP BY EXTRACT(week FROM created_at), EXTRACT(year FROM created_at) " +
                   "ORDER BY year DESC, week DESC", 
           nativeQuery = true)
    List<Object[]> getWeeklyEventCounts(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get monthly event counts
     */
    @Query(value = "SELECT EXTRACT(month FROM created_at) as month, EXTRACT(year FROM created_at) as year, COUNT(*) as eventCount " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate " +
                   "GROUP BY EXTRACT(month FROM created_at), EXTRACT(year FROM created_at) " +
                   "ORDER BY year DESC, month DESC", 
           nativeQuery = true)
    List<Object[]> getMonthlyEventCounts(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get event type distribution by time period
     */
    @Query(value = "SELECT event_type, DATE(created_at) as date, COUNT(*) as eventCount " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate " +
                   "GROUP BY event_type, DATE(created_at) " +
                   "ORDER BY date DESC, eventCount DESC", 
           nativeQuery = true)
    List<Object[]> getEventTypeDistributionByDate(@Param("sinceDate") LocalDateTime sinceDate);

    /*
     * TRENDS AND ANALYSIS QUERIES
     */
    
    /**
     * Get trending event types (growth analysis)
     */
    @Query("SELECT pa.eventType, " +
           "COUNT(pa) as totalEvents, " +
           "COUNT(CASE WHEN pa.createdAt >= :recentDate THEN 1 END) as recentEvents " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.createdAt >= :sinceDate " +
           "GROUP BY pa.eventType " +
           "ORDER BY recentEvents DESC")
    List<Object[]> getTrendingEventTypes(
        @Param("sinceDate") LocalDateTime sinceDate, 
        @Param("recentDate") LocalDateTime recentDate);

    /**
     * Get most popular resources by type
     */
    @Query("SELECT pa.resourceId, pa.resourceType, COUNT(pa) as popularityScore " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.resourceId IS NOT NULL " +
           "AND pa.resourceType = :resourceType " +
           "AND pa.createdAt >= :sinceDate " +
           "GROUP BY pa.resourceId, pa.resourceType " +
           "ORDER BY popularityScore DESC")
    List<Object[]> getMostPopularResources(
        @Param("resourceType") String resourceType, 
        @Param("sinceDate") LocalDateTime sinceDate, 
        Pageable pageable);

    /**
     * Get user engagement metrics (events per session)
     */
    @Query(value = "WITH session_events AS (" +
                   "  SELECT session_id, COUNT(*) as event_count " +
                   "  FROM public.public_analytics " +
                   "  WHERE session_id IS NOT NULL " +
                   "  AND created_at >= :sinceDate " +
                   "  GROUP BY session_id" +
                   ") " +
                   "SELECT " +
                   "  AVG(event_count) as avgEventsPerSession, " +
                   "  MIN(event_count) as minEventsPerSession, " +
                   "  MAX(event_count) as maxEventsPerSession " +
                   "FROM session_events", 
           nativeQuery = true)
    List<Object[]> getUserEngagementMetrics(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get conversion funnel analysis
     */
    @Query("SELECT " +
           "SUM(CASE WHEN pa.eventType = 'site_visit' THEN 1 ELSE 0 END) as visits, " +
           "SUM(CASE WHEN pa.eventType = 'tenant_search' THEN 1 ELSE 0 END) as searches, " +
           "SUM(CASE WHEN pa.eventType = 'tenant_view' THEN 1 ELSE 0 END) as views, " +
           "SUM(CASE WHEN pa.eventType = 'admission_interest' THEN 1 ELSE 0 END) as interests " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.createdAt >= :sinceDate")
    List<Object[]> getConversionFunnelData(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get bounce rate analysis (single event sessions)
     */
    @Query(value = "WITH session_stats AS (" +
                   "  SELECT session_id, COUNT(*) as event_count " +
                   "  FROM public.public_analytics " +
                   "  WHERE session_id IS NOT NULL " +
                   "  AND created_at >= :sinceDate " +
                   "  GROUP BY session_id" +
                   ") " +
                   "SELECT " +
                   "  COUNT(*) as totalSessions, " +
                   "  COUNT(CASE WHEN event_count = 1 THEN 1 END) as bounceSessions " +
                   "FROM session_stats", 
           nativeQuery = true)
    List<Object[]> getBounceRateAnalysis(@Param("sinceDate") LocalDateTime sinceDate);

    /*
     * CLEANUP AND MAINTENANCE OPERATIONS
     */
    
    /**
     * Delete old analytics data (for data retention compliance)
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PublicAnalytics pa " +
           "WHERE pa.createdAt < :beforeDate")
    int deleteAnalyticsDataBefore(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Delete analytics data by event type (cleanup specific events)
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PublicAnalytics pa " +
           "WHERE pa.eventType = :eventType " +
           "AND pa.createdAt < :beforeDate")
    int deleteAnalyticsDataByTypeAndDate(
        @Param("eventType") String eventType, 
        @Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Delete high-volume events older than specified date (for storage optimization)
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PublicAnalytics pa " +
           "WHERE pa.eventType IN ('page_view', 'api_call') " +
           "AND pa.createdAt < :beforeDate")
    int deleteHighVolumeEventsOlderThan(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Archive old analytics data to separate table (pseudo-implementation)
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE public.public_analytics SET metadata = " +
                   "CASE WHEN metadata IS NULL THEN '{\"archived\": true}'::jsonb " +
                   "     ELSE metadata || '{\"archived\": true}'::jsonb END " +
                   "WHERE created_at < :beforeDate", 
           nativeQuery = true)
    int markAnalyticsDataAsArchived(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Count old records for cleanup analysis
     */
    @Query("SELECT COUNT(pa) FROM PublicAnalytics pa " +
           "WHERE pa.createdAt < :beforeDate")
    Long countOldAnalyticsData(@Param("beforeDate") LocalDateTime beforeDate);

    /*
     * NATIVE QUERIES FOR COMPLEX ANALYTICS
     */
    
    /**
     * Get real-time analytics dashboard data
     */
    @Query(value = "SELECT " +
                   "COUNT(*) as total_events, " +
                   "COUNT(DISTINCT session_id) as unique_sessions, " +
                   "COUNT(DISTINCT country_code) as countries, " +
                   "COUNT(DISTINCT referrer_domain) as referrer_domains, " +
                   "COUNT(DISTINCT resource_id) as unique_resources " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate",
           nativeQuery = true)
    List<Object[]> getRealTimeDashboardData(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get advanced user journey analysis
     */
    @Query(value = "WITH session_journeys AS (" +
                   "  SELECT session_id, " +
                   "         array_agg(event_type ORDER BY created_at) as journey, " +
                   "         MIN(created_at) as session_start, " +
                   "         MAX(created_at) as session_end, " +
                   "         COUNT(*) as event_count " +
                   "  FROM public.public_analytics " +
                   "  WHERE session_id IS NOT NULL " +
                   "  AND created_at >= :sinceDate " +
                   "  GROUP BY session_id " +
                   ") " +
                   "SELECT journey, COUNT(*) as frequency " +
                   "FROM session_journeys " +
                   "GROUP BY journey " +
                   "ORDER BY frequency DESC " +
                   "LIMIT 20",
           nativeQuery = true)
    List<Object[]> getUserJourneyAnalysis(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get peak usage hours analysis
     */
    @Query(value = "SELECT " +
                   "EXTRACT(hour FROM created_at) as hour, " +
                   "COUNT(*) as event_count, " +
                   "COUNT(DISTINCT session_id) as unique_sessions, " +
                   "AVG(EXTRACT(epoch FROM (MAX(created_at) - MIN(created_at)))) as avg_session_duration " +
                   "FROM public.public_analytics " +
                   "WHERE created_at >= :sinceDate " +
                   "GROUP BY EXTRACT(hour FROM created_at) " +
                   "ORDER BY hour",
           nativeQuery = true)
    List<Object[]> getPeakUsageHours(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Get cohort analysis (user retention by first visit date)
     */
    @Query(value = "WITH first_visits AS (" +
                   "  SELECT session_id, " +
                   "         DATE(MIN(created_at)) as first_visit_date " +
                   "  FROM public.public_analytics " +
                   "  WHERE session_id IS NOT NULL " +
                   "  GROUP BY session_id " +
                   "), " +
                   "return_visits AS (" +
                   "  SELECT fv.first_visit_date, " +
                   "         DATE(pa.created_at) as return_date, " +
                   "         pa.session_id " +
                   "  FROM first_visits fv " +
                   "  JOIN public.public_analytics pa ON fv.session_id = pa.session_id " +
                   "  WHERE DATE(pa.created_at) > fv.first_visit_date " +
                   ") " +
                   "SELECT first_visit_date, " +
                   "       return_date, " +
                   "       COUNT(DISTINCT session_id) as returning_users " +
                   "FROM return_visits " +
                   "WHERE first_visit_date >= :sinceDate " +
                   "GROUP BY first_visit_date, return_date " +
                   "ORDER BY first_visit_date, return_date",
           nativeQuery = true)
    List<Object[]> getCohortAnalysis(@Param("sinceDate") LocalDate sinceDate);

    /**
     * Get metadata insights (aggregated custom data)
     */
    @Query(value = "SELECT " +
                   "jsonb_object_keys(metadata) as metadata_key, " +
                   "COUNT(*) as usage_count " +
                   "FROM public.public_analytics " +
                   "WHERE metadata IS NOT NULL " +
                   "AND metadata != '{}' " +
                   "AND created_at >= :sinceDate " +
                   "GROUP BY jsonb_object_keys(metadata) " +
                   "ORDER BY usage_count DESC",
           nativeQuery = true)
    List<Object[]> getMetadataInsights(@Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Count events by type in date range
     */
    @Query("SELECT pa.eventType, COUNT(pa) " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY pa.eventType " +
           "ORDER BY COUNT(pa) DESC")
    List<Object[]> countEventsByType(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Find top referrers with limit
     */
    @Query("SELECT pa.referrerDomain, COUNT(pa) " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.referrerDomain IS NOT NULL " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY pa.referrerDomain " +
           "ORDER BY COUNT(pa) DESC")
    List<Object[]> findTopReferrers(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    /**
     * Find top countries with limit
     */
    @Query("SELECT pa.countryCode, COUNT(pa) " +
           "FROM PublicAnalytics pa " +
           "WHERE pa.countryCode IS NOT NULL " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY pa.countryCode " +
           "ORDER BY COUNT(pa) DESC")
    List<Object[]> findTopCountries(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    /**
     * Daily time series for specific event type
     */
    @Query(value = "SELECT DATE(created_at), COUNT(*) " +
                   "FROM public.public_analytics " +
                   "WHERE event_type = :eventType " +
                   "AND created_at BETWEEN :startDate AND :endDate " +
                   "GROUP BY DATE(created_at) " +
                   "ORDER BY DATE(created_at)", 
           nativeQuery = true)
    List<Object[]> findDailyTimeSeriesByEventType(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, @Param("eventType") String eventType);

    /**
     * Daily time series for all events
     */
    @Query(value = "SELECT DATE(created_at), COUNT(*) " +
                   "FROM public.public_analytics " +
                   "WHERE created_at BETWEEN :startDate AND :endDate " +
                   "GROUP BY DATE(created_at) " +
                   "ORDER BY DATE(created_at)", 
           nativeQuery = true)
    List<Object[]> findDailyTimeSeries(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count events today
     */
    @Query(value = "SELECT COUNT(*) FROM public.public_analytics " +
                   "WHERE DATE(created_at) = CURRENT_DATE", 
           nativeQuery = true)
    Long countEventsToday();

    /**
     * Count unique sessions today
     */
    @Query(value = "SELECT COUNT(DISTINCT session_id) FROM public.public_analytics " +
                   "WHERE session_id IS NOT NULL " +
                   "AND DATE(created_at) = CURRENT_DATE", 
           nativeQuery = true)
    Long countUniqueSessionsToday();

    /**
     * Count by resource type and ID
     */
    @Query("SELECT COUNT(pa) FROM PublicAnalytics pa " +
           "WHERE pa.resourceType = :resourceType " +
           "AND pa.resourceId = :resourceId " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate")
    Long countByResourceTypeAndResourceId(@Param("resourceType") String resourceType, @Param("resourceId") UUID resourceId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count unique sessions by resource
     */
    @Query("SELECT COUNT(DISTINCT pa.sessionId) FROM PublicAnalytics pa " +
           "WHERE pa.resourceType = :resourceType " +
           "AND pa.resourceId = :resourceId " +
           "AND pa.sessionId IS NOT NULL " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate")
    Long countUniqueSessionsByResource(@Param("resourceType") String resourceType, @Param("resourceId") UUID resourceId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count events in time range
     */
    @Query("SELECT COUNT(pa) FROM PublicAnalytics pa " +
           "WHERE pa.createdAt BETWEEN :startDate AND :endDate")
    Long countEventsInTimeRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Count unique sessions in time range
     */
    @Query("SELECT COUNT(DISTINCT pa.sessionId) FROM PublicAnalytics pa " +
           "WHERE pa.sessionId IS NOT NULL " +
           "AND pa.createdAt BETWEEN :startDate AND :endDate")
    Long countUniqueSessionsInTimeRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /*
     * DERIVED QUERY METHODS
     */
    
    /**
     * Spring Data derived query methods
     */
    List<PublicAnalytics> findByEventTypeOrderByCreatedAtDesc(String eventType);
    List<PublicAnalytics> findByResourceIdAndResourceTypeOrderByCreatedAtDesc(UUID resourceId, String resourceType);

    List<PublicAnalytics> findTop100ByOrderByCreatedAtDesc();
    List<PublicAnalytics> findTop50ByEventTypeOrderByCreatedAtDesc(String eventType);

    List<PublicAnalytics> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startDate, LocalDateTime endDate);
    List<PublicAnalytics> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime afterDate);

    List<PublicAnalytics> findByCountryCodeAndCreatedAtAfterOrderByCreatedAtDesc(String countryCode, LocalDateTime afterDate);
    List<PublicAnalytics> findByCountryCodeInAndCreatedAtAfterOrderByCreatedAtDesc(List<String> countryCodes, LocalDateTime afterDate);

    List<PublicAnalytics> findByReferrerDomainAndCreatedAtAfterOrderByCreatedAtDesc(String referrerDomain, LocalDateTime afterDate);
    List<PublicAnalytics> findByReferrerDomainIsNotNullAndCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime afterDate);

    List<PublicAnalytics> findBySessionIdOrderByCreatedAtAsc(String sessionId);
    List<PublicAnalytics> findBySessionIdIsNotNullAndCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime afterDate);

    boolean existsByResourceIdAndResourceType(UUID resourceId, String resourceType);
    boolean existsBySessionIdAndCreatedAtAfter(String sessionId, LocalDateTime afterDate);

    long countByEventTypeAndCreatedAtAfter(String eventType, LocalDateTime afterDate);
    long countByResourceIdAndResourceTypeAndCreatedAtAfter(UUID resourceId, String resourceType, LocalDateTime afterDate);
    long countByCountryCodeAndCreatedAtAfter(String countryCode, LocalDateTime afterDate);
    long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT DISTINCT pa.eventType FROM PublicAnalytics pa ORDER BY pa.eventType")
    List<String> findDistinctEventTypes();

    @Query("SELECT DISTINCT pa.resourceType FROM PublicAnalytics pa WHERE pa.resourceType IS NOT NULL ORDER BY pa.resourceType")
    List<String> findDistinctResourceTypes();

    @Query("SELECT DISTINCT pa.countryCode FROM PublicAnalytics pa WHERE pa.countryCode IS NOT NULL ORDER BY pa.countryCode")
    List<String> findDistinctCountryCodes();

    Page<PublicAnalytics> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
