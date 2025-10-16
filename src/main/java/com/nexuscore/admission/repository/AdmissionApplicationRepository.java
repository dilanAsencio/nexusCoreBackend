package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import com.nexuscore.common.model.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}
