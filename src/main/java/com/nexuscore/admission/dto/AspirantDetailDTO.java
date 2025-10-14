package com.nexuscore.admission.dto;

import lombok.*;
import java.util.Date;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AspirantDetailDTO {
    private String firstName;
    private String lastName;
    private String documentType;
    private String documentNumber;
    private Date dateOfBirth;
    private Integer age;
    private String gender;
}
