package com.nexuscore.common.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
 * Redis cache configuration for public API caching.
 * <p>
 * Configures Redis-based caching with different TTL strategies for various
 * public content types. Provides optimized cache keys and serialization
 * for better performance and cache hit rates.
 * </p>
 *
 * <ul>
 * <li>Tenant search and discovery caching</li>
 * <li>News articles and featured content caching</li>
 * <li>Testimonials and system info caching</li>
 * <li>Custom key generation for complex criteria</li>
 * </ul>
 * 
 * @author NexusCore Development Team
 * @version 1.1
 * @since 2025-01-01
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configure custom ObjectMapper for Redis serialization.
     * <p>
     * This ObjectMapper is optimized for caching with proper handling
     * of Java 8 date/time types and polymorphic types.
     * </p>
     * <p>
     * NOTE: This is a private method (not a @Bean) to prevent Spring from
     * registering it globally and affecting HTTP message converters.
     * It's used exclusively for Redis cache serialization.
     * </p>
     *
     * @return configured ObjectMapper
     */
    private ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        mapper.registerModule(new JavaTimeModule());

        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);

        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);

        return mapper;
    }

    /**
     * Configure Redis cache manager with custom TTL strategies.
     *
     * @param connectionFactory Redis connection factory
     * @return configured cache manager
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        var keySerializer = new StringRedisSerializer();
        var valueSerializer = new GenericJackson2JsonRedisSerializer(redisObjectMapper());

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(keySerializer))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer))
                .prefixCacheNameWith("nc::");

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();

        cacheConfigs.put("public-tenants", defaultConfig.entryTtl(Duration.ofSeconds(60)));
        cacheConfigs.put("public-tenants-featured", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-tenants-random", defaultConfig.entryTtl(Duration.ofMinutes(2)));
        cacheConfigs.put("public-suggestions", defaultConfig.entryTtl(Duration.ofSeconds(60)));
        cacheConfigs.put("public-tenant-detail", defaultConfig.entryTtl(Duration.ofMinutes(5)));

        cacheConfigs.put("tenants-with-branches", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("tenants-with-campuses", defaultConfig.entryTtl(Duration.ofMinutes(5)));

        cacheConfigs.put("tenant-branches", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigs.put("tenant-branch-by-id", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigs.put("tenant-campus-branches", defaultConfig.entryTtl(Duration.ofMinutes(10)));

        cacheConfigs.put("campus-grades", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigs.put("campus-academic-structure", defaultConfig.entryTtl(Duration.ofMinutes(10)));

        cacheConfigs.put("public-news", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-news-featured", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-news-by-slug", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigs.put("public-news-recent", defaultConfig.entryTtl(Duration.ofMinutes(3)));
        cacheConfigs.put("public-news-popular", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("news-tags", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigs.put("news-authors", defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigs.put("public-testimonials", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-testimonials-featured", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-testimonials-by-tenant", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigs.put("public-testimonials-recent", defaultConfig.entryTtl(Duration.ofMinutes(3)));

        cacheConfigs.put("public-system-info", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigs.put("public-analytics-stats", defaultConfig.entryTtl(Duration.ofMinutes(1)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .transactionAware()
                .build();
    }

    /**
     * Custom key generator for public API caching.
     * <p>
     * Generates stable cache keys for complex objects like TenantSearchCriteria
     * and Pageable parameters. Ensures consistent cache hits across requests
     * with equivalent parameters.
     * </p>
     *
     * @return configured key generator
     */
    @Bean
    public org.springframework.cache.interceptor.KeyGenerator publicApiKeyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder(method.getName()).append('|');

            for (Object p : params) {
                if (p == null) {
                    sb.append("null|");
                    continue;
                }

                if (p instanceof org.springframework.data.domain.Pageable pageable) {
                    sb.append("p=").append(pageable.getPageNumber())
                            .append(",s=").append(pageable.getPageSize())
                            .append(",sort=").append(pageable.getSort()).append('|');
                    continue;
                }

                if (p.getClass().getName().endsWith("TenantSearchCriteria")) {
                    try {
                        var criteriaClass = p.getClass();
                        var query = (String) criteriaClass.getMethod("normalizedQuery").invoke(p);
                        var city = (String) criteriaClass.getMethod("normalizedCity").invoke(p);
                        var department = (String) criteriaClass.getMethod("normalizedDepartment").invoke(p);
                        var subdomain = (String) criteriaClass.getMethod("normalizedSubdomain").invoke(p);
                        var active = (Boolean) criteriaClass.getMethod("activeOrDefault").invoke(p);
                        var publicVisible = (Boolean) criteriaClass.getMethod("publicVisibleOrDefault").invoke(p);
                        var page = (Integer) criteriaClass.getMethod("getPage").invoke(p);
                        var size = (Integer) criteriaClass.getMethod("getSize").invoke(p);
                        var sortBy = (String) criteriaClass.getMethod("getSortBy").invoke(p);
                        var sortDir = (String) criteriaClass.getMethod("getSortDir").invoke(p);

                        sb.append("q=").append(query).append('|')
                                .append("city=").append(city).append('|')
                                .append("dep=").append(department).append('|')
                                .append("sub=").append(subdomain).append('|')
                                .append("act=").append(active).append('|')
                                .append("pub=").append(publicVisible).append('|')
                                .append("page=").append(page).append('|')
                                .append("size=").append(size).append('|')
                                .append("sortBy=").append(sortBy).append('|')
                                .append("sortDir=").append(sortDir).append('|');
                    } catch (Exception e) {
                        sb.append("criteria=").append(p.toString()).append('|');
                    }
                    continue;
                }

                if (p instanceof java.util.UUID uuid) {
                    sb.append("uuid=").append(uuid.toString()).append('|');
                    continue;
                }

                if (p instanceof String str) {
                    sb.append("str=").append(str).append('|');
                    continue;
                }

                if (p instanceof Integer integer) {
                    sb.append("int=").append(integer).append('|');
                    continue;
                }

                if (p instanceof Boolean bool) {
                    sb.append("bool=").append(bool).append('|');
                    continue;
                }

                sb.append(p.toString()).append('|');
            }

            sb.append("v=2");
            return sb.toString();
        };
    }

    /**
     * Get cache statistics for monitoring.
     * <p>
     * This method can be used to retrieve cache statistics
     * for monitoring and debugging purposes.
     * </p>
     *
     * @param cacheManager cache manager instance
     * @return map of cache names to their statistics
     */
    public Map<String, Object> getCacheStatistics(CacheManager cacheManager) {
        Map<String, Object> stats = new HashMap<>();

        cacheManager.getCacheNames().forEach(cacheName -> {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                Map<String, Object> cacheStats = new HashMap<>();
                cacheStats.put("name", cacheName);
                cacheStats.put("nativeCache", cache.getNativeCache().getClass().getSimpleName());
                stats.put(cacheName, cacheStats);
            }
        });

        return stats;
    }
}