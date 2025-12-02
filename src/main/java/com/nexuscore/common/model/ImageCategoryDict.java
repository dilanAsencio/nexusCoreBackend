package com.nexuscore.common.model;

import com.nexuscore.auth.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entity representing an image category dictionary entry.
 * Maps the 'image_category_dict' table in the public schema.
 * 
 * This entity defines the categories of images available
 * (PROFILE, GALLERY, NEWS, BANNER, etc.)
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Entity
@Table(name = "image_category_dict", schema = "public", indexes = {
    @Index(name = "idx_image_category_code", columnList = "code"),
    @Index(name = "idx_image_category_active", columnList = "is_active"),
    @Index(name = "idx_image_category_status_id", columnList = "status_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageCategoryDict {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "status_id", nullable = false)
    private UUID statusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_image_category_status"))
    private StatusEntity status;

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
    @JoinColumn(name = "created_by", foreignKey = @ForeignKey(name = "fk_image_category_created_by"))
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", foreignKey = @ForeignKey(name = "fk_image_category_updated_by"))
    private UserEntity updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by", foreignKey = @ForeignKey(name = "fk_image_category_deleted_by"))
    private UserEntity deletedBy;
}

