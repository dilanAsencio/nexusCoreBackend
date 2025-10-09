package com.nexuscore.auth.security;

import com.nexuscore.auth.service.CustomUserDetailsService;
import com.nexuscore.common.repository.TenantRepository;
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
 * - Configure multi-tenant context for the request from token claims
 * - Handle authentication errors gracefully
 * 
 * The filter runs once per request and is applied to all protected endpoints.
 * It works in conjunction with TenantResolutionFilter to ensure tenant context
 * is properly established from either subdomain resolution or JWT token claims.
 */
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final TenantRepository tenantRepository;

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TENANT_HEADER = "X-Tenant-ID";

    /**
     * Main filter method that processes each HTTP request
     * 
     * Extracts JWT token, validates it, sets up tenant context from token claims,
     * and configures authentication context if the token is valid.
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
                UUID tenantIdFromToken = jwtUtil.getTenantIdFromToken(token);
                UUID userId = jwtUtil.getUserIdFromToken(token);

                log.debug("🔍 Token info: username={}, tenantId={}, userId={}", username, tenantIdFromToken, userId);
                log.debug("🔍 SecurityContext ya tiene auth: {}",
                        SecurityContextHolder.getContext().getAuthentication() != null);

                if (username != null && tenantIdFromToken != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    setupTenantContextFromToken(request, tenantIdFromToken);

                    UserDetails userDetails = userDetailsService.loadUserByUsernameAndTenantId(username,
                            tenantIdFromToken);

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
                            if (!isAllowedFirstLoginPath(requestPath)) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                response.setContentType("application/json");
                                response.getWriter().write(
                                        "{\"success\":false,\"message\":\"Password change required for first login\",\"code\":\"FIRST_LOGIN_PASSWORD_CHANGE_REQUIRED\"}");
                                return;
                            }
                        }
                    } else {
                        log.warn("❌ UserDetails es null para username: {}", username);
                    }
                } else {
                    log.debug("❌ Condiciones no cumplidas: username={}, tenantId={}, authExists={}",
                            username != null, tenantIdFromToken != null,
                            SecurityContextHolder.getContext().getAuthentication() != null);
                }
            } else {
                log.debug("❌ Token no válido o no es tipo ACCESS");
            }
        } catch (Exception e) {
            log.error("❌ Cannot set user authentication in security context: {}", e.getMessage(), e);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Sets the tenant context from JWT token claims
     * 
     * If the TenantContext is not already set (by TenantResolutionFilter),
     * it configures it using the JWT token information. Also loads additional
     * tenant information from the database if necessary.
     * 
     * @param request           HTTP servlet request
     * @param tenantIdFromToken Tenant ID extracted from the JWT token
     */
    private void setupTenantContextFromToken(HttpServletRequest request, UUID tenantIdFromToken) {
        try {
            if (TenantContext.isSet()) {
                UUID currentTenantId = TenantContext.getTenantId();

                if (!tenantIdFromToken.equals(currentTenantId)) {
                    log.warn("Tenant ID mismatch: context={}, token={}", currentTenantId, tenantIdFromToken);
                    throw new SecurityException("Tenant ID mismatch between context and token");
                }

                log.debug("Tenant context already set and matches token: {}", currentTenantId);
                return;
            }

            log.debug("Setting tenant context from JWT token: {}", tenantIdFromToken);

            String tenantHeader = request.getHeader(TENANT_HEADER);
            if (StringUtils.hasText(tenantHeader)) {
                try {
                    UUID headerTenantId = UUID.fromString(tenantHeader);
                    if (!tenantIdFromToken.equals(headerTenantId)) {
                        log.warn("Tenant ID mismatch: token={}, header={}", tenantIdFromToken, headerTenantId);
                        throw new SecurityException("Tenant ID mismatch between token and header");
                    }
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid tenant ID format in header: {}", tenantHeader);
                    throw new SecurityException("Invalid tenant ID format in header");
                }
            }

            tenantRepository.findByIdAndIsActive(tenantIdFromToken, true)
                    .ifPresentOrElse(
                            tenant -> {
                                TenantContext.setTenantId(tenant.getId());
                                TenantContext.setSubdomain(tenant.getSubdomain());
                                TenantContext.setSchemaName(tenant.getSchemaName());

                                log.info("Tenant context set from token: id={}, subdomain={}, schema={}",
                                        tenant.getId(), tenant.getSubdomain(), tenant.getSchemaName());
                            },
                            () -> {
                                log.error("Tenant not found or inactive for ID from token: {}", tenantIdFromToken);
                                throw new SecurityException("Tenant not found or inactive");
                            });

        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error setting up tenant context from token: {}", e.getMessage(), e);
            throw new SecurityException("Error setting up tenant context", e);
        }
    }

    /**
     * Checks if a path is allowed during first login
     *
     * @param requestPath Request path
     * @return true if the path is allowed for users on first login
     */
    private boolean isAllowedFirstLoginPath(String requestPath) {
        return requestPath.equals("/api/auth/change-password") ||
                requestPath.equals("/api/auth/logout") ||
                requestPath.equals("/api/auth/me");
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
     * Note: We don't clear TenantContext here because TenantResolutionFilter
     * handles the cleanup in its finally block to prevent context leakage.
     */
    @Override
    public void destroy() {
        super.destroy();
    }
}