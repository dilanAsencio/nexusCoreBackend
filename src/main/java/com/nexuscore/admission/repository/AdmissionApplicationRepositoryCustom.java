package com.nexuscore.admission.repository;

import com.nexuscore.admission.dto.AdmissionApplicationDetailResponseDTO;
import com.nexuscore.admission.dto.AdmissionApplicationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface AdmissionApplicationRepositoryCustom {
    Page<AdmissionApplicationResponseDTO> findAllFiltered(
            UUID tenantId,
            UUID processId,
            String status,
            UUID campusBranchId,
            UUID gradeId,
            String createdAtFrom,
            String createdAtTo,
            String search,
            Pageable pageable
    );

    Optional<AdmissionApplicationDetailResponseDTO> findDetailedById(UUID tenantId, UUID applicationId);
}
