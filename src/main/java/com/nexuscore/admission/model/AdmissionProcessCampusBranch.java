package com.nexuscore.admission.model;

import com.nexuscore.academic.model.CampusBranch;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "admission_process_campus_branches",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_process_campus_branch", columnNames = {"admission_process_id"})
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProcessCampusBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admission_process_id", nullable = false)
    private AdmissionProcess admissionProcess;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campus_branch_id", nullable = false)
    private CampusBranch campusBranch;

    @Builder.Default
    @Column(name = "created_at", columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    private OffsetDateTime createdAt = OffsetDateTime.now();
}

