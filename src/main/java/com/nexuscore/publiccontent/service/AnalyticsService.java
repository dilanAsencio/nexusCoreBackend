package com.nexuscore.publiccontent.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.nexuscore.publiccontent.dto.SystemInfoResponseDto;
import com.nexuscore.publiccontent.dto.AnalyticsTrackRequestDto;
import com.nexuscore.publiccontent.model.PublicAnalytics;
import com.nexuscore.publiccontent.repository.PublicAnalyticsRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Public analytics service for tracking and aggregating anonymous events.
 * <p>
 * Persists anonymous page and action events and exposes lightweight
 * aggregates for dashboards and filters (top referrers, countries, event
 * types).
 * </p>
 *
 * <ul>
 * <li>Track anonymous events (read/write)</li>
 * <li>Recent events feed (read-only)</li>
 * <li>Aggregations by type/country/referrer/time</li>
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
public class AnalyticsService {

    private final PublicAnalyticsRepository analyticsRepository;

    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 50;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Track a public anonymous event. Hashes should be provided upstream
     * (ip/user-agent) or ensured by gateway. This method only persists the payload.
     *
     * @param request     analytics track request
     * @param httpRequest HTTP request to extract client information
     */
    @Transactional
    public void track(AnalyticsTrackRequestDto request, HttpServletRequest httpRequest) {
        log.debug("Tracking analytics event: {}", request);

        if (request == null) {
            log.warn("Analytics track request is null");
            return;
        }

        if (request.getEventType() == null || request.getEventType().trim().isEmpty()) {
            log.warn("Event type is null or empty, skipping tracking");
            return;
        }

        try {
            PublicAnalytics entity = PublicAnalytics.createEvent(
                    PublicAnalytics.EventType.fromValue(request.getEventType()),
                    extractClientIp(httpRequest),
                    httpRequest.getHeader("User-Agent"),
                    request.getReferrer());

            entity.setResourceId(request.getResourceId());
            entity.setResourceType(request.getResourceType());
            entity.setSessionId(request.getSessionId());

            if (request.getMetadata() != null) {
                request.getMetadata().forEach(entity::addMetadata);
            }

            analyticsRepository.save(entity);

            log.info("Persisted analytics event type={}, resourceType={}",
                    request.getEventType(), request.getResourceType());

        } catch (Exception e) {
            log.error("Failed to track analytics event: {}", request.toLogString(), e);
            throw new RuntimeException("Failed to track analytics event", e);
        }
    }

    /**
     * Recent events (most recent first).
     *
     * @param pageable pagination
     * @return page of PublicAnalytics
     */
    public Page<PublicAnalytics> getRecent(Pageable pageable) {
        log.debug("Fetching recent analytics. pageable={}", pageable);

        Page<PublicAnalytics> page = analyticsRepository.findAllByOrderByCreatedAtDesc(pageable);

        log.info("Fetched {} recent analytics events (page {} of {})",
                page.getNumberOfElements(), page.getNumber(), page.getTotalPages());

        return page;
    }

    /**
     * Count events grouped by type within a date window.
     *
     * @param from inclusive start (UTC)
     * @param to   exclusive end (UTC)
     * @return map type -> count
     */
    public Map<String, Long> countByType(Instant from, Instant to) {
        log.debug("Aggregating countByType from={} to={}", from, to);

        validateTimeWindow(from, to);

        List<Object[]> results = analyticsRepository.countEventsByType(
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC));

