package com.nexuscore.admission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.nexuscore.admission.model.AdmissionProcessCampus;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AdmissionProcessCampusRepository extends JpaRepository<AdmissionProcessCampus, UUID> {
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);
}
