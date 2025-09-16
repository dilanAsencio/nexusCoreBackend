package com.nexuscore.publiccontent.config;

import com.nexuscore.publiccontent.interceptor.RateLimitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration for public API endpoints.
 * 
 * This configuration sets up CORS, rate limiting, and other web-related
 * configurations specifically for public API endpoints.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Configuration
@RequiredArgsConstructor
public class PublicApiWebConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;

    /**
     * Configures CORS for public API endpoints.
     * Allows access from any origin for public content.
     * 
     * @param registry CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/public/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }

    /**
     * Registers interceptors for public API endpoints.
     * Applies rate limiting to all public endpoints.
     * 
     * @param registry Interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/public/**")
                .excludePathPatterns(
                        "/api/public/health",  // Health check endpoint
                        "/api/public/docs/**", // API documentation
                        "/api/public/swagger-ui/**" // Swagger UI
                );
    }
}
