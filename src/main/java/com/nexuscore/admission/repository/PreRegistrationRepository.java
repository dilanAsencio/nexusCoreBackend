package com.nexuscore.admission.repository;

import com.nexuscore.admission.dto.PreRegistrationStatsDTO;
import com.nexuscore.admission.dto.SearchCriteriaDTO;
import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.common.model.StatusEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PreRegistrationRepository extends JpaRepository<PreRegistration, UUID>, JpaSpecificationExecutor<PreRegistration> {

    // Listado filtrando por campus, estado y rango de fechas
    @Query("""
        SELECT p FROM PreRegistration p
        WHERE (:status IS NULL OR p.status = :status)
          AND (:campusId IS NULL OR p.campus.id = :campusId)
          AND (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
          AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
          AND p.deletedAt IS NULL
    """)
    Page<PreRegistration> findFiltered(
            @Param("status") StatusEntity status,
            @Param("campusId") UUID campusId,
            @Param("dateFrom") OffsetDateTime dateFrom,
            @Param("dateTo") OffsetDateTime dateTo,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM PreRegistration p
        WHERE (:name IS NULL OR LOWER(p.parent.fullName) LIKE LOWER(CONCAT('%', :name, '%')))
          AND (:document IS NULL OR p.parent.documentNumber = :document)
          AND (:email IS NULL OR LOWER(p.parent.email) LIKE LOWER(CONCAT('%', :email, '%')))
          AND (:phone IS NULL OR p.parent.phone LIKE CONCAT('%', :phone, '%'))
          AND p.deletedAt IS NULL
    """)
    List<PreRegistration> searchByCriteria(
            @Param("name") String name,
            @Param("document") String document,
            @Param("email") String email,
            @Param("phone") String phone
    );

    // Búsqueda avanzada
    @Query("SELECT p FROM PreRegistration p " +
            "WHERE (:#{#criteria.name} IS NULL OR LOWER(p.parent.firstName) LIKE LOWER(CONCAT('%', :#{#criteria.name}, '%'))) " +
            "AND (:#{#criteria.document} IS NULL OR p.parent.documentNumber = :#{#criteria.document}) " +
            "AND (:#{#criteria.email} IS NULL OR p.parent.email = :#{#criteria.email}) " +
            "AND (:#{#criteria.phone} IS NULL OR p.parent.phone = :#{#criteria.phone}) " +
            "AND (:#{#criteria.campusId} IS NULL OR p.campus.id = :#{#criteria.campusId})")
    List<PreRegistration> search(@Param("criteria") SearchCriteriaDTO criteria);

    @Query("""
        SELECT p.status.code AS statusCode, COUNT(p) AS count
        FROM PreRegistration p
        WHERE (:campusId IS NULL OR p.campus.id = :campusId)
          AND (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
          AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
          AND p.deletedAt IS NULL
        GROUP BY p.status.code
    """)
    List<StatusCountProjection> countByStatus(
            @Param("campusId") UUID campusId,
            @Param("dateFrom") OffsetDateTime dateFrom,
            @Param("dateTo") OffsetDateTime dateTo
    );

    @Query(value = """
        SELECT s.code AS statusCode, COUNT(p.id) AS count
        FROM pre_registration p
        JOIN status s ON s.id = p.status_id
        WHERE (:campusId::uuid IS NULL OR p.campus_id = :campusId)
          AND (:dateFrom::timestamptz IS NULL OR p.created_at >= :dateFrom)
          AND (:dateTo::timestamptz IS NULL OR p.created_at <= :dateTo)
          AND p.deleted_at IS NULL
        GROUP BY s.code
    """, nativeQuery = true)
    List<StatusCountProjection> countByStatusNative(
            @Param("campusId") UUID campusId,
            @Param("dateFrom") OffsetDateTime dateFrom,
            @Param("dateTo") OffsetDateTime dateTo
    );
}