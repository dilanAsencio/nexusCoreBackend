package com.nexuscore.admission.model;

import com.nexuscore.academic.model.AcademicGrade;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "admission_process_grades",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_proc_grade", columnNames = {"admission_process_id", "academic_grade_id"})
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProcessGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admission_process_id", nullable = false)
    private AdmissionProcess admissionProcess;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_grade_id", nullable = false)
    private AcademicGrade academicGrade;

    @Column(name = "created_at", columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
