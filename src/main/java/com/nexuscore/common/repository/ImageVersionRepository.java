package com.nexuscore.common.repository;

import com.nexuscore.common.model.ImageVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ImageVersion entity.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Repository
public interface ImageVersionRepository extends JpaRepository<ImageVersion, UUID> {

    /**
     * Finds all versions for an image
     */
    List<ImageVersion> findByImageId(UUID imageId);

    /**
     * Finds a specific version of an image
     */
    Optional<ImageVersion> findByImageIdAndVersionId(UUID imageId, UUID versionId);

    /**
     * Finds a version by image ID and version code
     */
    @Query("SELECT iv FROM ImageVersion iv JOIN iv.version v WHERE iv.imageId = :imageId " +
           "AND v.code = :versionCode")
    Optional<ImageVersion> findByImageIdAndVersionCode(@Param("imageId") UUID imageId, 
                                                        @Param("versionCode") String versionCode);

    /**
     * Finds all versions for multiple images
     */
    @Query("SELECT iv FROM ImageVersion iv WHERE iv.imageId IN :imageIds")
    List<ImageVersion> findByImageIdIn(@Param("imageIds") List<UUID> imageIds);

    /**
     * Deletes all versions for an image
     */
    void deleteByImageId(UUID imageId);
}

