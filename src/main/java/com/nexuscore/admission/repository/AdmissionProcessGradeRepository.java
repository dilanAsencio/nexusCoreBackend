package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdmissionProcessGradeRepository extends JpaRepository<AdmissionProcessGrade, UUID> {

    void deleteAllByAdmissionProcessId(UUID admissionProcessId);
}
