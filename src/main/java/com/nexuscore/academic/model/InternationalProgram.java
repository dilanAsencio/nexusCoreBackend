package com.nexuscore.academic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nexuscore.auth.model.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing an international program offered by a campus.
 * Maps the 'international_programs' table in the tenant schema.
 * 
 * This entity stores information about international programs (IB, Cambridge, AP, etc.)
 * that a campus offers, including visibility settings for public landing pages.
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Entity
@Table(name = "international_programs", indexes = {
    @Index(name = "idx_international_program_tenant", columnList = "tenant_id"),
    @Index(name = "idx_international_program_campus", columnList = "campus_id"),
    @Index(name = "idx_international_program_program_type", columnList = "program_type_id"),
    @Index(name = "idx_international_program_certification_level", columnList = "certification_level_id"),
    @Index(name = "idx_international_program_visible_public", columnList = "is_visible_public"),
    @Index(name = "idx_international_program_active", columnList = "is_active"),
    @Index(name = "idx_international_program_display_order", columnList = "campus_id, display_order")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"programType", "certificationLevel"})
public class InternationalProgram {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    @NotNull(message = "Tenant ID is required")
    private UUID tenantId;

    @Column(name = "campus_id")
    private UUID campusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false,
                foreignKey = @ForeignKey(name = "fk_international_program_campus"))
    private Campus campus;

    @Column(name = "program_type_id", nullable = false)
    @NotNull(message = "Program type ID is required")
    private UUID programTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_type_id", insertable = false, updatable = false,
                foreignKey = @ForeignKey(name = "fk_international_program_program_type"))
    private ProgramTypeDict programType;

    @Column(name = "program_name", nullable = false, length = 255)
    @NotBlank(message = "Program name is required")
    @Size(min = 2, max = 255, message = "Program name must be between 2 and 255 characters")
    private String programName;

    @Column(name = "description", columnDefinition = "TEXT")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @Column(name = "certification_level_id", nullable = false)
    @NotNull(message = "Certification level ID is required")
    private UUID certificationLevelId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certification_level_id", insertable = false, updatable = false,
                foreignKey = @ForeignKey(name = "fk_international_program_certification_level"))
    private CertificationLevelDict certificationLevel;

    @Column(name = "accreditation_number", length = 100)
    @Size(max = 100, message = "Accreditation number must not exceed 100 characters")
    private String accreditationNumber;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "is_visible_public", nullable = false)
    @Builder.Default
    private Boolean isVisiblePublic = false;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    @Min(value = 0, message = "Display order must be non-negative")
    private Integer displayOrder = 0;

    @Column(name = "logo_url", length = 512)
    @Size(max = 512, message = "Logo URL must not exceed 512 characters")
    @Pattern(regexp = "^(https?://.*|)$", message = "Logo URL must be a valid HTTP/HTTPS URL or empty")
    private String logoUrl;

    @Column(name = "website_url", length = 512)
    @Size(max = 512, message = "Website URL must not exceed 512 characters")
    @Pattern(regexp = "^(https?://.*|)$", message = "Website URL must be a valid HTTP/HTTPS URL or empty")
    private String websiteUrl;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", insertable = false, updatable = false,
                foreignKey = @ForeignKey(name = "fk_international_program_created_by"))
    private UserEntity createdByUser;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", insertable = false, updatable = false,
                foreignKey = @ForeignKey(name = "fk_international_program_updated_by"))
    private UserEntity updatedByUser;

    @Column(name = "deleted_by")
    private UUID deletedBy;

    /**
     * Checks if the program is visible and active for public display
     */
    @JsonIgnore
    public boolean isPubliclyVisible() {
        return Boolean.TRUE.equals(isVisiblePublic) && Boolean.TRUE.equals(isActive);
    }

    /**
     * Validates that all required fields are present if program is publicly visible
     */
    public boolean isValidForPublicDisplay() {
        if (!isPubliclyVisible()) {
            return true; // Not required if not publicly visible
        }
        return programName != null && !programName.trim().isEmpty()
                && description != null && !description.trim().isEmpty()
                && programTypeId != null
                && certificationLevelId != null;
    }
}

