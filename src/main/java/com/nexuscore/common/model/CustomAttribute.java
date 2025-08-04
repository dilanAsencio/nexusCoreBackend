package com.nexuscore.common.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Represents the template for a custom attribute
 * (custom_attribute table) for a given entity and tenant.
 */
@Entity
@Table(
    name = "custom_attribute",
    indexes = {
      @Index(name = "idx_custom_attr_entity_tenant", columnList = "entity_type, tenant_id"),
      @Index(name = "idx_custom_attr_active", columnList = "is_active")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomAttribute {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "tenant_id", nullable = false, columnDefinition = "uuid")
    private UUID tenantId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType;

    @Column(name = "is_required", nullable = false)
    @Builder.Default
    private boolean required = false;

    @Column(name = "is_searchable", nullable = false)
    @Builder.Default
    private boolean searchable = false;

    @Column(name = "is_sensitive", nullable = false)
    @Builder.Default
    private boolean sensitive = false;

    @Column(name = "default_value")
    private String defaultValue;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> validationRules = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "options", columnDefinition = "jsonb")
    @Builder.Default
    private List<Object> options = List.of();

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "help_text")
    private String helpText;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
