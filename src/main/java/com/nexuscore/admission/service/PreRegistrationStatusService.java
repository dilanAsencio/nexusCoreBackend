package com.nexuscore.admission.service;

import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.admission.model.PreRegistrationStatusHistory;
import com.nexuscore.admission.repository.PreRegistrationRepository;
import com.nexuscore.admission.repository.PreRegistrationStatusHistoryRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreRegistrationStatusService {

    private final PreRegistrationRepository preRegistrationRepository;
    private final PreRegistrationStatusHistoryRepository statusHistoryRepository;
    private final StatusRepository statusRepository;

    @Transactional
    public void changeStatus(UUID preRegistrationId, String newStatusCode, String reason) {
        PreRegistration preReg = preRegistrationRepository.findById(preRegistrationId)
                .orElseThrow(() -> new BusinessException("Pre-registration not found"));

        StatusEntity current = preReg.getStatus();
        StatusEntity newStatus = statusRepository.findByCode(newStatusCode)
                .orElseThrow(() -> new BusinessException("Status not found: " + newStatusCode));

        validateStatusTransition(current, newStatus);

        UUID userId = SecurityUtils.getCurrentUserId();

        PreRegistrationStatusHistory history = PreRegistrationStatusHistory.builder()
                .tenantId(preReg.getTenantId())
                .preRegistration(preReg)
                .previousStatus(current)
                .newStatus(newStatus)
                .changedBy(userId)
                .reason(reason)
                .changedAt(OffsetDateTime.now())
                .build();

        statusHistoryRepository.save(history);

        preReg.setStatus(newStatus);
        preReg.setUpdatedAt(OffsetDateTime.now());
        preReg.setUpdatedBy(userId);
        preRegistrationRepository.save(preReg);

        log.info("Changed status of {} from {} to {}", preRegistrationId,
                current != null ? current.getCode() : null, newStatus.getCode());
    }

    public void validateStatusTransition(StatusEntity current, StatusEntity target) {
        String cur = current != null ? current.getCode() : "UNKNOWN";
        String tgt = target != null ? target.getCode() : "UNKNOWN";

        // simple rules — you can make them richer
        if ("APPROVED".equals(cur) || "REJECTED".equals(cur)) {
            throw new BusinessException("Cannot transition from final status: " + cur);
        }
        if ("PENDING".equals(cur)) {
            if (!"UNDER_REVIEW".equals(tgt) && !"REJECTED".equals(tgt)) {
                throw new BusinessException("Invalid transition from PENDING to " + tgt);
            }
        }
        if ("UNDER_REVIEW".equals(cur)) {
            if (!"APPROVED".equals(tgt) && !"REJECTED".equals(tgt)) {
                throw new BusinessException("Invalid transition from UNDER_REVIEW to " + tgt);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<PreRegistrationStatusHistory> getStatusHistory(UUID preRegistrationId) {
        return statusHistoryRepository.findByPreRegistrationIdOrderByChangedAtDesc(preRegistrationId);
    }
}
