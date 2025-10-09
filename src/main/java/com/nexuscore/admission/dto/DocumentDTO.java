package com.nexuscore.admission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DocumentDTO {
    private String name;
    private String url;
    private Boolean verified;
}