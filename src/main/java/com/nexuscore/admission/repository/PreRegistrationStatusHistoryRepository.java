package com.nexuscore.admission.repository;

import com.nexuscore.admission.model.PreRegistrationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PreRegistrationStatusHistoryRepository extends JpaRepository<PreRegistrationStatusHistory, UUID> {
    List<PreRegistrationStatusHistory> findByPreRegistrationIdOrderByChangedAtDesc(UUID preRegistrationId);
}
