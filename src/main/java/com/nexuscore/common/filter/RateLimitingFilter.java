package com.nexuscore.common.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple IP-based rate limiting filter using Bucket4j (in-memory).
 * 100 requests per minute per IP. Skips OPTIONS and configured excludes.
 * For distributed setups, migrate buckets to Redis in a future phase.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class RateLimitingFilter extends OncePerRequestFilter {

    private final int capacity;
    private final int windowSeconds;
    private final Set<String> excludePatterns;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final AntPathMatcher matcher = new AntPathMatcher();

    /**
     * Constructor for RateLimitingFilter.
     *
     * @param capacity maximum requests allowed in the time window
     * @param windowSeconds time window in seconds
     * @param excludePatterns array of path patterns to exclude from rate limiting
     */
    public RateLimitingFilter(int capacity, int windowSeconds, String[] excludePatterns) {
        this.capacity = capacity;
        this.windowSeconds = windowSeconds;
        this.excludePatterns = Set.of(excludePatterns);
    }

    /**
     * Determine if the request should be filtered.
     * Excludes OPTIONS requests and paths matching exclude patterns.
     *
     * @param request HTTP request
     * @return true if request should not be filtered
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String path = request.getRequestURI();
        return excludePatterns.stream().anyMatch(pattern -> matcher.match(pattern, path));
    }

    /**
     * Apply rate limiting logic to the request.
     * Creates or retrieves a bucket for the client IP and checks if request is allowed.
     *
     * @param request HTTP request
     * @param response HTTP response
     * @param filterChain filter chain
     * @throws ServletException if servlet error occurs
     * @throws IOException if I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String clientIp = extractClientIp(request);
        Bucket bucket = buckets.computeIfAbsent(clientIp, k -> newBucket());

        if (bucket.tryConsume(1)) {
            response.setHeader("X-Rate-Limit-Limit", String.valueOf(capacity));
            response.setHeader("X-Rate-Limit-Remaining", String.valueOf(bucket.getAvailableTokens()));
            response.setHeader("X-Rate-Limit-Reset", String.valueOf(System.currentTimeMillis() + (windowSeconds * 1000)));
            
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(windowSeconds));
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            String errorResponse = "{\n" +
                    "  \"success\": false,\n" +
                    "  \"message\": \"Rate limit exceeded. Please try again later.\",\n" +
                    "  \"retryAfter\": " + windowSeconds + "\n" +
                    "}";
            
            response.getWriter().write(errorResponse);
        }
    }

    /**
     * Create a new rate limiting bucket with the configured capacity and window.
     *
     * @return new Bucket instance
     */
    private Bucket newBucket() {
        Refill refill = Refill.intervally(capacity, Duration.ofSeconds(windowSeconds));
        Bandwidth limit = Bandwidth.classic(capacity, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    /**
     * Extract client IP address from request headers or remote address.
     * Checks X-Forwarded-For, X-Real-IP headers for proxy scenarios.
     *
     * @param request HTTP request
     * @return client IP address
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

    /**
     * Get current bucket statistics for monitoring purposes.
     *
     * @return map of IP addresses to their bucket statistics
     */
    public Map<String, Map<String, Object>> getBucketStatistics() {
        Map<String, Map<String, Object>> stats = new ConcurrentHashMap<>();
        
        buckets.forEach((ip, bucket) -> {
            Map<String, Object> bucketStats = new ConcurrentHashMap<>();
            bucketStats.put("availableTokens", bucket.getAvailableTokens());
            bucketStats.put("consumedTokens", capacity - bucket.getAvailableTokens());
            bucketStats.put("capacity", capacity);
            bucketStats.put("windowSeconds", windowSeconds);
            stats.put(ip, bucketStats);
        });
        
        return stats;
    }

    /**
     * Clear all rate limiting buckets (useful for testing or maintenance).
     */
    public void clearBuckets() {
        buckets.clear();
    }

    /**
     * Get the number of active buckets (unique IPs being tracked).
     *
     * @return number of active buckets
     */
    public int getActiveBucketCount() {
        return buckets.size();
    }
}
