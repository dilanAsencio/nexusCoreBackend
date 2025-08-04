package com.nexuscore.common.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing custom attributes per tenant.
 * Allows validation and exposure of meta-fields configured for different entities.
 */
public interface CustomAttributeService {
    /**
     * Returns the list of custom attributes that the current tenant
     * has defined for the indicated entity.
     *
     * @param entityType Type of entity (campus, campus_branch, person, etc.)
     * @param tenantId Tenant UUID
     * @return List of maps with attribute information (name, label, type, validations, etc.)
     */
    List<Map<String, Object>> getCustomAttributesForEntity(String entityType, UUID tenantId);

    /**
     * Validates that the customFields map contains only valid keys and that they meet
     * the types and rules defined for this entityType/tenant.
     *
     * @param entityType Type of entity
     * @param customFields Map of custom fields to validate
     * @param tenantId Tenant UUID
     * @throws com.nexuscore.common.exception.BusinessException in case of validation error
     */
    void validateCustomFields(String entityType, Map<String, Object> customFields, UUID tenantId);

    /**
     * Gets a specific custom attribute by name and entity.
     *
     * @param entityType Type of entity
     * @param attributeName Attribute name
     * @param tenantId Tenant UUID
     * @return Map with attribute information or null if it does not exist
     */
    Map<String, Object> getCustomAttribute(String entityType, String attributeName, UUID tenantId);

    /**
     * Checks if a custom attribute exists for the given entity and tenant.
     *
     * @param entityType Type of entity
     * @param attributeName Attribute name
     * @param tenantId Tenant UUID
     * @return true if it exists, false otherwise
     */
    boolean hasCustomAttribute(String entityType, String attributeName, UUID tenantId);
}