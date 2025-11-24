package com.nexuscore.academic.model;

import com.nexuscore.auth.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entity representing a certification level dictionary entry.
 * Maps the 'certification_level_dict' table in the public schema.
 * 
 * This entity defines the certification levels available for each program type
 * (e.g., PYP, MYP, DP for IB; IGCSE, A_LEVEL for Cambridge; etc.)
 * 
 * @author Stephano Hernandez
 * @version 1.0
 * @since 2025-01-22
 */
@Entity
@Table(name = "certification_level_dict", schema = "public", indexes = {
    @Index(name = "idx_certification_level_code", columnList = "code"),
    @Index(name = "idx_certification_level_program_type", columnList = "program_type_id"),
    @Index(name = "idx_certification_level_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificationLevelDict {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "program_type_id", nullable = false)
    private UUID programTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_type_id", insertable = false, updatable = false, 
                foreignKey = @ForeignKey(name = "fk_certification_level_program_type"))
    private ProgramTypeDict programType;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", foreignKey = @ForeignKey(name = "fk_certification_level_created_by"))
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", foreignKey = @ForeignKey(name = "fk_certification_level_updated_by"))
    private UserEntity updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by", foreignKey = @ForeignKey(name = "fk_certification_level_deleted_by"))
    private UserEntity deletedBy;
}

