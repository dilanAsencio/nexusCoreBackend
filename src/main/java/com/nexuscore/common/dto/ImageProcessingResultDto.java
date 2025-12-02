package com.nexuscore.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for image processing result.
 * Contains information about a processed image version.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageProcessingResultDto {

    private UUID versionId;
    private String versionCode;
    private String filePath;
    private String fileUrl;
    private Integer width;
    private Integer height;
    private Long fileSize;
    private String mimeType;
}

