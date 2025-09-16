package com.nexuscore.publiccontent.config;

import org.springframework.context.annotation.Configuration;

/**
 * Rate limiting configuration for public APIs.
 * 
 * This configuration sets up rate limiting to prevent abuse of public endpoints
 * while allowing legitimate usage. Different limits are applied based on the
 * type of endpoint and expected usage patterns.
 * 
 * Note: Rate limiting is implemented using a simple in-memory approach
 * for this initial implementation. In production, consider using Redis-based
 * rate limiting for distributed systems.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Configuration
public class RateLimitConfig {

    // Rate limiting constants
    public static final int PUBLIC_API_LIMIT = 100; // requests per minute
    public static final int SEARCH_API_LIMIT = 50;  // requests per minute
    public static final int ARTICLE_VIEW_LIMIT = 200; // requests per minute
    public static final int BURST_LIMIT = 20; // requests per 10 seconds
    
    public static final long WINDOW_SIZE_MINUTES = 60; // 1 minute
    public static final long BURST_WINDOW_SECONDS = 10; // 10 seconds
}
