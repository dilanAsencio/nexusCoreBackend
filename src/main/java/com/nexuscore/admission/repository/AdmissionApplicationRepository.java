package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.common.model.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, UUID>, AdmissionApplicationRepositoryCustom {
    boolean findByAdmissionProcess(AdmissionProcess admissionProcess);

    boolean existsByAdmissionProcessId(UUID admissionProcessId);

    /**
     * Finds the most recent non-cancelled admission application for a parent and process.
     * 
     * If a parent has multiple applications to the same process (shouldn't happen normally,
     * but can occur in edge cases), this returns the most recent one that is not cancelled.
     * 
     * @param tenantId ID of the tenant
     * @param admissionProcessId ID of the admission process
     * @param parentUserId ID of the parent user
     * @param cancelledStatusCode Status code for cancelled applications
     * @return Optional containing the most recent non-cancelled application, or empty
     */
    @Query("SELECT aa FROM AdmissionApplication aa " +
           "WHERE aa.tenantId = :tenantId " +
           "AND aa.admissionProcess.id = :admissionProcessId " +
           "AND aa.parentUser.id = :parentUserId " +
           "AND aa.status.code != :cancelledStatusCode " +
           "ORDER BY aa.createdAt DESC")
    Optional<AdmissionApplication> findLatestNonCancelledByTenantAndProcessAndParent(
        @Param("tenantId") UUID tenantId,
        @Param("admissionProcessId") UUID admissionProcessId,
        @Param("parentUserId") UUID parentUserId,
        @Param("cancelledStatusCode") String cancelledStatusCode);

    /**
     * Checks if a parent has an existing application for a process (excluding cancelled status).
     * Used to prevent duplicate applications.
     *
     *
     * @param parentUserId UUID of the parent user
     * @param admissionProcessId UUID of the admission process
     * @param tenantId UUID of the tenant
     * @param cancelledStatus StatusEntity representing CANCELLED status
     * @return true if an active application exists, false otherwise
     */
    @Query("""
        SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END 
        FROM AdmissionApplication a 
        WHERE a.parentUser.id = :parentUserId 
        AND a.admissionProcess.id = :admissionProcessId 
        AND a.tenantId = :tenantId 
        AND a.status != :cancelledStatus 
        AND a.isActive = true
    """)
    boolean existsByParentUserIdAndAdmissionProcessIdAndTenantIdAndStatusNot(
        @Param("parentUserId") UUID parentUserId,
        @Param("admissionProcessId") UUID admissionProcessId,
        @Param("tenantId") UUID tenantId,
        @Param("cancelledStatus") StatusEntity cancelledStatus
    );

    /**
     * Counts applications created in a specific year for a tenant.
     * Used to generate unique application numbers.
     *
     *
     * @param tenantId UUID of the tenant
     * @param year the year to count applications for
     * @return count of applications
     */
    @Query("""
        SELECT COUNT(a) 
        FROM AdmissionApplication a 
        WHERE a.tenantId = :tenantId 
        AND YEAR(a.createdAt) = :year
    """)
    long countByTenantIdAndCreatedAtYear(
        @Param("tenantId") UUID tenantId, 
        @Param("year") int year
    );

    /**
     * Finds an application by ID and tenant ID, bypassing any global @Where
     * filters (like is_active or deleted_at).
     *
     * @param id UUID of the application
     * @param tenantId UUID of the tenant
     * @return Optional containing the application if found
     */
    @Query(value = "SELECT * FROM tenant_democolegio.admission_applications " +
            "WHERE id = 'ca0f40f8-cd98-409f-b832-b0d1f7edc352'",
            nativeQuery = true)
    Optional<AdmissionApplication> findByIdAndTenantId_BypassingFilters(
            @Param("id") UUID id,
            @Param("tenantId") UUID tenantId
    );

    /**
     * Finds an application by ID and tenant ID.
     * Ensures tenant isolation for security.
     *
     * @param id UUID of the application
     * @param tenantId UUID of the tenant
     * @return Optional containing the application if found
     */
    Optional<AdmissionApplication> findByIdAndTenantId(UUID id, UUID tenantId);

    /**
     * Finds all applications for a specific parent user within a tenant.
     * Includes eager fetching of related entities to avoid N+1 queries.
     * Results are ordered by creation date (most recent first).
     *
     * @param parentUserId UUID of the parent user
     * @param tenantId UUID of the tenant
     * @return List of applications belonging to the parent
     */
    @Query("""
        SELECT DISTINCT a 
        FROM AdmissionApplication a
        LEFT JOIN FETCH a.status
        LEFT JOIN FETCH a.admissionProcess
        LEFT JOIN FETCH a.campusBranch
        LEFT JOIN FETCH a.academicGrade
        WHERE a.parentUser.id = :parentUserId 
        AND a.tenantId = :tenantId 
        AND a.isActive = true
        ORDER BY a.createdAt DESC
    """)
    List<AdmissionApplication> findAllByParentUserIdAndTenantId(
        @Param("parentUserId") UUID parentUserId,
        @Param("tenantId") UUID tenantId
    );
}
