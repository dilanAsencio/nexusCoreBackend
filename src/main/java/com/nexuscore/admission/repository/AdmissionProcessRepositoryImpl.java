package com.nexuscore.admission.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class AdmissionProcessRepositoryImpl implements AdmissionProcessRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Object[]> findAllWithStats(UUID tenantId, String statusId, Integer academicYear, String createdAfter, Pageable pageable) {
        StringBuilder sql = new StringBuilder("""
            SELECT
                ap.id AS admission_process_id,
                ap.name,
                s.name AS status,
                ap.academic_year,
                ap.start_date,
                ap.end_date,
                ap.created_at,
                COALESCE(app_counts.total_applications, 0) AS applications_count,
                COALESCE(app_counts.pending, 0) AS pending,
                COALESCE(app_counts.under_review, 0) AS under_review,
                COALESCE(app_counts.approved, 0) AS approved,
                COALESCE(app_counts.rejected, 0) AS rejected,
                COALESCE(app_counts.in_progress, 0) AS in_progress
            FROM admission_processes ap
            JOIN public.status s ON s.id = ap.status_id
            LEFT JOIN LATERAL (
                SELECT
                    COUNT(aa.id) AS total_applications,
                    COUNT(aa.id) FILTER (WHERE ast.code = 'PENDING') AS pending,
                    COUNT(aa.id) FILTER (WHERE ast.code = 'UNDER_REVIEW') AS under_review,
                    COUNT(aa.id) FILTER (WHERE ast.code = 'APPROVED') AS approved,
                    COUNT(aa.id) FILTER (WHERE ast.code = 'REJECTED') AS rejected,
                    COUNT(aa.id) FILTER (WHERE ast.code = 'IN_PROGRESS') AS in_progress
                FROM admission_applications aa
                JOIN public.status ast ON ast.id = aa.status_id
                WHERE aa.admission_process_id = ap.id
            ) AS app_counts ON TRUE
            WHERE ap.tenant_id = :tenantId
        """);

        if (statusId != null) sql.append(" AND ap.status_id = :statusId");
        if (academicYear != null) sql.append(" AND ap.academic_year = :academicYear");
        if (createdAfter != null) sql.append(" AND ap.created_at >= :createdAfter");

        sql.append(" ORDER BY ap.created_at DESC LIMIT :limit OFFSET :offset");

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("tenantId", tenantId);
        if (statusId != null) query.setParameter("statusId", statusId);
        if (academicYear != null) query.setParameter("academicYear", academicYear);
        if (createdAfter != null) query.setParameter("createdAfter", createdAfter);
        query.setParameter("limit", pageable.getPageSize());
        query.setParameter("offset", pageable.getOffset());

        List<Object[]> results = query.getResultList();

        Query countQuery = entityManager.createNativeQuery("SELECT COUNT(*) FROM admission_processes ap WHERE ap.tenant_id = :tenantId");
        countQuery.setParameter("tenantId", tenantId);
        Long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PageImpl<>(results, pageable, total);
    }
}
