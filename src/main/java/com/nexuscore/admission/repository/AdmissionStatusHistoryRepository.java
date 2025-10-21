package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.AdmissionStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for AdmissionStatusHistory entity
 * 
 * Provides data access methods for querying admission application status history.
 * Used to track all status changes throughout the admission process lifecycle.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-10-21
 */
@Repository
public interface AdmissionStatusHistoryRepository extends JpaRepository<AdmissionStatusHistory, UUID> {

    /**
     * Find all status history records for a specific application.
     * Results are ordered by change date in descending order (most recent first).
     * 
     * @param applicationId the ID of the admission application
     * @return List of status history records ordered by changedAt DESC
     */
    List<AdmissionStatusHistory> findByApplication_IdOrderByChangedAtDesc(UUID applicationId);

    /**
     * Find all status history records for a specific application.
     * Results are ordered by change date in ascending order (oldest first).
     * This is useful for displaying timeline from creation to current status.
     * 
     * @param applicationId the ID of the admission application
     * @return List of status history records ordered by changedAt ASC
     */
    List<AdmissionStatusHistory> findByApplication_IdOrderByChangedAtAsc(UUID applicationId);

    /**
     * Find the most recent status history record for an application.
     * 
     * @param applicationId the ID of the admission application
     * @return List containing the most recent status change (will have 0 or 1 element)
     */
    @Query("SELECT h FROM AdmissionStatusHistory h " +
           "WHERE h.application.id = :applicationId " +
           "ORDER BY h.changedAt DESC")
    List<AdmissionStatusHistory> findLatestByApplicationId(@Param("applicationId") UUID applicationId);

    /**
     * Count the number of status changes for a specific application.
     * Useful for analytics and application lifecycle tracking.
     * 
     * @param applicationId the ID of the admission application
     * @return Count of status history records
     */
    long countByApplication_Id(UUID applicationId);
}
