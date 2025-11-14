package com.nexuscore.payment.repository;

import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.payment.model.AdmissionCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionChargeRepository extends JpaRepository<AdmissionCharge, UUID>, JpaSpecificationExecutor<AdmissionCharge> {

    /**
     * Busca un cargo por ID y carga todas las relaciones necesarias
     * para el DTO de respuesta (evita N+1).
     */
    @Query("SELECT ac FROM AdmissionCharge ac " +
            "JOIN FETCH ac.status " +
            "JOIN FETCH ac.admissionApplication aa " +
            "LEFT JOIN FETCH aa.parentUser p " +
            "JOIN FETCH ac.paymentConceptAmount pca " +
            "LEFT JOIN FETCH pca.grade g " +
            "LEFT JOIN FETCH pca.campus c " +
            "LEFT JOIN FETCH pca.campusBranch cb " +
            "JOIN FETCH pca.paymentConcept pc " +
            "LEFT JOIN FETCH pc.paymentPurpose pp " +
            "WHERE ac.id = :id")
    Optional<AdmissionCharge> findByIdWithDetails(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE AdmissionCharge ac SET " +
            "ac.status = :status, " +
            "ac.updatedAt = :now, " +
            "ac.updatedBy = :user, " +
            "ac.payment = NULL " +
            "WHERE ac.id = :chargeId")
    void approveCharge(
            @Param("chargeId") UUID chargeId,
            @Param("status") StatusEntity status,
            @Param("user") UserEntity user,
            @Param("now") OffsetDateTime now
    );

    /**
     * (NUEVO) Busca el cargo de admisión (AdmissionCharge) más reciente
     * para un estudiante (PersonEntity ID) y un tenant específicos.
     * Carga todas las relaciones anidadas necesarias para el DTO de detalle.
     */
    @Query("SELECT ac FROM AdmissionCharge ac " +
            "JOIN FETCH ac.status " +
            "JOIN FETCH ac.student s " +
            "JOIN FETCH ac.admissionApplication aa " +
            "LEFT JOIN FETCH aa.parentUser p " +
            "JOIN FETCH ac.paymentConceptAmount pca " +
            "LEFT JOIN FETCH pca.grade g " +
            "LEFT JOIN FETCH pca.campus c " +
            "LEFT JOIN FETCH pca.campusBranch cb " +
            "WHERE s.id = :studentId AND ac.tenantId = :tenantId " +
            "ORDER BY ac.createdAt DESC")
    Optional<AdmissionCharge> findLatestChargeForStudent(
            @Param("studentId") UUID studentId,
            @Param("tenantId") UUID tenantId
    );

    @Modifying
    @Query(value = "INSERT INTO admission_charges " +
            "(tenant_id, admission_application_id, payment_concept_amount_id, " +
            "student_id, status_id, created_at, created_by, payment_id) " +
            "VALUES " +
            "(:tenantId, :appId, :pcaId, :studentId, :statusId, :now, :userId, NULL)",
            nativeQuery = true)
    void createAdmissionCharge(
            @Param("tenantId") UUID tenantId,
            @Param("appId") UUID appId,
            @Param("pcaId") UUID pcaId,
            @Param("studentId") UUID studentId,
            @Param("statusId") UUID statusId,
            @Param("now") OffsetDateTime now,
            @Param("userId") UUID userId
    );
}