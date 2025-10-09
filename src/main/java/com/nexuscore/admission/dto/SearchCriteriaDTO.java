package com.nexuscore.admission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Schema(description = "DTO para criterios de búsqueda avanzada")
public class SearchCriteriaDTO {
    private String name;
    private String document;
    private String email;
    private String phone;
    private UUID campusId;
}