        Map<String, Long> counts = results.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]));

        log.info("Counted {} event types in time window", counts.size());

        return counts;
    }

    /**
     * Top referrers within a date window.
     *
     * @param from  inclusive start (UTC)
     * @param to    exclusive end (UTC)
     * @param limit max rows
     * @return list of (referrerDomain, count)
     */
    public List<Map.Entry<String, Long>> topReferrers(Instant from, Instant to, int limit) {
        log.debug("Top referrers from={} to={}, limit={}", from, to, limit);

        validateTimeWindow(from, to);
        int safeLimit = validateLimit(limit);

        List<Object[]> results = analyticsRepository.findTopReferrers(
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC),
                PageRequest.of(0, safeLimit));

        List<Map.Entry<String, Long>> topReferrers = results.stream()
                .map(row -> Map.entry((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());

        log.info("Found {} top referrers", topReferrers.size());

        return topReferrers;
    }

    /**
     * Top countries within a date window.
     *
     * @param from  inclusive start (UTC)
     * @param to    exclusive end (UTC)
     * @param limit max rows
     * @return list of (countryCode, count)
     */
    public List<Map.Entry<String, Long>> topCountries(Instant from, Instant to, int limit) {
        log.debug("Top countries from={} to={}, limit={}", from, to, limit);

        validateTimeWindow(from, to);
        int safeLimit = validateLimit(limit);

        List<Object[]> results = analyticsRepository.findTopCountries(
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC),
                PageRequest.of(0, safeLimit));

        List<Map.Entry<String, Long>> topCountries = results.stream()
                .map(row -> Map.entry((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());

        log.info("Found {} top countries", topCountries.size());

        return topCountries;
    }

    /**
     * Events time series by day (UTC) for a given type (optional).
     *
     * @param from      inclusive start (UTC)
     * @param to        exclusive end (UTC)
     * @param eventType optional event type filter (null for all)
     * @return map date(YYYY-MM-DD) -> count
     */
    public Map<String, Long> timeSeriesDaily(Instant from, Instant to, String eventType) {
        log.debug("Time series daily from={} to={}, type={}", from, to, eventType);

        validateTimeWindow(from, to);

        List<Object[]> results;
        if (eventType != null && !eventType.trim().isEmpty()) {
            results = analyticsRepository.findDailyTimeSeriesByEventType(
                    LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                    LocalDateTime.ofInstant(to, ZoneOffset.UTC),
                    eventType.trim());
        } else {
            results = analyticsRepository.findDailyTimeSeries(
                    LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                    LocalDateTime.ofInstant(to, ZoneOffset.UTC));
        }

        Map<String, Long> timeSeries = results.stream()
                .collect(Collectors.toMap(
                        row -> ((LocalDateTime) row[0]).format(DATE_FORMATTER),
                        row -> (Long) row[1]));

        log.info("Generated time series with {} data points", timeSeries.size());

        return timeSeries;
    }

    /**
     * Public system info for /system-info endpoint (lightweight, static/dynamic
     * mix).
     *
     * @return system info dto
     */
    public SystemInfoResponseDto getPublicSystemInfo() {
        log.debug("Generating public system info");

        try {
            // Get basic system statistics
            Long totalEvents = analyticsRepository.count();
            Long todayEvents = analyticsRepository.countEventsToday();
            Long uniqueSessions = analyticsRepository.countUniqueSessionsToday();

            // Create system info response
            SystemInfoResponseDto systemInfo = SystemInfoResponseDto.builder()
                    .systemName("NexusCore Académico")
                    .version("1.0.0")
                    .description("Sistema de gestión académica multi-tenant")
                    .status("operational")
                    .build();

            log.info("Generated system info: {} total events, {} today, {} unique sessions",
                    totalEvents, todayEvents, uniqueSessions);

            return systemInfo;

        } catch (Exception e) {
            log.error("Failed to generate system info", e);
            // Return minimal system info on error
            return SystemInfoResponseDto.builder()
                    .systemName("NexusCore Académico")
                    .version("1.0.0")
                    .status("operational")
                    .build();
        }
    }

    /**
     * Get event statistics for a specific resource.
     *
     * @param resourceType resource type
     * @param resourceId   resource id
     * @param from         start time
     * @param to           end time
     * @return map with event statistics
     */
    public Map<String, Object> getResourceStatistics(String resourceType, UUID resourceId, Instant from, Instant to) {
        log.debug("Getting resource statistics. resourceType={}, resourceId={}, from={}, to={}",
                resourceType, resourceId, from, to);

        validateTimeWindow(from, to);

        Map<String, Object> stats = new java.util.HashMap<>();

        Long totalViews = analyticsRepository.countByResourceTypeAndResourceId(
                resourceType, resourceId,
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC));

        Long uniqueSessions = analyticsRepository.countUniqueSessionsByResource(
                resourceType, resourceId,
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC));

        stats.put("totalViews", totalViews);
        stats.put("uniqueSessions", uniqueSessions);
        stats.put("resourceType", resourceType);
        stats.put("resourceId", resourceId);

        log.info("Resource statistics: {} total views, {} unique sessions", totalViews, uniqueSessions);

        return stats;
    }

    /**
     * Get user engagement metrics.
     *
     * @param from start time
     * @param to   end time
     * @return map with engagement metrics
     */
    public Map<String, Object> getEngagementMetrics(Instant from, Instant to) {
        log.debug("Getting engagement metrics from={} to={}", from, to);

        validateTimeWindow(from, to);

        Map<String, Object> metrics = new java.util.HashMap<>();

        Long totalEvents = analyticsRepository.countEventsInTimeRange(
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC));

        Long uniqueSessions = analyticsRepository.countUniqueSessionsInTimeRange(
                LocalDateTime.ofInstant(from, ZoneOffset.UTC),
                LocalDateTime.ofInstant(to, ZoneOffset.UTC));

        Double avgEventsPerSession = uniqueSessions > 0 ? (double) totalEvents / uniqueSessions : 0.0;

        metrics.put("totalEvents", totalEvents);
        metrics.put("uniqueSessions", uniqueSessions);
        metrics.put("avgEventsPerSession", avgEventsPerSession);

        log.info("Engagement metrics: {} total events, {} unique sessions, {:.2f} avg per session",
                totalEvents, uniqueSessions, avgEventsPerSession);

        return metrics;
    }

    /*
     * PRIVATE UTILITY METHODS
     */

    /**
     * Validate time window parameters.
     *
     * @param from start time
     * @param to   end time
     */
    private void validateTimeWindow(Instant from, Instant to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Time window parameters cannot be null");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Start time cannot be after end time");
        }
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

    /**
     * Extract client IP address from request headers or remote address.
     */
    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp.trim();
        }

        return request.getRemoteAddr();
    }
}
