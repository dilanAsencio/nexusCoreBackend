package com.nexuscore.admission.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AdmissionProcessRepositoryCustom {
    Page<Object[]> findAllWithStats(
            UUID tenantId,
            String status,
            Integer academicYear,
            String createdAfter,
            Pageable pageable
    );
}
