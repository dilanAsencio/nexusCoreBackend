package com.nexuscore.admission.service;

import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.mapper.PreRegistrationMapper;
import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.admission.model.PreRegistrationDocument;
import com.nexuscore.admission.model.PreRegistrationStatusHistory;
import com.nexuscore.admission.repository.PreRegistrationDocumentRepository;
import com.nexuscore.admission.repository.PreRegistrationRepository;
import com.nexuscore.admission.repository.PreRegistrationStatusHistoryRepository;
import com.nexuscore.admission.repository.StatusCountProjection;
import com.nexuscore.admission.specification.PreRegistrationSpecifications;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PreRegistrationService {

    private final PreRegistrationRepository repository;
    private final PreRegistrationDocumentRepository documentRepository;
    private final PreRegistrationStatusHistoryRepository historyRepository;
    private final PreRegistrationMapper mapper;
    private final PreRegistrationStatusService statusService;
    private final PreRegistrationNotificationService notificationService;
    private final StatusRepository statusRepository;

    public Page<PreRegistrationSummaryDTO> getPreRegistrations(String statusCode, UUID campusId, OffsetDateTime dateFrom, OffsetDateTime dateTo, Pageable pageable) {
        StatusEntity status = null;
        if (statusCode != null) {
            status = statusRepository.findByCode(statusCode).orElse(null);
        }
        var spec = PreRegistrationSpecifications.filterBy(status, campusId, dateFrom, dateTo, null, null, null, null);
        return repository.findAll(spec, pageable)
                .map(mapper::toSummaryDTO);
    }

    public PreRegistrationDetailDTO getPreRegistrationDetail(UUID id) {
        PreRegistration pre = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pre-registration not found"));

        List<PreRegistrationDocument> documents = documentRepository.findByPreRegistrationId(id);
        List<PreRegistrationStatusHistory> history = historyRepository.findByPreRegistrationIdOrderByChangedAtDesc(id);

        return mapper.toDetailDTO(pre, documents, history);
    }

    public List<PreRegistrationSummaryDTO> searchPreRegistrations(SearchCriteriaDTO criteria) {
        var spec = PreRegistrationSpecifications.filterBy(null, criteria.getCampusId(), null, null, criteria.getName(), criteria.getDocument(), criteria.getEmail(), criteria.getPhone());
        return repository.findAll(spec).stream().map(mapper::toSummaryDTO).collect(Collectors.toList());
    }

    public PreRegistrationDTO rejectPreRegistration(UUID id, RejectionDTO rejection) {
        PreRegistration pre = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pre-registration not found"));

        statusService.changeStatus(id, "REJECTED", rejection.getReason());
        pre.setRejectionReason(rejection.getReason());
        pre.setUpdatedAt(OffsetDateTime.now());
        repository.save(pre);
        notificationService.sendRejectionNotification(pre, rejection.getReason());
        return mapper.toDTO(pre);
    }

    public PreRegistrationDTO approvePreRegistration(UUID id, ApprovalDTO approval) {
        PreRegistration pre = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pre-registration not found"));

        statusService.changeStatus(id, "APPROVED", approval.getComments());
        pre.setUpdatedAt(OffsetDateTime.now());
        repository.save(pre);
        notificationService.sendApprovalNotification(pre);
        return mapper.toDTO(pre);
    }

    public PreRegistrationDTO reviewPreRegistration(UUID id, ReviewDTO review) {
        PreRegistration pre = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pre-registration not found"));

        statusService.changeStatus(id, review.getStatus(), review.getComments());
        pre.setUpdatedAt(OffsetDateTime.now());
        repository.save(pre);
        notificationService.sendUnderReviewNotification(pre);
        return mapper.toDTO(pre);
    }

    public List<StatusHistoryDTO> getStatusHistory(UUID preRegistrationId) {
        return historyRepository.findByPreRegistrationIdOrderByChangedAtDesc(preRegistrationId)
                .stream().map(mapper::toHistoryDTO).collect(Collectors.toList());
    }

    public PreRegistrationStatsDTO getStats(UUID campusId, OffsetDateTime dateFrom, OffsetDateTime dateTo) {
        var dto = new PreRegistrationStatsDTO();

        dto.setTotal(repository.count(PreRegistrationSpecifications.filterBy(null, campusId, dateFrom, dateTo, null, null, null, null)));

        dto.setApproved(repository.count(PreRegistrationSpecifications.filterBy(
                statusRepository.findByCode("APPROVED").orElse(null),
                campusId, dateFrom, dateTo, null, null, null, null
        )));

        dto.setRejected(repository.count(PreRegistrationSpecifications.filterBy(
                statusRepository.findByCode("REJECTED").orElse(null),
                campusId, dateFrom, dateTo, null, null, null, null
        )));

        dto.setPending(repository.count(PreRegistrationSpecifications.filterBy(
                statusRepository.findByCode("PENDING").orElse(null),
                campusId, dateFrom, dateTo, null, null, null, null
        )));

        dto.setUnderReview(repository.count(PreRegistrationSpecifications.filterBy(
                statusRepository.findByCode("UNDER_REVIEW").orElse(null),
                campusId, dateFrom, dateTo, null, null, null, null
        )));

        return dto;
    }
}
