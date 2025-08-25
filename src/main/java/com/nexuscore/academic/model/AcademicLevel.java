package com.nexuscore.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Academic Level entity for NexusCore Academic platform
 * 
 * Represents educational levels within a campus branch (e.g., Preescolar, Primaria, Secundaria)
 * Each level contains multiple grades and is specific to a campus branch within a tenant.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "academic_level",
       indexes = {
           @Index(name = "idx_academic_level_tenant_branch_code", 
                  columnList = "tenant_id, campus_branch_id, code", unique = true),
           @Index(name = "idx_academic_level_tenant", columnList = "tenant_id"),
           @Index(name = "idx_academic_level_branch", columnList = "campus_branch_id"),
           @Index(name = "idx_academic_level_active", columnList = "is_active"),
           @Index(name = "idx_academic_level_periodo_academico", columnList = "periodo_academico")
       })
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicLevel {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "tenant_id", nullable = false, columnDefinition = "uuid")
    private UUID tenantId;

    @Column(name = "campus_branch_id", nullable = false, columnDefinition = "uuid")
    private UUID campusBranchId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "level_order", nullable = false)
    private Integer levelOrder;

    @Column(name = "periodo_academico", length = 100)
    private String periodoAcademico;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "active";

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", columnDefinition = "uuid")
    private UUID createdBy;

    @Column(name = "updated_by", columnDefinition = "uuid")
    private UUID updatedBy;

    /**
     * Custom fields specific to the tenant stored as JSONB.
     * Allows flexibility for each institution to add its own fields.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = new HashMap<>();

    /**
     * Validates that the academic level has required fields
     * 
     * @return true if the level is valid
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               code != null && !code.trim().isEmpty() &&
               levelOrder != null && levelOrder > 0 &&
               tenantId != null && campusBranchId != null;
    }

    /**
     * Gets a display name for the academic level
     * 
     * @return Formatted display name
     */
    public String getDisplayName() {
        return String.format("%s (%s)", name, code);
    }
}
