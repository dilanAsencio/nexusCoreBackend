package com.nexuscore.publiccontent.interceptor;

import com.nexuscore.common.exception.ApiResponse;
import com.nexuscore.publiccontent.config.RateLimitConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiting interceptor for public API endpoints.
 * 
 * This interceptor applies rate limiting to prevent abuse of public endpoints
 * while maintaining good performance for legitimate users.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    // Simple in-memory rate limiting storage
    private final Map<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String clientIp = getClientIpAddress(request);
        String requestPath = request.getRequestURI();
        
        log.debug("Rate limiting check for IP: {} on path: {}", clientIp, requestPath);

        // Determine rate limit based on endpoint
        int limit = getRateLimitForPath(requestPath);
        
        // Check rate limit
        if (isRateLimitExceeded(clientIp, limit)) {
            log.warn("Rate limit exceeded for IP: {} on path: {}", clientIp, requestPath);
            sendRateLimitResponse(response);
            return false;
        }
        
        log.debug("Rate limit check passed for IP: {}", clientIp);
        return true;
    }

    /**
     * Determines the rate limit for a given request path.
     * 
     * @param requestPath The request URI path
     * @return Rate limit (requests per minute)
     */
    private int getRateLimitForPath(String requestPath) {
        if (requestPath.contains("/search")) {
            return RateLimitConfig.SEARCH_API_LIMIT;
        } else if (requestPath.matches(".*/\\w+$") && !requestPath.contains("/tags") && !requestPath.contains("/authors")) {
            // Individual article view (ends with slug)
            return RateLimitConfig.ARTICLE_VIEW_LIMIT;
        } else {
            return RateLimitConfig.PUBLIC_API_LIMIT;
        }
    }

    /**
     * Checks if the rate limit is exceeded for a given IP.
     * 
     * @param clientIp Client IP address
     * @param limit Rate limit (requests per minute)
     * @return true if rate limit is exceeded
     */
    private boolean isRateLimitExceeded(String clientIp, int limit) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(1);
        
        RateLimitInfo rateLimitInfo = rateLimitMap.computeIfAbsent(clientIp, k -> new RateLimitInfo());
        
        // Clean old requests outside the window
        rateLimitInfo.cleanOldRequests(windowStart);
        
        // Check if limit is exceeded
        if (rateLimitInfo.getRequestCount() >= limit) {
            return true;
        }
        
        // Add current request
        rateLimitInfo.addRequest(now);
        return false;
    }

    /**
     * Extracts the client IP address from the request.
     * 
     * @param request HTTP request
     * @return Client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Sends a rate limit exceeded response.
     * 
     * @param response HTTP response
     * @throws IOException If response writing fails
     */
    private void sendRateLimitResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        ApiResponse<Object> apiResponse = ApiResponse.builder()
                .success(false)
                .message("Rate limit exceeded. Please try again later.")
                .build();
        
        String jsonResponse = objectMapper.writeValueAsString(apiResponse);
        response.getWriter().write(jsonResponse);
    }

    /**
     * Simple rate limit info storage class.
     */
    private static class RateLimitInfo {
        private final java.util.List<LocalDateTime> requests = new java.util.concurrent.CopyOnWriteArrayList<>();

        public void addRequest(LocalDateTime timestamp) {
            requests.add(timestamp);
        }

        public void cleanOldRequests(LocalDateTime windowStart) {
            requests.removeIf(timestamp -> timestamp.isBefore(windowStart));
        }

        public int getRequestCount() {
            return requests.size();
        }
    }
}
