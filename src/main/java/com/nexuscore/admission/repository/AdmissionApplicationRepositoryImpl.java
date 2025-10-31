package com.nexuscore.admission.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexuscore.admission.dto.*;
import com.nexuscore.common.util.constants.StatusConstants;
import jakarta.persistence.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Repository
public class AdmissionApplicationRepositoryImpl implements AdmissionApplicationRepositoryCustom {

    private static final Logger log = LoggerFactory.getLogger(AdmissionApplicationRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Page<AdmissionApplicationResponseDTO> findAllFiltered(
            UUID tenantId,
            UUID processId,
            String status,
            UUID campusBranchId,
            UUID gradeId,
            String createdAtFrom,
            String createdAtTo,
            String search,
            Pageable pageable
    ) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                a.id AS application_id,
                a.application_number,
                ps.name AS status,
                ap.name AS process_name,
                json_build_object(
                    'fullName', a.aspirant_first_name || ' ' || a.aspirant_last_name,
                    'documentNumber', a.aspirant_document_number,
                    'age', DATE_PART('year', AGE(a.aspirant_date_of_birth))
                ) AS aspirant,
                json_build_object(
                    'fullName', a.parent_first_name || ' ' || a.parent_last_name,
                    'email', a.parent_email,
                    'phone', a.parent_phone
                ) AS parent,
                json_build_object(
                    'campusId', cb.campus_id,
                    'name', c.name
                ) AS campus,
                json_build_object(
                    'campusBranchId', a.campus_branch_id,
                    'name', cb.name
                ) AS campusBranch,
                json_build_object(
                    'gradeId', a.academic_grade_id,
                    'name', g.name
                ) AS grade,
                a.completion_percentage,
                COALESCE((SELECT COUNT(*) FROM admission_documents d WHERE d.application_id = a.id), 0) AS documents_uploaded,
                COALESCE((SELECT COUNT(*) FROM admission_process_documents pd WHERE pd.admission_process_id = a.admission_process_id), 0) AS documents_required,
                a.created_at,
                COALESCE((SELECT MAX(ch.changed_at) FROM admission_status_history ch WHERE ch.application_id = a.id), a.created_at) AS last_activity
            FROM admission_applications a
            JOIN admission_processes ap ON ap.id = a.admission_process_id
            LEFT JOIN public.status ps ON ps.id = a.status_id
            LEFT JOIN campus_branch cb ON cb.id = a.campus_branch_id
            LEFT JOIN campus c ON c.id = cb.campus_id
            LEFT JOIN academic_grade g ON g.id = a.academic_grade_id
            WHERE a.tenant_id = :tenantId
        """);

        if (processId != null) sql.append(" AND a.admission_process_id = :processId");
        if (status != null) sql.append(" AND ps.name = :status");
        if (campusBranchId != null) sql.append(" AND a.campus_branch_id = :campusBranchId");
        if (gradeId != null) sql.append(" AND a.academic_grade_id = :gradeId");
        if (createdAtFrom != null) sql.append(" AND a.created_at >= CAST(:createdAtFrom AS TIMESTAMPTZ)");
        if (createdAtTo != null) sql.append(" AND a.created_at <= CAST(:createdAtTo AS TIMESTAMPTZ)");
        if (search != null && !search.isEmpty())
            sql.append(" AND LOWER(a.aspirant_first_name || ' ' || a.aspirant_last_name) LIKE LOWER(CONCAT('%', :search, '%'))");

        sql.append(" ORDER BY a.created_at DESC");

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("tenantId", tenantId);
        if (processId != null) query.setParameter("processId", processId);
        if (status != null) query.setParameter("status", status);
        if (campusBranchId != null) query.setParameter("campusBranchId", campusBranchId);
        if (gradeId != null) query.setParameter("gradeId", gradeId);
        if (createdAtFrom != null) query.setParameter("createdAtFrom", createdAtFrom);
        if (createdAtTo != null) query.setParameter("createdAtTo", createdAtTo);
        if (search != null && !search.isEmpty()) query.setParameter("search", search);

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<Object[]> rows = query.getResultList();
        List<AdmissionApplicationResponseDTO> result = new ArrayList<>();

        for (Object[] r : rows) {
            try {
                result.add(AdmissionApplicationResponseDTO.builder()
                        .applicationId(String.valueOf(r[0]))
                        .applicationNumber((String) r[1])
                        .status((String) r[2])
                        .processName((String) r[3])
                        .aspirant(parseJson(r[4], AspirantDTO.class))
                        .parent(parseJson(r[5], ParentDTO.class))
                        .campus(parseJson(r[6], CampusDTO.class))
                        .campusBranch(parseJson(r[7], AdmissionApplicationResponseDTO.CampusBranchDTO.class))
                        .grade(parseJson(r[8], GradeDTO.class))
                        .completionPercentage(r[9] != null ? ((Number) r[9]).intValue() : 0)
                        .documentsUploaded(r[10] != null ? ((Number) r[10]).intValue() : 0)
                        .documentsRequired(r[11] != null ? ((Number) r[11]).intValue() : 0)
                        .createdAt(convertToOffsetDateTime(r[12]))
                        .lastActivity(convertToOffsetDateTime(r[13]))
                        .build());
            } catch (Exception e) {
                log.error("Error parsing row: {}", Arrays.toString(r), e);
            }
        }

        Query countQuery = entityManager.createNativeQuery("SELECT COUNT(*) FROM admission_applications a WHERE a.tenant_id = :tenantId");
        countQuery.setParameter("tenantId", tenantId);
        long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PageImpl<>(result, pageable, total);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AdmissionApplicationDetailResponseDTO> findDetailedById(UUID tenantId, UUID applicationId) {
        try {
            String mainSql = """
                SELECT
                    a.id,
                    a.application_number,
                    ps.name AS status,
                    ap.id AS proc_id,
                    ap.name AS proc_name,
                    ap.academic_year AS proc_academic_year,
                    c.id,
                    c.name AS campus_name,
                    cb.id,
                    cb.name AS cambus_branch_name,
                    a.academic_grade_id,
                    g.name AS grade_name,
                    g.name AS grade_academic_level,
                    a.academic_year AS year_requested,
                    a.aspirant_first_name,
                    a.aspirant_last_name,
                    adt.id AS aspirant_document_type,
                    a.aspirant_document_number,
                    a.aspirant_date_of_birth,
                    a.aspirant_gender,
                    a.parent_first_name,
                    a.parent_last_name,
                    a.parent_relationship,
                    pdt.id AS parent_document_type,
                    a.parent_document_number,
                    a.parent_phone,
                    a.parent_email,
                    a.parent_address,
                    a.emergency_contact_name,
                    a.emergency_contact_relationship,
                    a.emergency_contact_phone,
                    a.special_conditions,
                    a.how_did_you_know,
                    a.observations,
                    a.completion_percentage,
                    a.created_at,
                    a.updated_at,
                    a.submitted_at
                FROM admission_applications a
                LEFT JOIN admission_processes ap ON ap.id = a.admission_process_id
                LEFT JOIN public.status ps ON ps.id = a.status_id
                LEFT JOIN campus_branch cb ON cb.id = a.campus_branch_id
                LEFT JOIN campus c ON c.id = cb.campus_id
                LEFT JOIN academic_grade g ON g.id = a.academic_grade_id
                LEFT JOIN document_type adt ON adt.id = a.aspirant_document_type_id
                LEFT JOIN document_type pdt ON pdt.id = a.parent_document_type_id
                WHERE a.tenant_id = :tenantId AND a.id = :applicationId
            """;

            Query mainQuery = entityManager.createNativeQuery(mainSql);
            mainQuery.setParameter("tenantId", tenantId);
            mainQuery.setParameter("applicationId", applicationId);

            List<Object[]> mainRows = mainQuery.getResultList();
            if (mainRows.isEmpty()) return Optional.empty();

            Object[] row = mainRows.get(0);
            int idx = 0;

            AdmissionApplicationDetailResponseDTO dto = new AdmissionApplicationDetailResponseDTO();
            dto.setApplicationId((UUID) row[idx++]);
            dto.setApplicationNumber((String) row[idx++]);
            dto.setStatus((String) row[idx++]);

            // --- Proceso ---
            ProcessDTO process = new ProcessDTO();
            process.setAdmissionProcessId((UUID) row[idx++]);
            process.setName((String) row[idx++]);
            process.setAcademicYear((Integer) row[idx++]);
            dto.setProcess(process);

            // --- Campus ---
            CampusDTO campus = new CampusDTO();
            campus.setCampusId((UUID) row[idx++]);
            campus.setName((String) row[idx++]);
            dto.setCampus(campus);

            AdmissionApplicationResponseDTO.CampusBranchDTO campusBranch = new AdmissionApplicationResponseDTO.CampusBranchDTO();
            campusBranch.setCampusBranchId((UUID) row[idx++]);
            campusBranch.setName((String) row[idx++]);
            dto.setCampusBranch(campusBranch);

            // --- Grado ---
            GradeDTO grade = new GradeDTO();
            grade.setGradeId((UUID) row[idx++]);
            grade.setName((String) row[idx++]);
            grade.setAcademicLevel((String) row[idx++]);
            dto.setGrade(grade);

            dto.setYearRequested((Integer) row[idx++]);

            // --- Aspirante ---
            AspirantDetailDTO aspirant = new AspirantDetailDTO();
            aspirant.setFirstName((String) row[idx++]);
            aspirant.setLastName((String) row[idx++]);
            aspirant.setDocumentType((UUID) row[idx++]);
            aspirant.setDocumentNumber((String) row[idx++]);
            aspirant.setDateOfBirth((Date) row[idx++]);
            aspirant.setGender((String) row[idx++]);
            dto.setAspirant(aspirant);

            // --- Padre/Madre ---
            ParentDetailDTO parent = new ParentDetailDTO();
            parent.setFirstName((String) row[idx++]);
            parent.setLastName((String) row[idx++]);
            parent.setRelationship((String) row[idx++]);
            parent.setDocumentTypeId((UUID) row[idx++]);
            parent.setDocumentNumber((String) row[idx++]);
            parent.setPhone((String) row[idx++]);
            parent.setEmail((String) row[idx++]);
            parent.setAddress((String) row[idx++]);
            dto.setParent(parent);

            // --- Contacto de emergencia ---
            EmergencyContactDTO emergency = new EmergencyContactDTO();
            emergency.setFullName((String) row[idx++]);
            emergency.setRelationship((String) row[idx++]);
            emergency.setPhone((String) row[idx++]);
            dto.setEmergencyContact(emergency);

            dto.setSpecialConditions((String) row[idx++]);
            dto.setHowDidYouKnow((String) row[idx++]);
            dto.setObservations((String) row[idx++]);
            dto.setCompletionPercentage((Integer) row[idx++]);
            dto.setCreatedAt(convertToOffsetDateTime(row[idx++]));
            dto.setUpdatedAt(convertToOffsetDateTime(row[idx++]));
            dto.setSubmittedAt(convertToOffsetDateTime(row[idx++]));

            // --- Relaciones ---
            dto.setDocuments(fetchDocuments(applicationId));
            dto.setStatusHistory(fetchStatusHistory(applicationId));
            dto.setInternalComments(fetchInternalComments(applicationId));

            return Optional.of(dto);

        } catch (Exception ex) {
            log.error("Error al obtener detalle de solicitud {}: {}", applicationId, ex.getMessage(), ex);
            throw new RuntimeException("Error interno al obtener el detalle de la solicitud", ex);
        }
    }

    private List<DocumentDetailDTO> fetchDocuments(UUID applicationId) {
        String sql = """
        SELECT 
            d.id AS document_id,
            d.name AS name,
            dt.description AS description,
            s.name AS status,
            d.file_name AS file_name,
            d.file_url AS file_url,
            d.uploaded_at AS uploaded_at,
            d.is_required AS is_required,
            dt.id as documentTypeId
        FROM admission_documents d
        INNER JOIN document_type dt ON d.document_type_id = dt.id
        INNER JOIN public.status s ON d.status_id = s.id
        WHERE d.application_id = :applicationId 
        AND d.status_id = (SELECT id FROM public.status s WHERE s.code = :statusActive) 
        ORDER BY d.uploaded_at DESC
    """;

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql)
                .setParameter("applicationId", applicationId)
                .setParameter("statusActive", StatusConstants.UPLOADED)
                .getResultList();

        List<DocumentDetailDTO> docs = new ArrayList<>();
        for (Object[] r : rows) {
            DocumentDetailDTO d = new DocumentDetailDTO();
            d.setDocumentId((UUID) r[0]);
            d.setName((String) r[1]);
            d.setDescription((String) r[2]);
            d.setStatus((String) r[3]);
            d.setFileName((String) r[4]);
            d.setFileUrl((String) r[5]);
            d.setUploadedAt(convertToOffsetDateTime(r[6]));
            d.setIsRequired((Boolean) r[7]);
            d.setDocumentTypeId((UUID) r[8]);
            docs.add(d);
        }
        return docs;
    }

    private List<StatusHistoryDetailDTO> fetchStatusHistory(UUID applicationId) {
        String sql = """
        SELECT 
            s.name AS status,
            u.username AS changed_by,
            h.changed_at,
            h.comments
        FROM admission_status_history h
        INNER JOIN public.status s ON h.status_id = s.id
        LEFT JOIN public.users u ON h.changed_by = u.id
        WHERE h.application_id = :applicationId
        ORDER BY h.changed_at ASC
    """;

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql)
                .setParameter("applicationId", applicationId)
                .getResultList();

        List<StatusHistoryDetailDTO> history = new ArrayList<>();
        for (Object[] r : rows) {
            StatusHistoryDetailDTO dto = new StatusHistoryDetailDTO();
            dto.setStatus((String) r[0]);
            dto.setChangedBy((String) r[1]);
            dto.setChangedAt(convertToOffsetDateTime(r[2]));
            dto.setComments((String) r[3]);
            history.add(dto);
        }

        return history;
    }

    private List<InternalCommentDTO> fetchInternalComments(UUID applicationId) {
        String sql = """
        SELECT 
            c.id AS comment_id,
            u.id AS user_id,
            u.username AS user_name,
            c.comment,
            c.created_at
        FROM admission_comments c
        INNER JOIN public.users u ON c.user_id = u.id
        WHERE 
            c.application_id = :applicationId
            AND c.deleted_at IS NULL
            AND c.is_internal = TRUE
        ORDER BY c.created_at DESC
    """;

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql)
                .setParameter("applicationId", applicationId)
                .getResultList();

        List<InternalCommentDTO> comments = new ArrayList<>();
        for (Object[] r : rows) {
            InternalCommentDTO dto = new InternalCommentDTO();
            dto.setCommentId((UUID) r[0]);
            dto.setUserId((UUID) r[1]);
            dto.setUserName((String) r[2]);
            dto.setComment((String) r[3]);
            dto.setCreatedAt(convertToOffsetDateTime(r[4]));
            comments.add(dto);
        }

        return comments;
    }

    private OffsetDateTime convertToOffsetDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof java.sql.Timestamp ts) {
            return ts.toInstant().atOffset(OffsetDateTime.now().getOffset());
        }
        if (value instanceof java.time.Instant instant) {
            return instant.atOffset(OffsetDateTime.now().getOffset());
        }
        return null;
    }

    private <T> T parseJson(Object json, Class<T> clazz) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json.toString(), clazz);
        } catch (Exception e) {
            log.error("Error parsing JSON to {}: {}", clazz.getSimpleName(), json, e);
            return null;
        }
    }
}
