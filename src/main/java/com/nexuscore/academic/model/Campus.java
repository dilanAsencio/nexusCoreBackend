package com.nexuscore.academic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.model.Territory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity representing a Campus (School) in the system.
 * Maps the 'campus' table in the specific tenant schema.
 */
@Entity
@Table(name = "campus", indexes = {
    @Index(name = "ux_campus_tenant_code", columnList = "tenant_id, code", unique = true),
    @Index(name = "idx_campus_tenant", columnList = "tenant_id"),
    @Index(name = "idx_campus_active", columnList = "is_active"),
    @Index(name = "idx_campus_foundation_year", columnList = "foundation_year"),
    @Index(name = "idx_campus_gender", columnList = "gender"),
    @Index(name = "idx_campus_created_at", columnList = "created_at"),
    @Index(name = "idx_campus_territory_id", columnList = "territory_id"),
    @Index(name = "idx_campus_status_id", columnList = "status_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"customFields"})
public class Campus {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    @NotNull(message = "Tenant ID is required")
    private UUID tenantId;

    @Column(name = "code", length = 50, nullable = false)
    @NotBlank(message = "Campus code is required")
    @Size(min = 2, max = 50, message = "Campus code must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Campus code must contain only uppercase letters, numbers, underscores and hyphens")
    private String code;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "Campus name is required")
    @Size(min = 2, max = 255, message = "Campus name must be between 2 and 255 characters")
    private String name;

    @Column(name = "legal_name")
    @Size(max = 255, message = "Legal name must not exceed 255 characters")
    private String legalName;

    @Column(name = "address", columnDefinition = "TEXT")
    @Size(max = 1000, message = "Address must not exceed 1000 characters")
    private String address;

    @Column(name = "territory_id")
    private UUID territoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "territory_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_campus_territory_id"))
    @JsonIgnore
    private Territory territoryEntity;

    @Column(name = "status_id", nullable = false)
    @NotNull(message = "Status ID is required")
    private UUID statusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_campus_status"))
    @JsonIgnore
    private StatusEntity status;

    @Column(name = "max_students", nullable = false)
    @NotNull(message = "Maximum students capacity is required")
    @Min(value = 1, message = "Maximum students must be at least 1")
    @Max(value = 50000, message = "Maximum students cannot exceed 50,000")
    private Integer maxStudents;

    @Column(name = "branch_count", nullable = false)
    @Min(value = 0, message = "Branch count cannot be negative")
    @Builder.Default
    private Integer branchCount = 0;

    @Column(name = "description", columnDefinition = "TEXT")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Column(name = "foundation_year")
    @Min(value = 1800, message = "Foundation year must be after 1800")
    @Max(value = 2030, message = "Foundation year cannot be in the future")
    private Integer foundationYear;

    @Column(name = "gender", length = 50)
    @Pattern(regexp = "^(mixed|male|female)$", message = "Gender must be: mixed, male, or female")
    private String gender;

    /**
     * List of languages taught at the institution.
     * Stored as a text array in PostgreSQL (TEXT[]).
     */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "languages", columnDefinition = "text[]")
    @Size(max = 10, message = "Maximum 10 languages allowed")
    @Builder.Default
    private List<String> languages = new ArrayList<>();

    @Column(name = "religion", length = 100)
    @Size(max = 100, message = "Religion must not exceed 100 characters")
    private String religion;

    @Column(name = "mission", columnDefinition = "TEXT")
    @Size(max = 2000, message = "Mission must not exceed 2000 characters")
    private String mission;

    @Column(name = "vision", columnDefinition = "TEXT")
    @Size(max = 2000, message = "Vision must not exceed 2000 characters")
    private String vision;

    @Column(name = "logo_url", length = 512)
    @Size(max = 512, message = "Logo URL must not exceed 512 characters")
    @Pattern(regexp = "^(https?://.*\\.(jpg|jpeg|png|gif|svg)|)$", message = "Logo URL must be a valid image URL or empty")
    private String logoUrl;

    /**
     * Custom fields specific to the tenant stored as JSONB.
     * Allows flexibility for each institution to add its own fields.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    private Map<String, Object> customFields;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /*
     * LIFECYCLE METHODS
     */
    @PrePersist
    void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.code != null) {
            this.code = this.code.toUpperCase();
        }
        if (this.branchCount == null) {
            this.branchCount = 0;
        }
    }

    @PreUpdate
    void preUpdate() {
        if (this.code != null) {
            this.code = this.code.toUpperCase();
        }
    }

    /*
     * BUSINESS METHODS
     */
    /**
     * Checks if the campus is active and operational
     */
    @JsonIgnore
    public boolean isOperational() {
        return isActive && maxStudents > 0;
    }

    /**
     * Checks if the campus has registered branches
     */
    @JsonIgnore
    public boolean hasBranches() {
        return branchCount != null && branchCount > 0;
    }

    /**
     * Calculates the age of the institution in years
     */
    @JsonIgnore
    public Integer getAgeInYears() {
        if (foundationYear == null) {
            return null;
        }
        return java.time.Year.now().getValue() - foundationYear;
    }

    /**
     * Checks if the institution is bilingual or multilingual
     */
    @JsonIgnore
    public boolean isMultilingual() {
        return languages != null && languages.size() > 1;
    }

    /**
     * Gets the institution type based on gender
     */
    @JsonIgnore
    public String getInstitutionType() {
        if (gender == null) {
            return "Not specified";
        }
        return switch (gender.toLowerCase()) {
            case "mixed" -> "Co-educational";
            case "male" -> "Male only";
            case "female" -> "Female only";
            default -> "Not specified";
        };
    }

    /**
     * Checks if the campus has complete basic information
     */
    @JsonIgnore
    public boolean hasCompleteBasicInfo() {
        return code != null && !code.trim().isEmpty() &&
               name != null && !name.trim().isEmpty() &&
               maxStudents != null && maxStudents > 0;
    }

    /**
     * Increments the branch count
     */
    public void incrementBranchCount() {
        this.branchCount = (this.branchCount == null ? 0 : this.branchCount) + 1;
    }

    /**
     * Decrements the branch count
     */
    public void decrementBranchCount() {
        this.branchCount = Math.max(0, (this.branchCount == null ? 0 : this.branchCount) - 1);
    }

    /*
     * EQUALS AND HASHCODE
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Campus campus = (Campus) o;
        return Objects.equals(id, campus.id) && 
               Objects.equals(tenantId, campus.tenantId) && 
               Objects.equals(code, campus.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, code);
    }

    /*
     * HELPER METHODS FOR BUILDER
     */
    /**
     * Helper method to add a language after creating the instance
     */
    public Campus withLanguage(String language) {
        if (this.languages == null) {
            this.languages = new ArrayList<>();
        }
        if (!this.languages.contains(language)) {
            this.languages.add(language);
        }
        return this;
    }

    /**
     * Helper method to set basic information
     */
    public Campus withBasicInfo(String code, String name, Integer maxStudents) {
        this.code = code != null ? code.toUpperCase() : null;
        this.name = name;
        this.maxStudents = maxStudents;
        return this;
    }
}