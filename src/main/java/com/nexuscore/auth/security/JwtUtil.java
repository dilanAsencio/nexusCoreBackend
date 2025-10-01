package com.nexuscore.auth.security;

import com.nexuscore.auth.model.RoleEntity;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JWT Token utility class for NexusCore Academic platform
 * 
 * This utility provides methods for:
 * - Generating access and refresh tokens
 * - Validating token integrity and expiration
 * - Extracting claims and user information from tokens
 * - Multi-tenant context management within tokens
 * - Security and role-based claims handling
 */
@Component
@Slf4j
public class JwtUtil {

    private final String jwtSecret;
    private final long jwtExpirationMs;
    private final long jwtRefreshExpirationMs;
    private final SecretKey key;

    /**
     * Constructor that initializes JWT configuration
     * 
     * @param jwtSecret Base64 encoded secret key for JWT signing
     * @param jwtExpirationMs Access token expiration time in milliseconds
     * @param jwtRefreshExpirationMs Refresh token expiration time in milliseconds
     */
    public JwtUtil(
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expiration}") long jwtExpirationMs,
            @Value("${jwt.refresh-expiration}") long jwtRefreshExpirationMs) {
        
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
        this.jwtRefreshExpirationMs = jwtRefreshExpirationMs;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    /**
     * Generates an access token for authenticated user
     *
     * @param authentication Spring Security authentication object
     * @param tenantId       UUID of the tenant/organization
     * @param userId         UUID of the user
     * @param isFirstLogin   boolean indicating if this is user's first login
     * @param roles
     * @return String JWT access token
     */
    public String generateAccessToken(Authentication authentication, UUID tenantId, UUID userId, boolean isFirstLogin, Set<RoleEntity> roles) {
        CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
        
        return generateToken(
            userPrincipal.getUsername(),
            tenantId,
            userId,
            extractAuthorities(authentication),
            jwtExpirationMs,
            TokenType.ACCESS,
            isFirstLogin,
            roles
        );
    }

    /**
     * Generates a refresh token for token renewal
     * 
     * @param username Username of the authenticated user
     * @param tenantId UUID of the tenant/organization
     * @param userId UUID of the user
     * @return String JWT refresh token
     */
    public String generateRefreshToken(String username, UUID tenantId, UUID userId, Set<RoleEntity> roles) {
        return generateToken(
            username,
            tenantId,
            userId,
            null,
            jwtRefreshExpirationMs,
            TokenType.REFRESH,
            false,
            roles
        );
    }

    /**
     * Generates a password reset token
     * 
     * @param username Username of the user requesting password reset
     * @param tenantId UUID of the tenant/organization
     * @param userId UUID of the user
     * @return String JWT password reset token (short-lived)
     */
    public String generatePasswordResetToken(String username, UUID tenantId, UUID userId, Set<RoleEntity> roles) {
        return generateToken(
            username,
            tenantId,
            userId,
            null,
            900000,
            TokenType.PASSWORD_RESET,
            false,
            roles
        );
    }

    /**
     * Internal method to generate JWT tokens with specified parameters
     * 
     * @param username Username for token subject
     * @param tenantId Tenant UUID
     * @param userId User UUID
     * @param authorities List of user authorities/roles
     * @param expirationMs Token expiration time in milliseconds
     * @param tokenType Type of token being generated
     * @param isFirstLogin Whether this is a first login token
     * @return String Generated JWT token
     */
    private String generateToken(String username, UUID tenantId, UUID userId, 
                                List<String> authorities, long expirationMs, 
                                TokenType tokenType, boolean isFirstLogin,Set<RoleEntity> roles) {
        
        Instant now = Instant.now();
        Instant expiration = now.plus(expirationMs, ChronoUnit.MILLIS);

        Set<String> roleNames = roles
                .stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toSet());
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("tenant_id", tenantId.toString());
        claims.put("user_id", userId.toString());
        claims.put("token_type", tokenType.toString());
        claims.put("first_login", isFirstLogin);
        claims.put("roles", roleNames);
        
        if (authorities != null && tokenType == TokenType.ACCESS) {
            claims.put("authorities", authorities);
        }
        
        claims.put("jti", UUID.randomUUID().toString());
        
        return Jwts.builder()
                .subject(username)
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
    }

    /**
     * Validates JWT token integrity and expiration
     * 
     * @param token JWT token to validate
     * @return boolean true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (SecurityException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Validates token and checks if it's of specific type
     * 
     * @param token JWT token to validate
     * @param expectedType Expected token type
     * @return boolean true if token is valid and of expected type
     */
    public boolean validateTokenType(String token, TokenType expectedType) {
        if (!validateToken(token)) {
            return false;
        }
        
        try {
            String tokenType = getTokenTypeFromToken(token);
            return expectedType.toString().equals(tokenType);
        } catch (Exception e) {
            log.error("Error validating token type: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extracts username from JWT token
     * 
     * @param token JWT token
     * @return String username extracted from token
     */
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * Extracts tenant ID from JWT token
     * 
     * @param token JWT token
     * @return UUID tenant ID extracted from token
     */
    public UUID getTenantIdFromToken(String token) {
        String tenantIdStr = (String) getClaimsFromToken(token).get("tenant_id");
        return UUID.fromString(tenantIdStr);
    }

    /**
     * Extracts user ID from JWT token
     * 
     * @param token JWT token
     * @return UUID user ID extracted from token
     */
    public UUID getUserIdFromToken(String token) {
        String userIdStr = (String) getClaimsFromToken(token).get("user_id");
        return UUID.fromString(userIdStr);
    }

    /**
     * Extracts token type from JWT token
     * 
     * @param token JWT token
     * @return String token type extracted from token
     */
    public String getTokenTypeFromToken(String token) {
        return (String) getClaimsFromToken(token).get("token_type");
    }

    /**
     * Checks if token represents a first login
     * 
     * @param token JWT token
     * @return boolean true if this is a first login token
     */
    public boolean isFirstLoginToken(String token) {
        Boolean firstLogin = (Boolean) getClaimsFromToken(token).get("first_login");
        return firstLogin != null && firstLogin;
    }

    /**
     * Extracts authorities/roles from JWT token
     * 
     * @param token JWT token
     * @return List<String> list of authorities extracted from token
     */
    @SuppressWarnings("unchecked")
    public List<String> getAuthoritiesFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return (List<String>) claims.get("authorities");
    }

    /**
     * Gets token expiration date
     * 
     * @param token JWT token
     * @return Date expiration date of the token
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimsFromToken(token).getExpiration();
    }

    /**
     * Checks if token is expired
     * 
     * @param token JWT token
     * @return boolean true if token is expired
     */
    public boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * Gets JWT ID for token revocation tracking
     * 
     * @param token JWT token
     * @return String JWT ID
     */
    public String getJwtIdFromToken(String token) {
        return (String) getClaimsFromToken(token).get("jti");
    }

    /**
     * Extracts all claims from JWT token
     * 
     * @param token JWT token
     * @return Claims object containing all token claims
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts authorities from Spring Security Authentication
     * 
     * @param authentication Spring Security authentication object
     * @return List<String> list of authority strings
     */
    private List<String> extractAuthorities(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    /**
     * Enum defining different types of JWT tokens
     */
    public enum TokenType {
        ACCESS("access"),
        REFRESH("refresh"),
        PASSWORD_RESET("password_reset"),
        EMAIL_VERIFICATION("email_verification");

        private final String value;

        TokenType(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }
}