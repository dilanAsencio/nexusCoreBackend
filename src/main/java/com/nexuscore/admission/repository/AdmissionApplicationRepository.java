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
}
