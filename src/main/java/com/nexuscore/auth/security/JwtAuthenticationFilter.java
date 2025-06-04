package com.nexuscore.auth.security;

import com.nexuscore.auth.service.CustomUserDetailsService;
import com.nexuscore.common.util.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import java.util.stream.Collectors;

import java.io.IOException;
import java.util.UUID;

/**
 * JWT Authentication Filter for NexusCore Academic platform
 * 
 * This filter intercepts HTTP requests to:
 * - Extract JWT tokens from Authorization header
 * - Validate token integrity and expiration
 * - Set up Spring Security authentication context
 * - Configure multi-tenant context for the request
 * - Handle authentication errors gracefully
 * 
 * The filter runs once per request and is applied to all protected endpoints.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TENANT_HEADER = "X-Tenant-ID";

    /**
     * Main filter method that processes each HTTP request
     * 
     * Extracts JWT token, validates it, and sets up authentication context
     * if the token is valid. Also configures tenant context for multi-tenancy.
     * 
     * @param request     HTTP servlet request
     * @param response    HTTP servlet response
     * @param filterChain Filter chain to continue processing
     * @throws ServletException if servlet processing fails
     * @throws IOException      if I/O operation fails
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            String token = extractTokenFromRequest(request);

            if (token != null && jwtUtil.validateTokenType(token, JwtUtil.TokenType.ACCESS)) {
                String username = jwtUtil.getUsernameFromToken(token);
                UUID tenantId = jwtUtil.getTenantIdFromToken(token);
                UUID userId = jwtUtil.getUserIdFromToken(token);

                if (username != null && tenantId != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    setupTenantContext(request, tenantId);

                    UserDetails userDetails = userDetailsService.loadUserByUsernameAndTenantId(username, tenantId);

                    if (userDetails != null) {
                        List<String> tokenAuthorities = jwtUtil.getAuthoritiesFromToken(token);
                        List<GrantedAuthority> authorities = tokenAuthorities.stream()
                                .map(SimpleGrantedAuthority::new)
                                .collect(Collectors.toList());

                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                authorities);

                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        if (jwtUtil.isFirstLoginToken(token)) {
                            String requestPath = request.getRequestURI();
                            if (!requestPath.equals("/api/auth/change-password") &&
                                    !requestPath.equals("/api/auth/logout") &&
                                    !requestPath.equals("/api/auth/me")) {

                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                response.setContentType("application/json");
                                response.getWriter().write(
                                        "{\"success\":false,\"message\":\"Password change required for first login\",\"code\":\"FIRST_LOGIN_PASSWORD_CHANGE_REQUIRED\"}");
                                return;
                            }
                        }

                        log.debug("Authentication set for user: {} in tenant: {}", username, tenantId);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication in security context: {}", e.getMessage());
            TenantContext.clear();
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts JWT token from the Authorization header
     * 
     * Looks for "Bearer " prefix in the Authorization header and extracts
     * the actual token part. Returns null if no valid token is found.
     * 
     * @param request HTTP servlet request
     * @return String JWT token or null if not found/invalid
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (StringUtils.hasText(authHeader) && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length());
        }

        return null;
    }

    /**
     * Sets up tenant context for multi-tenant operations
     * 
     * Configures the TenantContext with information from the JWT token
     * and optionally from request headers. This context is used throughout
     * the request processing for tenant-specific operations.
     * 
     * @param request           HTTP servlet request
     * @param tenantIdFromToken Tenant ID extracted from JWT token
     */
    private void setupTenantContext(HttpServletRequest request, UUID tenantIdFromToken) {
        try {
            UUID tenantId = tenantIdFromToken;

            String tenantHeader = request.getHeader(TENANT_HEADER);
            if (StringUtils.hasText(tenantHeader)) {
                UUID headerTenantId = UUID.fromString(tenantHeader);

                if (!tenantId.equals(headerTenantId)) {
                    log.warn("Tenant ID mismatch: token={}, header={}", tenantId, headerTenantId);
                    throw new SecurityException("Tenant ID mismatch between token and header");
                }
            }

            String subdomain = extractSubdomainFromRequest(request);

            TenantContext.setTenantId(tenantId);
            if (subdomain != null) {
                TenantContext.setSubdomain(subdomain);
                TenantContext.setSchemaName("tenant_" + subdomain);
            }

            log.debug("Tenant context set: tenantId={}, subdomain={}", tenantId, subdomain);

        } catch (Exception e) {
            log.error("Error setting up tenant context: {}", e.getMessage());
            throw new SecurityException("Invalid tenant context", e);
        }
    }

    /**
     * Extracts subdomain from the request URL or Host header
     * 
     * Attempts to determine the tenant subdomain from the request.
     * This can be useful for subdomain-based tenant identification.
     * 
     * @param request HTTP servlet request
     * @return String subdomain or null if not determinable
     */
    private String extractSubdomainFromRequest(HttpServletRequest request) {
        try {
            String host = request.getHeader("Host");
            if (host != null && host.contains(".")) {
                String[] parts = host.split("\\.");
                if (parts.length >= 2 && !parts[0].equals("www")) {
                    return parts[0];
                }
            }

            return null;
        } catch (Exception e) {
            log.debug("Could not extract subdomain from request: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Determines if this filter should be applied to the given request
     * 
     * Skip filtering for certain endpoints like public health checks,
     * documentation, or static resources to improve performance.
     * 
     * @param request HTTP servlet request
     * @return boolean true if filter should be skipped
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/api/actuator/health") ||
                path.startsWith("/api/actuator/info") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/api/public/") ||
                path.equals("/api/auth/login") ||
                path.equals("/api/auth/refresh-token") ||
                path.equals("/api/auth/reset-password-request") ||
                path.equals("/api/auth/reset-password");
    }

    /**
     * Cleanup method called when request processing is complete
     * 
     * Ensures tenant context is cleared to prevent context leakage
     * between requests in multi-threaded environments.
     */
    @Override
    public void destroy() {
        TenantContext.clear();
        super.destroy();
    }
}