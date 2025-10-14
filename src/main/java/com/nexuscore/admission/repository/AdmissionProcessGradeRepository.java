package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AdmissionProcessGradeRepository extends JpaRepository<AdmissionProcessGrade, UUID> {

    void deleteAllByAdmissionProcessId(UUID admissionProcessId);
}
