package com.nexuscore.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class FileStorageResultDTO {
    private String filePath;
    private String fileUrl;
    private Long size;
    private String mimeType;
}
