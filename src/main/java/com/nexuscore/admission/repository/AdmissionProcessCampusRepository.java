package com.nexuscore.admission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.nexuscore.admission.model.AdmissionProcessCampus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdmissionProcessCampusRepository extends JpaRepository<AdmissionProcessCampus, UUID> {
    void deleteAllByAdmissionProcessId(UUID admissionProcessId);

    /**
     * Finds all campus associations for a specific admission process.
     * Used to get the list of available campuses for a process.
     *
     * @param admissionProcessId UUID of the admission process
     * @return List of admission process campus associations
     */
    @Query("""
        SELECT apc FROM AdmissionProcessCampus apc
        JOIN FETCH apc.campus c
        WHERE apc.admissionProcess.id = :admissionProcessId
        ORDER BY c.name
    """)
    List<AdmissionProcessCampus> findByAdmissionProcessIdWithCampus(
        @Param("admissionProcessId") UUID admissionProcessId
    );
}
