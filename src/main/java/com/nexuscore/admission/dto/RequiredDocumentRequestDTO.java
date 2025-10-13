package com.nexuscore.admission.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequiredDocumentRequestDTO {
    private String name;
    private String documentType;
    private String description;
    private boolean isRequired;
    private List<String> allowedFormats;
    private Integer maxSizeMB;
}
