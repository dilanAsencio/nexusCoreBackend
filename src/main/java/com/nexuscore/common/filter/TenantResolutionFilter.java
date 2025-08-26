package com.nexuscore.common.filter;

import com.nexuscore.common.model.TenantEntity;
import com.nexuscore.common.repository.TenantRepository;
import com.nexuscore.common.util.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Tenant Resolution Filter for NexusCore Academic platform
 * 
 * This filter is responsible for resolving the tenant context before any
 * security processing occurs. It extracts tenant information from:
 * 1. HTTP Host header (subdomain extraction)
 * 2. Explicit headers (X-Tenant-ID, X-Subdomain)
 * 3. Path parameters (if configured)
 * 
 * The filter sets up the TenantContext which is used throughout the
 * application for multi-tenant data isolation.
 * 
 * Execution order: HIGHEST_PRECEDENCE + 1 (before security filters)
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Component
@Order(1) // Execute before security filters
@RequiredArgsConstructor
public class TenantResolutionFilter extends OncePerRequestFilter {

    private final TenantRepository tenantRepository;

    // Headers to check for explicit tenant information
    private static final String TENANT_ID_HEADER = "X-Tenant-ID";
    private static final String SUBDOMAIN_HEADER = "X-Subdomain";
    private static final String HOST_HEADER = "Host";

    // Paths that don't require tenant resolution (health checks, actuator, etc.)
    private static final String[] TENANT_EXEMPT_PATHS = {
        "/actuator/health",
        "/actuator/info",
        "/api/actuator/health",
        "/api/actuator/info",
        "/swagger-ui",
        "/v3/api-docs",
        "/favicon.ico"
    };

