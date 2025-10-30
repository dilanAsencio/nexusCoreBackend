package com.nexuscore.payment.model;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.common.model.PaymentPurposeDict;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "payment_concepts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConcept {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @Column(name = "tenant_id", nullable = false, length = 200)
    private UUID tenant;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "payment_from", nullable = false)
    private LocalDate paymentFrom;

    @Column(name = "payment_until", nullable = false)
    private LocalDate paymentUntil;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purpose_id", nullable = false)
    private PaymentPurposeDict paymentPurpose;

    @OneToMany(mappedBy = "paymentConcept", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaymentConceptAmount> amounts;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserEntity updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private UserEntity deletedBy;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;
}