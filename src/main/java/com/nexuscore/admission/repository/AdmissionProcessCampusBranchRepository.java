package com.nexuscore.admission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.nexuscore.admission.model.AdmissionProcessCampusBranch;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdmissionProcessCampusBranchRepository extends JpaRepository<AdmissionProcessCampusBranch, UUID> {
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);

    /**
     * Finds all campus branch associations for a specific admission process.
     * Used to get the list of available campus branches for a process.
     *
     * @param admissionProcessId UUID of the admission process
     * @return List of admission process campus branch associations
     */
    @Query("""
        SELECT apcb FROM AdmissionProcessCampusBranch apcb
        JOIN FETCH apcb.campusBranch cb
        WHERE apcb.admissionProcess.id = :admissionProcessId
        ORDER BY cb.name
    """)
    List<AdmissionProcessCampusBranch> findByAdmissionProcessIdWithCampusBranch(
        @Param("admissionProcessId") UUID admissionProcessId
    );
}

