package com.nexuscore.common.security;

import java.util.UUID;

public interface TenantAwarePrincipal {
  UUID getTenantId();
  default String getSubdomain() { return null; }
  default String getSchemaName() { return null; }
}
