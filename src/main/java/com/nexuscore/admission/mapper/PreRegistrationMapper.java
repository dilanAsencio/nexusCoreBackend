package com.nexuscore.admission.mapper;

import com.nexuscore.admission.dto.*;
import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.admission.model.PreRegistrationDocument;
import com.nexuscore.admission.model.PreRegistrationStatusHistory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PreRegistrationMapper {

    public PreRegistrationSummaryDTO toSummaryDTO(PreRegistration pre) {
        PreRegistrationSummaryDTO dto = new PreRegistrationSummaryDTO();
        dto.setId(pre.getId());
        if (pre.getParent() != null) {
            dto.setParentName(pre.getParent().getFullName());
            dto.setParentDocument(pre.getParent().getDocumentNumber());
            dto.setParentEmail(pre.getParent().getEmail());
            dto.setParentPhone(pre.getParent().getPhone());
        }
        dto.setCampusName(pre.getCampus() != null ? pre.getCampus().getName() : null);
        dto.setStatusCode(pre.getStatus() != null ? pre.getStatus().getCode() : null);
        dto.setCreatedAt(pre.getCreatedAt());
        return dto;
    }

    public PreRegistrationDetailDTO toDetailDTO(PreRegistration pre, List<PreRegistrationDocument> documents, List<PreRegistrationStatusHistory> history) {
        PreRegistrationDetailDTO dto = new PreRegistrationDetailDTO();
        dto.setId(pre.getId());
        if (pre.getParent() != null) {
            dto.setParentName(pre.getParent().getFullName());
            dto.setParentDocument(pre.getParent().getDocumentNumber());
            dto.setParentEmail(pre.getParent().getEmail());
            dto.setParentPhone(pre.getParent().getPhone());
        }
        dto.setCampusName(pre.getCampus() != null ? pre.getCampus().getName() : null);
        dto.setStatusCode(pre.getStatus() != null ? pre.getStatus().getCode() : null);
        dto.setCreatedAt(pre.getCreatedAt());
        dto.setSubmittedAt(pre.getSubmittedAt());
        dto.setRejectionReason(pre.getRejectionReason());

        if (documents != null) {
            dto.setDocuments(documents.stream().map(this::toDocumentDTO).collect(Collectors.toList()));
        }
        if (history != null) {
            dto.setHistory(history.stream().map(this::toHistoryDTO).collect(Collectors.toList()));
        }
        return dto;
    }

    public DocumentDTO toDocumentDTO(PreRegistrationDocument doc) {
        DocumentDTO d = new DocumentDTO();
        d.setName(doc.getDocumentType().getName());
        d.setUrl(doc.getFileUrl());
        d.setVerified(doc.getIsVerified());
        return d;
    }

    public StatusHistoryDTO toHistoryDTO(PreRegistrationStatusHistory h) {
        StatusHistoryDTO dto = new StatusHistoryDTO();
        dto.setStatus(h.getNewStatus() != null ? h.getNewStatus().getCode() : null);
        dto.setReason(h.getReason());
        dto.setPerformedBy(h.getChangedBy() != null ? h.getChangedBy().toString() : null);
        dto.setTimestamp(h.getChangedAt());
        return dto;
    }

    public PreRegistrationDTO toDTO(PreRegistration pre) {
        PreRegistrationDTO dto = new PreRegistrationDTO();
        dto.setId(pre.getId());
        dto.setStatusCode(pre.getStatus() != null ? pre.getStatus().getCode() : null);
        dto.setRejectionReason(pre.getRejectionReason());
        dto.setUpdatedAt(pre.getUpdatedAt());
        return dto;
    }
}
