package com.nexuscore.admission.model;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.common.model.StatusEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "admission_applications",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"tenant_id", "application_number"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "application_number", nullable = false, length = 50)
    private String applicationNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_process_id", nullable = false)
    private AdmissionProcess admissionProcess;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private UserEntity parentUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_branch_id")
    private CampusBranch campusBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_grade_id")
    private AcademicGrade academicGrade;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    @Column(name = "aspirant_first_name", nullable = false, length = 100)
    private String aspirantFirstName;

    @Column(name = "aspirant_last_name", nullable = false, length = 100)
    private String aspirantLastName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aspirant_document_type_id")
    private DocumentType aspirantDocumentType;

    @Column(name = "aspirant_document_number", nullable = false, length = 50)
    private String aspirantDocumentNumber;

    @Column(name = "aspirant_date_of_birth", nullable = false)
    private LocalDate aspirantDateOfBirth;

    @Column(name = "aspirant_gender", length = 10)
    private String aspirantGender;

    @Column(name = "parent_first_name", nullable = false, length = 100)
    private String parentFirstName;

    @Column(name = "parent_last_name", nullable = false, length = 100)
    private String parentLastName;

    @Column(name = "parent_relationship", nullable = false, length = 20)
    private String parentRelationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_document_type_id")
    private DocumentType parentDocumentType;

    @Column(name = "parent_document_number", nullable = false, length = 50)
    private String parentDocumentNumber;

    @Column(name = "parent_phone", nullable = false, length = 50)
    private String parentPhone;

    @Column(name = "parent_email", nullable = false, length = 255)
    private String parentEmail;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parent_address", columnDefinition = "jsonb")
    private Map<String, Object> parentAddress;

    @Column(name = "emergency_contact_name", length = 200)
    private String emergencyContactName;

    @Column(name = "emergency_contact_relationship", length = 50)
    private String emergencyContactRelationship;

    @Column(name = "emergency_contact_phone", length = 50)
    private String emergencyContactPhone;

    @Column(name = "special_conditions")
    private String specialConditions;

    @Column(name = "how_did_you_know", length = 200)
    private String howDidYouKnow;

    @Column(name = "observations")
    private String observations;

    /**
     * Mensaje del administrador cuando solicita información adicional.
     * Se establece cuando el estado cambia a REQUIRES_ADDITIONAL_INFO.
     */
    @Column(name = "additional_info_message")
    private String additionalInfoMessage;

    @Column(name = "completion_percentage")
    private Integer completionPercentage = 0;

    /**
     * Indica si el padre aceptó los términos y condiciones de la institución.
     * Requerido para enviar la solicitud (submit).
     */
//    @Column(name = "accepted_terms")
//    @Builder.Default
//    private Boolean acceptedTerms = false;

    /**
     * Indica si el padre autorizó el tratamiento de datos personales
     */
//    @Column(name = "accepted_data_processing")
//    @Builder.Default
//    private Boolean acceptedDataProcessing = false;

    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    @Column(name = "approved_at")
    private OffsetDateTime approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private UserEntity approvedBy;

    @Column(name = "rejected_at")
    private OffsetDateTime rejectedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by")
    private UserEntity rejectedBy;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "rejection_comments")
    private String rejectionComments;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserEntity createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserEntity updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private UserEntity deletedBy;
}
