package com.nexuscore.publiccontent.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis configuration for caching public content.
 * 
 * This configuration sets up Redis caching with appropriate TTL values
 * for different types of public content to optimize performance.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Configuration
@EnableCaching
public class RedisConfig {

    /**
     * Configures Redis cache manager with different TTL values for different cache types.
     * 
     * @param connectionFactory Redis connection factory
     * @return Configured cache manager
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Default cache configuration
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(15)) // Default 15 minutes
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        // Cache-specific configurations
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Published news - 15 minutes (changes frequently)
        cacheConfigurations.put("published-news", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        
        // Featured news - 1 hour (changes less frequently)
        cacheConfigurations.put("featured-news", defaultConfig.entryTtl(Duration.ofHours(1)));
        
        // Recent news - 5 minutes (changes very frequently)
        cacheConfigurations.put("recent-news", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        // Popular news - 30 minutes (changes moderately)
        cacheConfigurations.put("popular-news", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Tags and authors - 1 hour (change rarely)
        cacheConfigurations.put("news-tags", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigurations.put("news-authors", defaultConfig.entryTtl(Duration.ofHours(1)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}
