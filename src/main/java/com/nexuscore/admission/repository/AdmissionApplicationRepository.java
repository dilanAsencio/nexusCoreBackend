package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionApplication;
import com.nexuscore.admission.model.AdmissionProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, UUID> {
    boolean findByAdmissionProcess(AdmissionProcess admissionProcess);

    boolean existsByAdmissionProcessId(UUID admissionProcessId);
}
