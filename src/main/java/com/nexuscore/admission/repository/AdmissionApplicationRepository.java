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
     * Finds an admission application by tenant, admission process and parent user.
     * Used to check if a parent has already applied to a specific process.
     *
     * @param tenantId UUID of the tenant
     * @param admissionProcessId UUID of the admission process
     * @param parentUserId UUID of the parent user
     * @return Optional containing the application if found
     */
    Optional<AdmissionApplication> findByTenantIdAndAdmissionProcess_IdAndParentUser_Id(
        UUID tenantId,
        UUID admissionProcessId,
        UUID parentUserId
    );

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
        LEFT JOIN FETCH a.campus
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
