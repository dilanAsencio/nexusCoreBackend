package com.nexuscore.admission.model;

import com.nexuscore.common.model.StatusEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pre_registration_status_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreRegistrationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pre_registration_id", nullable = false)
    private PreRegistration preRegistration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_status_id")
    private StatusEntity previousStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_status_id")
    private StatusEntity newStatus;

    @Column(name = "changed_by")
    private UUID changedBy;

    private String reason;

    @Column(name = "changed_at")
    private OffsetDateTime changedAt;
}

