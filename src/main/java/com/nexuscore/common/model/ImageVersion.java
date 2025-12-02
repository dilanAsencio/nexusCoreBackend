package com.nexuscore.common.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entity representing a version of an image.
 * Maps the 'image_versions' table in the tenant schema.
 * 
 * This entity stores information about each processed version
 * of an image (original, optimized, thumbnail, webp, etc.)
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Entity
@Table(name = "image_versions", indexes = {
    @Index(name = "idx_image_versions_image", columnList = "image_id"),
    @Index(name = "idx_image_versions_version", columnList = "version_id"),
    @Index(name = "idx_image_versions_image_version", columnList = "image_id, version_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_image_version_image_version", columnNames = {"image_id", "version_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageVersion {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "image_id", nullable = false)
    private UUID imageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_image_version_image"))
    private Image image;

    @Column(name = "version_id", nullable = false)
    private UUID versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_image_version_version_dict"))
    private ImageVersionDict version;

    @Column(name = "file_path", nullable = false, length = 512)
    private String filePath;

    @Column(name = "file_url", nullable = false, length = 512)
    private String fileUrl;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();
}

