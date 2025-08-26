package com.nexuscore.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Authentication Entry Point for NexusCore Academic platform
 * 
 * This class handles authentication errors and unauthorized access attempts.
 * It provides a standardized JSON response format for authentication failures,
 * ensuring consistent error handling across the application.
 * 
 * Triggered when:
 * - User attempts to access protected resource without valid JWT
 * - JWT token is expired, malformed, or invalid
 * - Authentication process fails for any reason
 */
@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Handles authentication entry point for unauthorized requests
     * 
     * This method is called whenever an unauthenticated user tries to access
     * a protected resource. It returns a standardized JSON error response
     * with appropriate HTTP status and error details.
     * 
     * @param request HTTP servlet request that resulted in authentication failure
     * @param response HTTP servlet response to send error information
     * @param authException Exception that caused the authentication failure
     * @throws IOException if writing response fails
     * @throws ServletException if servlet processing fails
     */
    @Override
    public void commence(HttpServletRequest request, 
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {

        log.error("Authentication error for request {}: {}", request.getRequestURI(), authException.getMessage());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> errorResponse = buildErrorResponse(request, authException);

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }

    /**
     * Builds a standardized error response map
     * 
     * Creates a comprehensive error response with debugging information
     * while being careful not to expose sensitive details in production.
     * 
     * @param request HTTP servlet request that failed authentication
     * @param authException Authentication exception that occurred
     * @return Map<String, Object> structured error response
     */
    private Map<String, Object> buildErrorResponse(HttpServletRequest request, 
                                                  AuthenticationException authException) {
        
        Map<String, Object> errorResponse = new HashMap<>();
        
        errorResponse.put("timestamp", Instant.now().toString());
        errorResponse.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.put("error", "Unauthorized");
        errorResponse.put("message", determineErrorMessage(authException));
        errorResponse.put("path", request.getRequestURI());
        
        errorResponse.put("method", request.getMethod());
        
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId != null) {
            errorResponse.put("correlationId", correlationId);
        }
        
        String tenantHeader = request.getHeader("X-Tenant-ID");
        if (tenantHeader != null) {
            errorResponse.put("tenant", tenantHeader);
        }
        
        return errorResponse;
    }

    /**
     * Determines appropriate error message based on exception type
     * 
     * Provides user-friendly error messages while avoiding exposure
     * of sensitive system information. Different messages for different
     * types of authentication failures.
     * 
     * @param authException Authentication exception that occurred
     * @return String user-friendly error message
     */
    private String determineErrorMessage(AuthenticationException authException) {
        String exceptionMessage = authException.getMessage().toLowerCase();
        
        if (exceptionMessage.contains("expired")) {
            return "Authentication token has expired. Please login again.";
        } else if (exceptionMessage.contains("malformed") || exceptionMessage.contains("invalid")) {
            return "Invalid authentication token. Please login again.";
        } else if (exceptionMessage.contains("signature")) {
            return "Authentication token signature is invalid. Please login again.";
        } else if (exceptionMessage.contains("tenant")) {
            return "Invalid tenant context. Please ensure you are accessing the correct organization.";
        } else if (exceptionMessage.contains("access denied")) {
            return "Access denied. You do not have permission to access this resource.";
        } else {
            return "Authentication required. Please provide valid credentials.";
        }
    }
}