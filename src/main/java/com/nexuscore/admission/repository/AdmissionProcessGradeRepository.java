package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionProcessGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdmissionProcessGradeRepository extends JpaRepository<AdmissionProcessGrade, UUID> {

    void deleteAllByAdmissionProcessId(UUID admissionProcessId);

    /**
     * Finds all grade associations for a specific admission process.
     * Used to get the list of available grades for a process.
     *
     * @param admissionProcessId UUID of the admission process
     * @return List of admission process grade associations
     */
    @Query("""
        SELECT apg FROM AdmissionProcessGrade apg
        JOIN FETCH apg.academicGrade ag
        WHERE apg.admissionProcess.id = :admissionProcessId
        ORDER BY ag.gradeOrder
    """)
    List<AdmissionProcessGrade> findByAdmissionProcessIdWithGrade(
        @Param("admissionProcessId") UUID admissionProcessId
    );
}
