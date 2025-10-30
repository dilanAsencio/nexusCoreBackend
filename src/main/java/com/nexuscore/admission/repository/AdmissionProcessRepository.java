package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcess;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionProcessRepository extends JpaRepository<AdmissionProcess, UUID>, AdmissionProcessRepositoryCustom {

    @Query(
            value = """
                SELECT
                ap.id AS admission_process_id,
                ap.name,
                ap.description,
                s.name AS status,
                ap.academic_year,
                ap.start_date,
                ap.end_date,
                ap.requires_interview,
                ap.requires_evaluation,
                ap.max_applications,
                ap.created_at,
                ap.updated_at,
                cb.campus_id,
                COALESCE(
                  jsonb_agg(DISTINCT jsonb_build_object('campusBranchId', cb.id, 'campusBranchName', cb.name))
                  FILTER (WHERE cb.id IS NOT NULL),
                  CAST('[]' AS jsonb)
                ) AS campuses_branches,
                COALESCE(
                  jsonb_agg(DISTINCT jsonb_build_object('gradeId', ag.id, 'name', ag.name,'academicLevel', ag.name))
                  FILTER (WHERE ag.id IS NOT NULL),
                  CAST('[]' AS jsonb)
                ) AS grades,
                COALESCE(
                  jsonb_agg(DISTINCT jsonb_build_object(
                    'documentTypeId', dt.id,
                    'name', apd.name,
                    'code', dt.code,
                    'description', dt.description,
                    'isRequired', apd.is_required,
                    'allowedFormats', apd.allowed_formats,
                    'maxSizeMB', apd.max_size_mb
                  )) FILTER (WHERE dt.id IS NOT NULL),
                  CAST('[]' AS jsonb)
                ) AS required_documents,
                jsonb_build_object(
                  'totalApplications', COALESCE(app_stats.total_applications, 0),
                  'byStatus', COALESCE(app_stats.by_status, CAST('{}' AS jsonb)),
                  'byCampus', COALESCE(app_stats.by_campus, CAST('{}' AS jsonb)),
                  'byGrade', COALESCE(app_stats.by_grade, CAST('{}' AS jsonb))
                ) AS statistics
                FROM tenant_democolegio.admission_processes ap
                LEFT JOIN public.status s ON s.id = ap.status_id
                LEFT JOIN admission_process_campus_branches apcb ON apcb.admission_process_id = ap.id
                LEFT JOIN campus_branch cb ON cb.id = apcb.campus_branch_id
                LEFT JOIN admission_process_grades apg ON apg.admission_process_id = ap.id
                LEFT JOIN academic_grade ag ON ag.id = apg.academic_grade_id
                LEFT JOIN admission_process_documents apd ON apd.admission_process_id = ap.id
                LEFT JOIN document_type dt ON dt.id = apd.document_type_id
                LEFT JOIN LATERAL (
                  SELECT
                    COUNT(aa.id) AS total_applications,
                    (
                      SELECT jsonb_object_agg(t_status.status_code, t_status.cnt)
                      FROM (
                        SELECT s2.code AS status_code, COUNT(*) AS cnt
                        FROM admission_applications aa2
                        LEFT JOIN public.status s2 ON s2.id = aa2.status_id
                        WHERE aa2.admission_process_id = ap.id
                        GROUP BY s2.code
                      ) AS t_status
                    ) AS by_status,
                    (
                      SELECT jsonb_object_agg(t_campus_branch.campus_branch_name, t_campus_branch.cnt)
                      FROM (
                        SELECT cb2.name AS campus_branch_name, COUNT(*) AS cnt
                        FROM admission_applications aa3
                        LEFT JOIN campus_branch cb2 ON cb2.id = aa3.campus_branch_id
                        WHERE aa3.admission_process_id = ap.id
                        GROUP BY cb2.name
                      ) AS t_campus_branch
                    ) AS by_campus,
                    (
                      SELECT jsonb_object_agg(t_grade.grade_name, t_grade.cnt)
                      FROM (
                        SELECT ag2.name AS grade_name, COUNT(*) AS cnt
                        FROM admission_applications aa4
                        LEFT JOIN academic_grade ag2 ON ag2.id = aa4.academic_grade_id
                        WHERE aa4.admission_process_id = ap.id
                        GROUP BY ag2.name
                      ) AS t_grade
                    ) AS by_grade
                  FROM admission_applications aa
                  WHERE aa.admission_process_id = ap.id
                  LIMIT 1
                ) app_stats ON TRUE
                WHERE ap.id = :admissionProcessId
                  AND ap.tenant_id = :tenantId
                GROUP BY ap.id, ap.name, ap.description, s.name,\s
                         ap.academic_year, ap.start_date, ap.end_date,\s
                         ap.requires_interview, ap.requires_evaluation,\s
                         ap.max_applications, ap.created_at, ap.updated_at,\s
                         app_stats.total_applications, app_stats.by_status,\s
                         app_stats.by_campus, app_stats.by_grade, cb.campus_id;
        """,
            nativeQuery = true
    )
    Map<String, Object> findAdmissionProcessDetail(
            @Param("tenantId") UUID tenantId,
            @Param("admissionProcessId") UUID admissionProcessId
    );

    Optional<AdmissionProcess> findByIdAndTenantId(UUID id, UUID tenantId);

    /**
     * Finds all active admission processes for a specific tenant and date range.
     * Used for parent view to get available processes.
     *
     * @param tenantId UUID of the tenant
     * @param currentDate Current date for filtering active processes
     * @return List of active admission processes
     */
    @Query("""
        SELECT ap FROM AdmissionProcess ap
        WHERE ap.tenantId = :tenantId
        AND ap.isActive = true
        AND ap.startDate <= :currentDate
        AND ap.endDate >= :currentDate
        ORDER BY ap.startDate DESC
    """)
    java.util.List<AdmissionProcess> findActiveProcessesByTenantAndDate(
        @Param("tenantId") UUID tenantId,
        @Param("currentDate") LocalDate currentDate
    );

    /**
     * Finds active admission processes for a specific campus branch.
     * 
     * @param campusBranchId ID of the campus branch
     * @param tenantId ID of the tenant
     * @return List of active admission processes for the campus branch
     */
    @Query("SELECT DISTINCT ap FROM AdmissionProcess ap " +
           "WHERE ap.campusBranch.id = :campusBranchId " +
           "AND ap.tenantId = :tenantId " +
           "AND ap.status.code = 'ACTIVE' " +
           "AND ap.isActive = true " +
           "AND ap.startDate <= CURRENT_DATE " +
           "AND ap.endDate >= CURRENT_DATE " +
           "ORDER BY ap.createdAt DESC")
    java.util.List<AdmissionProcess> findActiveProcessesByCampus(
            @Param("campusBranchId") UUID campusBranchId,
            @Param("tenantId") UUID tenantId);
}