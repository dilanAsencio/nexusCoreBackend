package com.nexuscore.admission.dto;

import lombok.*;

import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessDTO {
    private UUID admissionProcessId;
    private String name;
    private Integer academicYear;
}