    /**
     * Main filter logic for tenant resolution
     * 
     * Order of precedence for tenant resolution:
     * 1. X-Tenant-ID header (highest priority)
     * 2. X-Subdomain header
     * 3. Host header subdomain extraction
     * 
     * @param request  HTTP request
     * @param response HTTP response
     * @param filterChain Filter chain to continue processing
     * @throws ServletException if filter processing fails
     * @throws IOException if I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String requestUri = request.getRequestURI();
        String method = request.getMethod();
        
        log.debug("Processing tenant resolution for: {} {}", method, requestUri);

        try {
            // Skip tenant resolution for exempt paths
            if (isTenantExemptPath(requestUri)) {
                log.debug("Skipping tenant resolution for exempt path: {}", requestUri);
                filterChain.doFilter(request, response);
                return;
            }

            // Only resolve tenant if not already set (avoid double processing)
            if (!TenantContext.isSet()) {
                resolveTenant(request);
            } else {
                log.debug("Tenant context already set: {}", TenantContext.getTenantId());
            }

            // Continue with the filter chain
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Error during tenant resolution for {} {}: {}", method, requestUri, e.getMessage(), e);
            // Don't block the request, let it continue without tenant context
            // The downstream components will handle the missing tenant appropriately
            filterChain.doFilter(request, response);
        } finally {
            // Clear tenant context after request processing to prevent leakage
            // This ensures each request starts with a clean tenant context
            TenantContext.clear();
            log.debug("Cleared tenant context after request processing");
        }
    }

    /**
     * Resolves tenant information from the HTTP request
     * 
     * Tries multiple strategies in order of precedence:
     * 1. Direct tenant ID from X-Tenant-ID header
     * 2. Subdomain from X-Subdomain header
     * 3. Subdomain extraction from Host header
     * 
     * @param request HTTP request to extract tenant information from
     */
    private void resolveTenant(HttpServletRequest request) {
        log.debug("Attempting to resolve tenant from request");

        String explicitTenantId = request.getHeader(TENANT_ID_HEADER);
        if (explicitTenantId != null && !explicitTenantId.trim().isEmpty()) {
            if (resolveTenantById(explicitTenantId.trim())) {
                log.debug("Tenant resolved using explicit tenant ID header: {}", explicitTenantId);
                return;
            }
        }

        String explicitSubdomain = request.getHeader(SUBDOMAIN_HEADER);
        if (explicitSubdomain != null && !explicitSubdomain.trim().isEmpty()) {
            if (resolveTenantBySubdomain(explicitSubdomain.trim())) {
                log.debug("Tenant resolved using explicit subdomain header: {}", explicitSubdomain);
                return;
            }
        }

        String host = request.getHeader(HOST_HEADER);
        if (host != null && !host.trim().isEmpty()) {
            String extractedSubdomain = extractSubdomainFromHost(host);
            if (extractedSubdomain != null && resolveTenantBySubdomain(extractedSubdomain)) {
                log.debug("Tenant resolved using subdomain from Host header: {} -> {}", host, extractedSubdomain);
                return;
            }
        }

        log.warn("Could not resolve tenant from request. Host: {}, X-Tenant-ID: {}, X-Subdomain: {}", 
                host, explicitTenantId, explicitSubdomain);

        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            Object principal = auth.getPrincipal();
            if (principal instanceof com.nexuscore.common.security.TenantAwarePrincipal tap) {
                UUID tenantId = tap.getTenantId();
                if (tenantId != null) {
                    tenantRepository.findByIdAndIsActive(tenantId, true)
                        .ifPresent(this::setTenantContext);
                    if (TenantContext.isSet()) {
                        log.debug("Tenant resolved from authenticated principal: {}", tenantId);
                        return;
                    } else {
                        log.warn("Authenticated principal tenant {} not found/inactive", tenantId);
                    }
                }
            }
        }
    }

    /**
     * Resolves tenant by tenant ID
     * 
     * @param tenantIdStr String representation of tenant UUID
     * @return true if tenant was successfully resolved and set in context
     */
    private boolean resolveTenantById(String tenantIdStr) {
        try {
            UUID tenantId = UUID.fromString(tenantIdStr);
            Optional<TenantEntity> tenantOpt = tenantRepository.findByIdAndIsActive(tenantId, true);
            
            if (tenantOpt.isPresent()) {
                TenantEntity tenant = tenantOpt.get();
                setTenantContext(tenant);
                log.info("Tenant resolved by ID: {} ({})", tenant.getId(), tenant.getSubdomain());
                return true;
            } else {
                log.warn("Tenant not found or inactive for ID: {}", tenantId);
                return false;
            }
        } catch (IllegalArgumentException e) {
            log.warn("Invalid tenant ID format: {}", tenantIdStr);
            return false;
        } catch (Exception e) {
            log.error("Error resolving tenant by ID {}: {}", tenantIdStr, e.getMessage());
            return false;
        }
    }

    /**
     * Resolves tenant by subdomain
     * 
     * @param subdomain Subdomain to look up
     * @return true if tenant was successfully resolved and set in context
     */
    private boolean resolveTenantBySubdomain(String subdomain) {
        try {
            Optional<TenantEntity> tenantOpt = tenantRepository.findBySubdomainAndIsActive(subdomain, true);
            
            if (tenantOpt.isPresent()) {
                TenantEntity tenant = tenantOpt.get();
                setTenantContext(tenant);
                log.info("Tenant resolved by subdomain: {} -> {} ({})", 
                        subdomain, tenant.getId(), tenant.getName());
                return true;
            } else {
                log.warn("Tenant not found or inactive for subdomain: {}", subdomain);
                return false;
            }
        } catch (Exception e) {
            log.error("Error resolving tenant by subdomain {}: {}", subdomain, e.getMessage());
            return false;
        }
    }

    /**
     * Extracts subdomain from Host header
     * 
     * Examples:
     * - demo-colegio.localhost:8080 -> demo-colegio
     * - school.nexuscore.com -> school
     * - localhost:8080 -> localhost (fallback for development)
     * - 192.168.1.100:8080 -> null (IP addresses don't have subdomains)
     * 
     * @param host Host header value
     * @return extracted subdomain or null if not extractable
     */
    private String extractSubdomainFromHost(String host) {
        if (host == null || host.trim().isEmpty()) {
            return null;
        }

        try {
            // Remove port if present
            String hostname = host.split(":")[0].toLowerCase().trim();
            
            // Skip IP addresses
            if (isIpAddress(hostname)) {
                log.debug("Skipping subdomain extraction for IP address: {}", hostname);
                return null;
            }

            // For development: handle localhost and similar cases
            if (hostname.equals("localhost") || hostname.equals("127.0.0.1")) {
                log.debug("Development mode: using 'localhost' as subdomain");
                return "localhost";
            }

            // Extract subdomain (everything before the first dot)
            if (hostname.contains(".")) {
                String subdomain = hostname.substring(0, hostname.indexOf('.'));
                
                // Validate subdomain format (alphanumeric and hyphens only)
                if (isValidSubdomain(subdomain)) {
                    return subdomain;
                } else {
                    log.warn("Invalid subdomain format: {}", subdomain);
                    return null;
                }
            } else {
                // No dots found, treat the whole hostname as subdomain (development case)
                if (isValidSubdomain(hostname)) {
                    return hostname;
                }
            }

        } catch (Exception e) {
            log.error("Error extracting subdomain from host {}: {}", host, e.getMessage());
        }

        return null;
    }

    /**
     * Sets the tenant context with all relevant information
     * 
     * @param tenant TenantEntity containing tenant information
     */
    private void setTenantContext(TenantEntity tenant) {
        TenantContext.setTenantId(tenant.getId());
        TenantContext.setSubdomain(tenant.getSubdomain());
        TenantContext.setSchemaName(tenant.getSchemaName());
        
        log.debug("Tenant context set - ID: {}, Subdomain: {}, Schema: {}", 
                tenant.getId(), tenant.getSubdomain(), tenant.getSchemaName());
    }

    /**
     * Checks if a path is exempt from tenant resolution
     * 
     * @param path Request path to check
     * @return true if path is exempt from tenant resolution
     */
    private boolean isTenantExemptPath(String path) {
        if (path == null) {
            return false;
        }

        for (String exemptPath : TENANT_EXEMPT_PATHS) {
            if (path.startsWith(exemptPath)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Checks if a hostname is an IP address
     * 
     * @param hostname Hostname to check
     * @return true if hostname appears to be an IP address
     */
    private boolean isIpAddress(String hostname) {
        // Simple check for IPv4 pattern
        return hostname.matches("^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}$");
    }

    /**
     * Validates subdomain format
     * 
     * Rules:
     * - Alphanumeric characters and hyphens only
     * - Cannot start or end with hyphen
     * - Minimum 1 character, maximum 63 characters
     * 
     * @param subdomain Subdomain to validate
     * @return true if subdomain format is valid
     */
    private boolean isValidSubdomain(String subdomain) {
        if (subdomain == null || subdomain.trim().isEmpty()) {
            return false;
        }

        // Check length
        if (subdomain.length() > 63) {
            return false;
        }

        // Check format: alphanumeric and hyphens, cannot start/end with hyphen
        return subdomain.matches("^[a-zA-Z0-9]([a-zA-Z0-9-]*[a-zA-Z0-9])?$");
    }

    /**
     * Determines if this filter should not be applied to the given request
     * 
     * @param request HTTP request
     * @return true if filter should be skipped
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // This filter should run for all requests except static resources
        String path = request.getRequestURI();
        
        // Skip for static resources
        if (path.contains("/static/") || 
            path.contains("/css/") || 
            path.contains("/js/") || 
            path.contains("/images/") ||
            path.endsWith(".ico") ||
            path.endsWith(".png") ||
            path.endsWith(".jpg") ||
            path.endsWith(".gif") ||
            path.endsWith(".css") ||
            path.endsWith(".js")) {
            
            log.trace("Skipping tenant resolution for static resource: {}", path);
            return true;
        }

        return false;
    }
}