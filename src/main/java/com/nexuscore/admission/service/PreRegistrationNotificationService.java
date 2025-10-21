package com.nexuscore.admission.service;

import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.service.EmailService;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreRegistrationNotificationService {

    private final EmailService emailService;
    private final UserRepository userRepository;

    public void sendRejectionNotification(PreRegistration preRegistration, String reason) {
        emailService.sendRejectedAccountEmail(preRegistration.getParent().getFullName(), preRegistration.getParent().getEmail(), reason);
    }

    public void sendApprovalNotification(PreRegistration preRegistration) {
        String resetToken = UUID.randomUUID().toString();
        UUID tenantId = TenantContext.getTenantId();
        userRepository.findByTenantIdAndEmail(tenantId, preRegistration.getParent().getEmail())
                .ifPresent(user -> {
                    user.setPasswordResetToken(resetToken);
                    user.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
                    userRepository.save(user);
                });
        emailService.sendApprovedAccountEmail(preRegistration.getParent().getFullName(), preRegistration.getParent().getEmail(), resetToken);
    }

    public void sendUnderReviewNotification(PreRegistration preRegistration) {
        emailService.sendUnderReviewEmail(preRegistration.getParent().getFullName(), preRegistration.getParent().getEmail());
    }
}
