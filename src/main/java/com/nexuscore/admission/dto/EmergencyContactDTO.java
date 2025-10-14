package com.nexuscore.admission.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmergencyContactDTO {
    private String fullName;
    private String relationship;
    private String phone;
}
