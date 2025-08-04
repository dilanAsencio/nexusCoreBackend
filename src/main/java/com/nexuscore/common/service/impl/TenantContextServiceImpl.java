package com.nexuscore.common.service.impl;

import com.nexuscore.common.service.TenantContextService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of the tenant context service using ThreadLocal.
 * Ensures thread isolation for concurrent requests.
 */
@Slf4j
@Service
public class TenantContextServiceImpl implements TenantContextService {


    @Override
    public UUID getCurrentTenantId() {
        UUID id = com.nexuscore.common.util.TenantContext.getTenantId();
        if (id == null) {
            log.error("No tenant found in current context");
            throw new IllegalStateException("No tenant in context. Ensure tenant filter is properly configured.");
        }
        return id;
    }

    @Override
    public void setCurrentTenantId(UUID tenantId) {
        if (tenantId == null) throw new IllegalArgumentException("Tenant ID cannot be null");
        com.nexuscore.common.util.TenantContext.setTenantId(tenantId);
    }

    @Override
    public void clear() {
        com.nexuscore.common.util.TenantContext.clear();
    }

    @Override
    public boolean hasTenantInContext() {
        return com.nexuscore.common.util.TenantContext.isSet();
    }

    @Override
    public UUID getCurrentTenantIdOptional() {
        return com.nexuscore.common.util.TenantContext.getTenantId();
    }
}