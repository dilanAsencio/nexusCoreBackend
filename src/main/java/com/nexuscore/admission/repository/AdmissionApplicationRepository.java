package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
}
