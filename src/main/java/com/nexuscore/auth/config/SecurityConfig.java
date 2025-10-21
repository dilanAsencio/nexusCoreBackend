package com.nexuscore.auth.config;

import com.nexuscore.common.filter.RateLimitingFilter;
import com.nexuscore.common.filter.TenantResolutionFilter;
import com.nexuscore.auth.security.JwtAuthenticationEntryPoint;
import com.nexuscore.auth.security.JwtAuthenticationFilter;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.auth.service.CustomUserDetailsService;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;
import com.nexuscore.common.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import java.util.Arrays;

/**
 * Security configuration for NexusCore Academic platform
 * 
 * This configuration establishes:
 * - Stateless JWT authentication
 * - Role and permission-based authorization
 * - CORS configuration for frontend integration
 * - Public and protected endpoints definition
 * - Authentication error handling
 * - Multi-tenant security context
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final TenantResolutionFilter tenantResolutionFilter;
    private final JwtUtil jwtUtil;
    private final TenantRepository tenantRepository;
    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * Creates JwtAuthenticationFilter bean to avoid circular dependency
     * 
     * @return JwtAuthenticationFilter configured filter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtil, userDetailsService, tenantRepository);
    }

    /**
     * Main security filter chain configuration
     * 
     * Configures the security chain with JWT authentication,
     * CORS policies, and endpoint authorization rules.
     * 
     * @param http HttpSecurity configuration object
     * @return SecurityFilterChain configured security filter chain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)

                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .addFilterBefore(rateLimitingFilter(), UsernamePasswordAuthenticationFilter.class)

                .addFilterBefore(tenantResolutionFilter, UsernamePasswordAuthenticationFilter.class)

                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint))

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(authz -> authz
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/refresh-token").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/reset-password-request").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/reset-password").permitAll()

                        .requestMatchers("/api/actuator/health").permitAll()
                        .requestMatchers("/api/actuator/info").permitAll()

                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/swagger-ui.html").permitAll()

                        .requestMatchers("/api/public/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/auth/change-password").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/auth/profile").authenticated()

                        .requestMatchers("/api/parent/**").authenticated() //.hasAnyAuthority("PARENT", "ROLE_PARENT")

                        .requestMatchers("/api/admin/**").hasAnyAuthority("ADMIN", "SUPER_ADMIN")

                        .anyRequest().authenticated())

                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(CustomJwtAuthenticationConverter.create())))

                .authenticationProvider(authenticationProvider());

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));

        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS512)
                .build();

        jwtDecoder.setJwtValidator(token -> OAuth2TokenValidatorResult.success());
        return jwtDecoder;
    }
    /**
     * Authentication provider configuration
     * 
     * Configures the DAO authentication provider with our custom
     * UserDetailsService and password encoder.
     * 
     * @return AuthenticationProvider configured authentication provider
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication manager bean
     * 
     * Provides the authentication manager for manual authentication
     * operations, particularly useful for login operations.
     * 
     * @param config AuthenticationConfiguration object
     * @return AuthenticationManager the authentication manager
     * @throws Exception if configuration fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Password encoder bean
     * 
     * Uses BCrypt with strength 12 for secure password hashing.
     * BCrypt is preferred for its adaptive nature and resistance to timing attacks.
     * 
     * @return PasswordEncoder BCrypt password encoder with strength 12
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Rate limiting filter bean
     * 
     * Configures rate limiting to 100 requests per minute per IP,
     * excluding health checks and Swagger documentation endpoints.
     * 
     * @return RateLimitingFilter configured rate limiting filter
     */
    @Bean
    public RateLimitingFilter rateLimitingFilter() {
        return new RateLimitingFilter(
                100,
                60,
                new String[] {
                        "/api/actuator/health",
                        "/v3/api-docs",
                        "/v3/api-docs/*",
                        "/swagger-ui/*",
                        "/swagger-ui.html"
                });
    }

    /**
     * Rate limiting filter registration bean
     * 
     * Ensures the rate limiting filter runs first in the filter chain
     * by setting it to highest precedence.
     * 
     * @param filter the rate limiting filter to register
     * @return FilterRegistrationBean configured registration bean
     */
    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilterRegistration(RateLimitingFilter filter) {
        FilterRegistrationBean<RateLimitingFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return reg;
    }

    /**
     * CORS configuration source
     * 
     * Configures Cross-Origin Resource Sharing (CORS) policies
     * to allow frontend applications to interact with the API.
     * 
     * @return CorsConfigurationSource CORS configuration
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        CorsConfiguration publicCors = new CorsConfiguration();
        publicCors.setAllowedOriginPatterns(Arrays.asList("*"));
        publicCors.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
        publicCors.setAllowedHeaders(Arrays.asList("*"));
        publicCors.setExposedHeaders(Arrays.asList("X-Total-Count"));
        publicCors.setAllowCredentials(false);
        publicCors.setMaxAge(3600L);
        source.registerCorsConfiguration("/api/public/**", publicCors);

        CorsConfiguration privateCors = new CorsConfiguration();
        privateCors.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:*",
                "http://*.ts.net:3000",
                "http://144.91.124.50:3000",
                "https://*.nexuscore.com",
                "https://*.nexuscore.local"));
        privateCors.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
        privateCors.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Tenant-ID",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers",
                "*"));
        privateCors.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Total-Count",
                "X-Tenant-ID",
                "Access-Control-Allow-Origin",
                "Access-Control-Allow-Credentials"));
        privateCors.setAllowCredentials(true);
        privateCors.setMaxAge(3600L);
        source.registerCorsConfiguration("/api/**", privateCors);
        source.registerCorsConfiguration("/**", privateCors);

        return source;
    }
}