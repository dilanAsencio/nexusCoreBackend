package com.nexuscore.common.service.impl;

import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.model.CustomAttribute;
import com.nexuscore.common.repository.CustomAttributeRepository;
import com.nexuscore.common.service.CustomAttributeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Implementation of the custom attribute service.
 * Manages validation and configuration of dynamic fields per tenant.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomAttributeServiceImpl implements CustomAttributeService {

    private final CustomAttributeRepository customAttributeRepository;
    
    private final boolean strictCustomFieldValidation = false;

    @Override
    @Cacheable(cacheNames = "customAttributes", key = "#entityType + ':' + #tenantId")
    public List<Map<String, Object>> getCustomAttributesForEntity(String entityType, UUID tenantId) {
        log.debug("Loading custom attributes for entity: {} and tenant: {}", entityType, tenantId);

        List<CustomAttribute> attributes = customAttributeRepository
                .findByEntityTypeAndTenantIdAndActiveOrderByDisplayOrder(entityType, tenantId, true);

        return attributes.stream()
                .map(this::mapAttributeToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void validateCustomFields(String entityType, Map<String, Object> customFields, UUID tenantId) {
        if (customFields == null || customFields.isEmpty()) {
            log.debug("No custom fields to validate for entity: {}", entityType);
            return;
        }

        log.debug("Validating {} custom fields for entity: {} and tenant: {}",
                customFields.size(), entityType, tenantId);

        List<CustomAttribute> validAttributes = customAttributeRepository
                .findByEntityTypeAndTenantIdAndActive(entityType, tenantId, true);

        if (!strictCustomFieldValidation || validAttributes.isEmpty()) {
            log.debug("Allowing all custom fields for entity: {} (generic mode)", entityType);
            return;
        }

        Map<String, CustomAttribute> attributeMap = validAttributes.stream()
                .collect(Collectors.toMap(CustomAttribute::getName, attr -> attr));

        for (Map.Entry<String, Object> entry : customFields.entrySet()) {
            String fieldName = entry.getKey();
            Object fieldValue = entry.getValue();

            CustomAttribute attribute = attributeMap.get(fieldName);
            if (attribute == null) {
                throw new BusinessException(
                        "Custom field '" + fieldName + "' is not defined for entity type '" + entityType + "'");
            }

            validateFieldValue(attribute, fieldValue);
        }

        validateRequiredFields(attributeMap, customFields);

        log.debug("Custom fields validation completed successfully");
    }

    @Override
    @Cacheable(cacheNames = "customAttribute", key = "#entityType + ':' + #attributeName + ':' + #tenantId")
    public Map<String, Object> getCustomAttribute(String entityType, String attributeName, UUID tenantId) {
        Optional<CustomAttribute> attribute = customAttributeRepository
                .findByEntityTypeAndNameAndTenantIdAndActive(entityType, attributeName, tenantId, true);

        return attribute.map(this::mapAttributeToDto).orElse(null);
    }

    @Override
    public boolean hasCustomAttribute(String entityType, String attributeName, UUID tenantId) {
        return customAttributeRepository
                .existsByEntityTypeAndNameAndTenantIdAndActive(entityType, attributeName, tenantId, true);
    }


    private void validateFieldValue(CustomAttribute attribute, Object value) {
        String fieldName = attribute.getName();

        if (attribute.isRequired() && isEmptyValue(value)) {
            throw new BusinessException("Field '" + fieldName + "' is required but was not provided");
        }

        if (isEmptyValue(value)) {
            return;
        }

        validateDataType(attribute, value);

        validateBusinessRules(attribute, value);
    }

    private void validateDataType(CustomAttribute attribute, Object value) {
        String fieldName = attribute.getName();
        String dataType = attribute.getDataType().toLowerCase();

        try {
            switch (dataType) {
                case "text", "varchar" -> validateStringValue(value);
                case "number", "integer" -> validateNumberValue(value);
                case "decimal", "numeric" -> validateDecimalValue(value);
                case "boolean" -> validateBooleanValue(value);
                case "date" -> validateDateValue(value);
                case "datetime", "timestamp" -> validateDateTimeValue(value);
                case "select", "enum" -> validateSelectValue(attribute, value);
                case "email" -> validateEmailValue(value);
                case "url" -> validateUrlValue(value);
                default -> log.warn("Unknown data type '{}' for field '{}'", dataType, fieldName);
            }
        } catch (Exception e) {
            throw new BusinessException("Invalid value for field '" + fieldName + "': " + e.getMessage());
        }
    }

    private void validateBusinessRules(CustomAttribute attribute, Object value) {
        Map<String, Object> validationRules = attribute.getValidationRules();
        if (validationRules == null || validationRules.isEmpty()) {
            return;
        }

        String fieldName = attribute.getName();

        if (value instanceof String stringValue) {
            validateStringLength(fieldName, stringValue, validationRules);
            validateStringPattern(fieldName, stringValue, validationRules);
        }

        if (value instanceof Number numberValue) {
            validateNumberRange(fieldName, numberValue, validationRules);
        }

        validateAllowedValues(fieldName, value, validationRules);
    }

    private void validateRequiredFields(Map<String, CustomAttribute> attributeMap, Map<String, Object> customFields) {
        List<String> missingFields = attributeMap.values().stream()
                .filter(CustomAttribute::isRequired)
                .map(CustomAttribute::getName)
                .filter(name -> !customFields.containsKey(name) || isEmptyValue(customFields.get(name)))
                .collect(Collectors.toList());

        if (!missingFields.isEmpty()) {
            throw new BusinessException("Required custom fields are missing: " + String.join(", ", missingFields));
        }
    }


    private void validateStringValue(Object value) {
        if (!(value instanceof String)) {
            throw new IllegalArgumentException("Expected string value");
        }
    }

    private void validateNumberValue(Object value) {
        if (!(value instanceof Number)) {
            if (value instanceof String) {
                try {
                    Long.parseLong((String) value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Expected integer value");
                }
            } else {
                throw new IllegalArgumentException("Expected number value");
            }
        }
    }

    private void validateDecimalValue(Object value) {
        if (!(value instanceof Number)) {
            if (value instanceof String) {
                try {
                    new BigDecimal((String) value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Expected decimal value");
                }
            } else {
                throw new IllegalArgumentException("Expected decimal value");
            }
        }
    }

    private void validateBooleanValue(Object value) {
        if (!(value instanceof Boolean)) {
            if (value instanceof String stringValue) {
                if (!"true".equalsIgnoreCase(stringValue) && !"false".equalsIgnoreCase(stringValue)) {
                    throw new IllegalArgumentException("Expected boolean value (true/false)");
                }
            } else {
                throw new IllegalArgumentException("Expected boolean value");
            }
        }
    }

    private void validateDateValue(Object value) {
        if (value instanceof String) {
            try {
                LocalDate.parse((String) value);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Expected date in ISO format (YYYY-MM-DD)");
            }
        } else {
            throw new IllegalArgumentException("Expected date string");
        }
    }

    private void validateDateTimeValue(Object value) {
        if (value instanceof String) {
            try {
                LocalDateTime.parse((String) value);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Expected datetime in ISO format");
            }
        } else {
            throw new IllegalArgumentException("Expected datetime string");
        }
    }

    private void validateSelectValue(CustomAttribute attribute, Object value) {
        List<String> options = extractOptionsFromAttribute(attribute);
        if (options != null && !options.isEmpty()) {
            String stringValue = value.toString();
            if (!options.contains(stringValue)) {
                throw new IllegalArgumentException("Value must be one of: " + String.join(", ", options));
            }
        }
    }

    private void validateEmailValue(Object value) {
        if (!(value instanceof String stringValue)) {
            throw new IllegalArgumentException("Expected string value for email");
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.matches(emailRegex, stringValue)) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    private void validateUrlValue(Object value) {
        if (!(value instanceof String stringValue)) {
            throw new IllegalArgumentException("Expected string value for URL");
        }

        String urlRegex = "^https?://[A-Za-z0-9.-]+\\.[A-Za-z]{2,}.*$";
        if (!Pattern.matches(urlRegex, stringValue)) {
            throw new IllegalArgumentException("Invalid URL format");
        }
    }


    private void validateStringLength(String fieldName, String value, Map<String, Object> rules) {
        if (rules.containsKey("minLength")) {
            int minLength = ((Number) rules.get("minLength")).intValue();
            if (value.length() < minLength) {
                throw new IllegalArgumentException("Minimum length is " + minLength + " characters");
            }
        }

        if (rules.containsKey("maxLength")) {
            int maxLength = ((Number) rules.get("maxLength")).intValue();
            if (value.length() > maxLength) {
                throw new IllegalArgumentException("Maximum length is " + maxLength + " characters");
            }
        }
    }

    private void validateStringPattern(String fieldName, String value, Map<String, Object> rules) {
        if (rules.containsKey("pattern")) {
            String pattern = (String) rules.get("pattern");
            if (!Pattern.matches(pattern, value)) {
                throw new IllegalArgumentException("Value does not match required pattern");
            }
        }
    }

    private void validateNumberRange(String fieldName, Number value, Map<String, Object> rules) {
        double numValue = value.doubleValue();

        if (rules.containsKey("min")) {
            double min = ((Number) rules.get("min")).doubleValue();
            if (numValue < min) {
                throw new IllegalArgumentException("Minimum value is " + min);
            }
        }

        if (rules.containsKey("max")) {
            double max = ((Number) rules.get("max")).doubleValue();
            if (numValue > max) {
                throw new IllegalArgumentException("Maximum value is " + max);
            }
        }
    }

    private void validateAllowedValues(String fieldName, Object value, Map<String, Object> rules) {
        if (rules.containsKey("allowedValues")) {
            @SuppressWarnings("unchecked")
            List<Object> allowedValues = (List<Object>) rules.get("allowedValues");
            if (!allowedValues.contains(value)) {
                throw new IllegalArgumentException("Value must be one of: " + allowedValues);
            }
        }
    }


    private boolean isEmptyValue(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String stringValue) {
            return !StringUtils.hasText(stringValue);
        }
        return false;
    }

    private Map<String, Object> mapAttributeToDto(CustomAttribute attribute) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("name", attribute.getName());
        dto.put("description", attribute.getDescription());
        dto.put("dataType", attribute.getDataType());
        dto.put("isRequired", attribute.isRequired());
        dto.put("isSearchable", attribute.isSearchable());
        dto.put("isSensitive", attribute.isSensitive());
        dto.put("defaultValue", attribute.getDefaultValue());
        dto.put("validationRules", attribute.getValidationRules());
        dto.put("options", extractOptionsFromAttribute(attribute));
        dto.put("category", attribute.getCategory());
        dto.put("helpText", attribute.getHelpText());
        dto.put("displayOrder", attribute.getDisplayOrder());
        return dto;
    }

    private List<String> extractOptionsFromAttribute(CustomAttribute attribute) {
        if (attribute.getOptions() == null) {
            return Collections.emptyList();
        }
        return attribute.getOptions().stream()
                .map(Object::toString)
                .collect(Collectors.toList());
    }

}