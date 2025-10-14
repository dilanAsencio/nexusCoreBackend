package com.nexuscore.admission.dto;

import lombok.*;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ParentDetailDTO {
    private String firstName;
    private String lastName;
    private String relationship;
    private String documentType;
    private String documentNumber;
    private String phone;
    private String email;
    private String address;
}
