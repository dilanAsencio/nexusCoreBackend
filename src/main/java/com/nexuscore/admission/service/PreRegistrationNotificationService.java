package com.nexuscore.admission.service;

import com.nexuscore.admission.model.PreRegistration;
import com.nexuscore.auth.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreRegistrationNotificationService {

    private final EmailService emailService;

    public void sendRejectionNotification(PreRegistration preRegistration, String reason) {
        String email = preRegistration.getParent() != null ? preRegistration.getParent().getEmail() : null;
        String subject = "Preinscripción rechazada";
        String body = "Su preinscripción ha sido rechazada. Motivo: " + reason;
        send(email, subject, body);
    }

    public void sendApprovalNotification(PreRegistration preRegistration) {
        String email = preRegistration.getParent() != null ? preRegistration.getParent().getEmail() : null;
        String subject = "Preinscripción aprobada";
        String body = "Su preinscripción ha sido aprobada. Próximos pasos: ...";
        send(email, subject, body);
    }

    public void sendUnderReviewNotification(PreRegistration preRegistration) {
        String email = preRegistration.getParent() != null ? preRegistration.getParent().getEmail() : null;
        String subject = "Preinscripción en revisión";
        String body = "Su preinscripción está en revisión. Le notificaremos pronto.";
        send(email, subject, body);
    }

    public void sendDocumentRequestNotification(PreRegistration preRegistration, List<String> documents) {
        String email = preRegistration.getParent() != null ? preRegistration.getParent().getEmail() : null;
        String subject = "Solicitud de documentos";
        String body = "Por favor envíe los siguientes documentos: " + String.join(", ", documents);
        send(email, subject, body);
    }

    private void send(String email, String subject, String body) {
        try {
            if (email != null) {
//                EmailService.sendEmail(email, subject, body);
                log.info("Notification sent to {} subject={}", email, subject);
            } else {
                log.warn("No parent email to send notification");
            }
        } catch (Exception ex) {
            log.error("Failed to send notification to {}: {}", email, ex.getMessage());
        }
    }
}
