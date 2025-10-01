package com.nexuscore.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantValidationService {

    private final JdbcTemplate jdbcTemplate;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String REDIS_TENANT_CACHE = "tenant_validity:";
    public boolean isValidTenant(String schemaName) {
        if (schemaName == null || schemaName.isBlank()) {
            return false;
        }

        String cacheKey = REDIS_TENANT_CACHE + schemaName;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return Boolean.parseBoolean(cached);
        }

        try {
            Boolean isActive = jdbcTemplate.queryForObject(
                    "SELECT is_active FROM public.tenants WHERE schema_name = ?",
                    Boolean.class,
                    schemaName
            );

            boolean valid = isActive != null && isActive;

            // Cache result for 10 minutes
            redisTemplate.opsForValue().set(cacheKey, String.valueOf(valid), 6, TimeUnit.HOURS);

            log.debug("Tenant {} validation result: {}", schemaName, valid);
            return valid;

        } catch (EmptyResultDataAccessException e) {
            log.warn("Tenant {} not found in public.tenants", schemaName);
            redisTemplate.opsForValue().set(cacheKey, "false", 6, TimeUnit.HOURS);
            return false;
        } catch (Exception e) {
            log.error("Error validating tenant {}", schemaName, e);
            return false;
        }
    }
}

