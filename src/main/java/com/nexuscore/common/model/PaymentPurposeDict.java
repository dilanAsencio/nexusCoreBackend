package com.nexuscore.common.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_purpose_dict", schema = "public")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentPurposeDict {
    @Id @GeneratedValue
    private UUID id;
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = true, length = 250)
    private String description;
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Column(name = "created_at")
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
