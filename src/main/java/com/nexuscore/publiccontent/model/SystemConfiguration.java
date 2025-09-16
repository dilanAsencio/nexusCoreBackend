package com.nexuscore.publiccontent.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Entity representing a System Configuration in the public content system.
 * Maps the 'system_configurations' table in the public schema.
 * 
 * This entity is used for system-wide configuration values that can be
 * either public (accessible via API) or private (internal use only).
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "system_configurations", schema = "public",
    indexes = {
        @Index(name = "idx_config_key", columnList = "config_key", unique = true),
        @Index(name = "idx_config_public", columnList = "is_public"),
        @Index(name = "idx_config_public_active", columnList = "is_public, is_active"),
        @Index(name = "idx_config_type", columnList = "config_type"),
        @Index(name = "idx_config_active", columnList = "is_active")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class SystemConfiguration {

    /**
     * Enum for supported configuration types
     */
    public enum ConfigType {
        STRING("string"),
        INTEGER("integer"),
        BOOLEAN("boolean"),
        DECIMAL("decimal"),
        JSON("json"),
        URL("url"),
        EMAIL("email"),
        PHONE("phone"),
        COLOR("color"),
        DATE("date"),
        ARRAY("array");
        
        private final String value;
        
        ConfigType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static ConfigType fromValue(String value) {
            for (ConfigType type : ConfigType.values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            return STRING; // Valor por defecto
        }
    }

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @NotBlank(message = "Configuration key is required")
    @Size(max = 100, message = "Configuration key must not exceed 100 characters")
    @Pattern(regexp = "^[a-z0-9._-]+$", 
             message = "Config key must contain only lowercase letters, numbers, dots, underscores and hyphens")
    @Column(name = "config_key", nullable = false, length = 100, unique = true)
    private String configKey;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;  // Puede ser null para flags booleanos

    @NotBlank(message = "Configuration type is required")
    @Size(max = 50, message = "Configuration type must not exceed 50 characters")
    @Column(name = "config_type", nullable = false, length = 50)
    @Builder.Default
    private String configType = ConfigType.STRING.getValue();

    @Column(name = "is_public", nullable = false)
    @Builder.Default
    private Boolean isPublic = false;  // Por defecto privado

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /*
     * LIFECYCLE METHODS
     */
    @PrePersist
    @PreUpdate
    private void validateConfigValue() {
        // Validar el valor según el tipo
        if (this.configValue != null && !this.configValue.trim().isEmpty()) {
            validateValueForType(this.configValue.trim(), ConfigType.fromValue(this.configType));
        }
        
        // Normalizar config_key
        if (this.configKey != null) {
            this.configKey = this.configKey.toLowerCase().trim();
        }
    }

    private void validateValueForType(String value, ConfigType type) {
        try {
            switch (type) {
                case INTEGER:
                    Integer.parseInt(value);
                    break;
                case BOOLEAN:
                    // Aceptar: true/false, 1/0, yes/no, on/off
                    if (!isValidBooleanString(value)) {
                        throw new IllegalArgumentException("Invalid boolean value: " + value);
                    }
                    break;
                case DECIMAL:
                    Double.parseDouble(value);
                    break;
                case JSON:
                    new ObjectMapper().readTree(value);  // Validar JSON válido
                    break;
                case URL:
                    if (!value.matches("^https?://.*") && !value.startsWith("/")) {
                        throw new IllegalArgumentException("Invalid URL format: " + value);
                    }
                    break;
                case EMAIL:
                    if (!value.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$")) {
                        throw new IllegalArgumentException("Invalid email format: " + value);
                    }
                    break;
                case COLOR:
                    if (!value.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
                        throw new IllegalArgumentException("Invalid color format (use #RRGGBB): " + value);
                    }
                    break;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid value for type " + type + ": " + value, e);
        }
    }

    private boolean isValidBooleanString(String value) {
        String lower = value.toLowerCase();
        return Arrays.asList("true", "false", "1", "0", "yes", "no", "on", "off").contains(lower);
    }

    /*
     * TYPED ACCESS METHODS
     */
    
    /**
     * Obtener valor como String (método base)
     */
    public String getStringValue() {
        return this.configValue;
    }

    /**
     * Obtener valor como String con valor por defecto
     */
    public String getStringValue(String defaultValue) {
        return (this.configValue != null && !this.configValue.trim().isEmpty()) 
               ? this.configValue : defaultValue;
    }

    /**
     * Obtener valor como Integer
     */
    public Integer getIntegerValue() {
        if (this.configValue == null || this.configValue.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(this.configValue.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config value is not a valid integer: " + this.configValue);
        }
    }

    public Integer getIntegerValue(Integer defaultValue) {
        try {
            Integer value = getIntegerValue();
            return value != null ? value : defaultValue;
        } catch (IllegalStateException e) {
            return defaultValue;
        }
    }

    /**
     * Obtener valor como Boolean
     */
    public Boolean getBooleanValue() {
        if (this.configValue == null || this.configValue.trim().isEmpty()) {
            return null;
        }
        
        String lower = this.configValue.trim().toLowerCase();
        return Arrays.asList("true", "1", "yes", "on").contains(lower);
    }

    public Boolean getBooleanValue(Boolean defaultValue) {
        Boolean value = getBooleanValue();
        return value != null ? value : defaultValue;
    }

    /**
     * Obtener valor como Double
     */
    public Double getDoubleValue() {
        if (this.configValue == null || this.configValue.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(this.configValue.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config value is not a valid decimal: " + this.configValue);
        }
    }

    public Double getDoubleValue(Double defaultValue) {
        try {
            Double value = getDoubleValue();
            return value != null ? value : defaultValue;
        } catch (IllegalStateException e) {
            return defaultValue;
        }
    }

    /*
     * COMPLEX VALUE METHODS
     */
    
    /**
     * Obtener valor como JSON Object
     */
    public Map<String, Object> getJsonValue() {
        if (this.configValue == null || this.configValue.trim().isEmpty()) {
            return new HashMap<>();
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(this.configValue, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Config value is not valid JSON: " + this.configValue, e);
        }
    }

    /**
     * Obtener valor como Array de Strings
     */
    public List<String> getArrayValue() {
        if (this.configValue == null || this.configValue.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(this.configValue, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            // Fallback: separar por comas
            return Arrays.asList(this.configValue.split(","))
                    .stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
    }

    /**
     * Establecer valor desde objeto complejo
     */
    public void setJsonValue(Object value) {
        if (value == null) {
            this.configValue = null;
            return;
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.configValue = mapper.writeValueAsString(value);
            this.configType = ConfigType.JSON.getValue();
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot serialize value to JSON", e);
        }
    }

    /**
     * Establecer valor desde Array
     */
    public void setArrayValue(List<String> values) {
        if (values == null || values.isEmpty()) {
            this.configValue = null;
            return;
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.configValue = mapper.writeValueAsString(values);
            this.configType = ConfigType.ARRAY.getValue();
        } catch (JsonProcessingException e) {
            // Fallback: unir con comas
            this.configValue = String.join(",", values);
            this.configType = ConfigType.ARRAY.getValue();
        }
    }

    /*
     * UTILITY AND STATE METHODS
     */
    
    /**
     * Verificar si está visible públicamente
     */
    public boolean isPubliclyVisible() {
        return Boolean.TRUE.equals(this.isPublic) && 
               Boolean.TRUE.equals(this.isActive);
    }

    /**
     * Obtener tipo como enum
     */
    public ConfigType getConfigTypeEnum() {
        return ConfigType.fromValue(this.configType);
    }

    /**
     * Verificar si tiene valor
     */
    public boolean hasValue() {
        return this.configValue != null && !this.configValue.trim().isEmpty();
    }

    /**
     * Verificar si es de cierto tipo
     */
    public boolean isOfType(ConfigType type) {
        return type.getValue().equals(this.configType);
    }

    /**
     * Clonar configuración (para duplicar o crear variantes)
     */
    public SystemConfiguration clone() {
        return SystemConfiguration.builder()
                .configKey(this.configKey + "_copy")  // Evitar conflicto de clave única
                .configValue(this.configValue)
                .configType(this.configType)
                .isPublic(this.isPublic)
                .description(this.description)
                .isActive(this.isActive)
                .build();
    }

    /**
     * Limpiar valor (establecer a null/vacío)
     */
    public void clearValue() {
        this.configValue = null;
    }

    /**
     * Establecer valor con tipo automático
     */
    public void setValue(Object value) {
        if (value == null) {
            this.configValue = null;
            return;
        }
        
        if (value instanceof String) {
            this.configValue = (String) value;
            this.configType = ConfigType.STRING.getValue();
        } else if (value instanceof Integer) {
            this.configValue = value.toString();
            this.configType = ConfigType.INTEGER.getValue();
        } else if (value instanceof Boolean) {
            this.configValue = value.toString();
            this.configType = ConfigType.BOOLEAN.getValue();
        } else if (value instanceof Double || value instanceof Float) {
            this.configValue = value.toString();
            this.configType = ConfigType.DECIMAL.getValue();
        } else {
            // Para objetos complejos, serializar como JSON
            setJsonValue(value);
        }
    }

    /*
     * TO STRING AND REPRESENTATION
     */
    
    @Override
    public String toString() {
        return "SystemConfiguration{" +
                "id=" + id +
                ", configKey='" + configKey + '\'' +
                ", configType='" + configType + '\'' +
                ", isPublic=" + isPublic +
                ", isActive=" + isActive +
                ", hasValue=" + hasValue() +
                '}';
    }

    /**
     * Representación completa (para debugging)
     */
    public String toFullString() {
        return "SystemConfiguration{" +
                "id=" + id +
                ", configKey='" + configKey + '\'' +
                ", configValue='" + 
                    (configValue != null ? (configValue.length() > 50 ? 
                        configValue.substring(0, 50) + "..." : configValue) : "null") + '\'' +
                ", configType='" + configType + '\'' +
                ", isPublic=" + isPublic +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}
