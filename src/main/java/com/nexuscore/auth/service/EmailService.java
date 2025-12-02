package com.nexuscore.auth.service;

import com.nexuscore.auth.command.VerificationEmailCommand;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.util.TenantContext;
import com.nexuscore.common.util.constants.StatusConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.hibernate.validator.internal.constraintvalidators.hv.UUIDValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.io.UnsupportedEncodingException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Email service for NexusCore Academic platform.
 * 
 * This service handles all email communications including:
 * - Password reset notifications with secure reset links
 * - Account security notifications (lockouts, unlocks)
 * - Welcome emails for new users
 * - System notifications and alerts
 * 
 * Features:
 * - HTML email templates using Thymeleaf
 * - Asynchronous email sending for better performance
 * - Fallback to plain text emails if HTML fails
 * - Configurable email templates and branding
 * - Error handling and logging for email delivery
 * 
 * Security considerations:
 * - Reset tokens are included as secure, time-limited links
 * - No sensitive information exposed in email content
 * - Branded emails to prevent phishing confusion
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final UserRepository userRepository;

    @Value("${spring.mail.from:noreply@nexuscore.com}")
    private String fromEmail;

    @Value("${nexuscore.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${nexuscore.brand.name:NexusCore Académico}")
    private String brandName;

    @Value("${nexuscore.brand.support-email:support@nexuscore.com}")
    private String supportEmail;

    @Value("${nexuscore.auth.password-reset-token-validity-hours:24}")
    private int passwordResetTokenValidityHours;

    /**
     * Sends password reset email with secure reset link.
     * 
     * Creates HTML email with branded template containing:
     * - Secure reset link with time-limited token
     * - Clear instructions for password reset process
     * - Security warnings and best practices
     * - Expiration time for the reset link
     * - Contact information for support
     * 
     * @param toEmail    Recipient email address
     * @param username   Username for personalization
     * @param resetToken Secure reset token for URL generation
     */
    @Async
    public void sendPasswordResetEmail(String toEmail, String username, String resetToken) {
        log.info("Sending password reset email to: {}", toEmail);

        try {
            String resetUrl = String.format("%s/change-password?token=%s", frontendUrl, resetToken);

            LocalDateTime expirationTime = LocalDateTime.now().plusHours(passwordResetTokenValidityHours);
            String formattedExpiration = expirationTime.format(
                    DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm", Locale.ENGLISH));

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("expirationTime", formattedExpiration);
            context.setVariable("validityHours", passwordResetTokenValidityHours);

            String htmlContent = templateEngine.process("email/password-reset", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("%s - Password Reset Request", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Password reset email sent successfully to: {}", toEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to create password reset email for: {} - Error: {}", toEmail, e.getMessage());
            sendPasswordResetPlainTextEmail(toEmail, username, resetToken);
        } catch (MailException e) {
            log.error("Failed to send password reset email to: {} - Error: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    /**
     * Sends account lockout notification email.
     * 
     * @param toEmail                Recipient email address
     * @param username               Username for personalization
     * @param lockoutDurationMinutes Duration of lockout in minutes
     */
    @Async
    public void sendAccountLockoutNotification(String toEmail, String username, int lockoutDurationMinutes) {
        log.info("Sending account lockout notification to: {}", toEmail);

        try {
            LocalDateTime unlockTime = LocalDateTime.now().plusMinutes(lockoutDurationMinutes);
            String formattedUnlockTime = unlockTime.format(
                    DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm", Locale.ENGLISH));

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("unlockTime", formattedUnlockTime);
            context.setVariable("lockoutDuration", lockoutDurationMinutes);

            String htmlContent = templateEngine.process("email/account-lockout", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("%s - Account Security Alert", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Account lockout notification sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send account lockout notification to: {} - Error: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Sends welcome email for new users.
     * 
     * @param toEmail             Recipient email address
     * @param username            Username for personalization
     * @param isTemporaryPassword Whether user has temporary password requiring
     *                            change
     */
    @Async
    public void sendWelcomeEmail(String toEmail, String username, boolean isTemporaryPassword) {
        log.info("Sending welcome email to: {}", toEmail);

        try {
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("frontendUrl", frontendUrl);
            context.setVariable("isTemporaryPassword", isTemporaryPassword);

            String htmlContent = templateEngine.process("email/welcome", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("\uD83C\uDF89 Bienvenido a %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Welcome email sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send welcome email to: {} - Error: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Sends password change confirmation email.
     * 
     * @param toEmail  Recipient email address
     * @param username Username for personalization
     */
    @Async
    public void sendPasswordChangeConfirmation(String toEmail, String username) {
        log.info("Sending password change confirmation to: {}", toEmail);

        try {
            String currentTime = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm", Locale.ENGLISH));

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("changeTime", currentTime);

            String htmlContent = templateEngine.process("email/password-changed", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("%s - Password Changed Successfully", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Password change confirmation sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send password change confirmation to: {} - Error: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Fallback method to send plain text password reset email when HTML fails.
     * 
     * @param toEmail    Recipient email address
     * @param username   Username for personalization
     * @param resetToken Secure reset token for URL generation
     */
    private void sendPasswordResetPlainTextEmail(String toEmail, String username, String resetToken) {
        log.info("Sending plain text password reset email to: {}", toEmail);

        try {
            String resetUrl = String.format("%s/change-password?token=%s", frontendUrl, resetToken);

            String emailContent = String.format(
                    """
                            Hello %s,

                            You have requested to reset your password for your %s account.

                            To reset your password, please click on the following link or copy and paste it into your browser:
                            %s

                            This link will expire in %d hours for security reasons.

                            If you did not request this password reset, please ignore this email and contact our support team at %s.

                            For security reasons:
                            - Do not share this email with anyone
                            - The reset link can only be used once
                            - If you don't reset your password within %d hours, you'll need to request a new reset

                            Best regards,
                            The %s Team

                            ---
                            This is an automated message, please do not reply to this email.
                            For support, contact: %s
                            """,
                    username, brandName, resetUrl, passwordResetTokenValidityHours,
                    supportEmail, passwordResetTokenValidityHours, brandName, supportEmail);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setFrom(fromEmail);
            message.setSubject(String.format("%s - Password Reset Request", brandName));
            message.setText(emailContent);

            mailSender.send(message);

            log.info("Plain text password reset email sent successfully to: {}", toEmail);

        } catch (MailException e) {
            log.error("Failed to send plain text password reset email to: {} - Error: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    /**
     * Sends test email to verify email configuration.
     * 
     * @param toEmail Recipient email address
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendTestEmail(String toEmail) {
        log.info("Sending test email to: {}", toEmail);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setFrom(fromEmail);
            message.setSubject(String.format("%s - Email Configuration Test", brandName));
            message.setText(String.format("""
                    This is a test email from %s.

                    If you received this email, the email configuration is working correctly.

                    Timestamp: %s

                    Best regards,
                    The %s Team
                    """,
                    brandName,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    brandName));

            mailSender.send(message);

            log.info("Test email sent successfully to: {}", toEmail);
            return true;

        } catch (MailException e) {
            log.error("Failed to send test email to: {} - Error: {}", toEmail, e.getMessage());
            return false;
        }
    }

    /**
     * Sends temporary password email for first login users.
     * 
     * Creates HTML email with branded template containing:
     * - Temporary password for first login
     * - Clear instructions for login and password change process
     * - Security warnings and best practices
     * - Expiration time for the temporary password
     * - Contact information for support
     * 
     * @param toEmail           Recipient email address
     * @param username          Username for personalization
     * @param temporaryPassword Temporary password in plain text
     */
    @Async
    public void sendTemporaryPasswordEmail(String toEmail, String username, String temporaryPassword) {
        log.info("Sending temporary password email to: {}", toEmail);

        try {
            LocalDateTime expirationTime = LocalDateTime.now().plusHours(24);
            String formattedExpiration = expirationTime.format(
                    DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm", Locale.ENGLISH));

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("temporaryPassword", temporaryPassword);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("frontendUrl", frontendUrl);
            context.setVariable("expirationTime", formattedExpiration);

            String htmlContent = templateEngine.process("email/temporary-password", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("%s - Contraseña Temporal para Activar tu Cuenta", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Temporary password email sent successfully to: {}", toEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to create temporary password email for: {} - Error: {}", toEmail, e.getMessage());
            sendTemporaryPasswordPlainTextEmail(toEmail, username, temporaryPassword);
        } catch (MailException e) {
            log.error("Failed to send temporary password email to: {} - Error: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send temporary password email", e);
        }
    }

    /**
     * Fallback method to send plain text temporary password email when HTML fails.
     * 
     * @param toEmail           Recipient email address
     * @param username          Username for personalization
     * @param temporaryPassword Temporary password in plain text
     */
    private void sendTemporaryPasswordPlainTextEmail(String toEmail, String username, String temporaryPassword) {
        log.info("Sending plain text temporary password email to: {}", toEmail);

        try {
            String emailContent = String.format("""
                    Hola %s,

                    Tu cuenta ha sido creada en %s.

                    Para completar la configuración de tu cuenta, utiliza estas credenciales temporales:

                    🔐 Usuario: %s
                    🔑 Contraseña temporal: %s

                    INSTRUCCIONES:
                    1. Ve a: %s/login
                    2. Ingresa con las credenciales de arriba
                    3. El sistema te pedirá cambiar tu contraseña
                    4. Establece una contraseña permanente y segura

                    IMPORTANTE:
                    ⏰ Esta contraseña temporal expira en 24 horas
                    ⚠️  Debes cambiarla inmediatamente después del primer login
                    🔒 No compartas estas credenciales con nadie

                    Si no solicitaste esta cuenta o tienes problemas, contacta a soporte: %s

                    Saludos,
                    Equipo %s

                    ---
                    Este es un mensaje automático, no respondas a este email.
                    Para soporte, contacta: %s
                    """,
                    username, brandName, username, temporaryPassword, frontendUrl,
                    supportEmail, brandName, supportEmail);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setFrom(fromEmail);
            message.setSubject(String.format("%s - Contraseña Temporal para Activar tu Cuenta", brandName));
            message.setText(emailContent);

            mailSender.send(message);

            log.info("Plain text temporary password email sent successfully to: {}", toEmail);

        } catch (MailException e) {
            log.error("Failed to send plain text temporary password email to: {} - Error: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send temporary password email", e);
        }
    }

    public void sendVerificationEmail(VerificationEmailCommand verificationEmailCommand) {
        log.info("Sending verification email");
        try {
            String subdomain = TenantContext.getSubdomain();
            String emailVerificationLink = frontendUrl + "/verify-email?token=" + verificationEmailCommand.getVerificationToken();

            Context context = new Context();
            context.setVariable("firstName", verificationEmailCommand.getFirstName());
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("verificationExpiryMinutes", verificationEmailCommand.getVerificationExpiryMinutes());
            context.setVariable("verifyLink", emailVerificationLink);

            String htmlContent = templateEngine.process("email/verification-email", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(verificationEmailCommand.getEmail());
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("Verifica tu correo - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Verification email sent successfully to: {}", verificationEmailCommand.getEmail());
        } catch (MailException | MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to send verification email  to: {} - Error: {}", verificationEmailCommand.getEmail(), e.getMessage());
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    public void sendPasswordChangedEmail(String userEmail, String userFirstName, LocalDateTime passwordChangedAt) {
        log.info("Sending password changed email");
        try {
            Context context = new Context();
            context.setVariable("firstName", userFirstName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("changedAt", passwordChangedAt);

            String htmlContent = templateEngine.process("email/password-changed", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(userEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("✅ Cambio de contraseña - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send password changed email to: {} Error: {}", userEmail, e.getMessage());
            throw new RuntimeException("Failed to send password changed email", e);
        }
    }

    public void sendPendingApprovalEmail(String userFirstName, String userEmail) {
        try {
            Context context = new Context();
            context.setVariable("firstName", userFirstName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);

            String htmlContent = templateEngine.process("email/pending-approval", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(userEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("Pre-registro exitoso - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password changed email", e);
        }
    }

    public void sendApprovedAccountEmail(String userFirstName, String userEmail, String resetToken) {
        try {
            String resetUrl = String.format("%s/auth/change-password?token=%s", frontendUrl, resetToken);

            Context context = new Context();
            context.setVariable("firstName", userFirstName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("passwordLink", resetUrl);

            String htmlContent = templateEngine.process("email/approved-account", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(userEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("\uD83C\uDF89 ¡Cuenta aprobada! - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password changed email", e);
        }
    }

    public void sendRejectedAccountEmail(String userFirstName, String userEmail, String rejectionReason) {
        try {
            Context context = new Context();
            context.setVariable("firstName", userFirstName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("rejectionReason", rejectionReason);

            String htmlContent = templateEngine.process("email/rejected-account", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(userEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("\uFE0F Cuenta no aprobada - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password changed email", e);
        }
    }

    public void sendApprovedApplicationEmail(String parentName, String parentEmail,
                                             String applicationNumber, String nextSteps) {
        try {
            Context context = new Context();
            context.setVariable("firstName", parentName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("applicationNumber", applicationNumber);
            context.setVariable("nextSteps", nextSteps);

            String htmlContent = templateEngine.process("email/approved-application", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(parentEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("🎉 Solicitud de admisión aprobada - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send approved application email", e);
        }
    }

    public void sendUnderReviewEmail(String parentName, String parentEmail) {
        try {
            Context context = new Context();
            context.setVariable("firstName", parentName);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);

            String htmlContent = templateEngine.process("email/under-review-account", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(parentEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("Pre-registro en revisión - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send under review email", e);
        }
    }


    public void sendRejectedApplicationEmail(
            String parentFirstName,
            String parentEmail,
            String applicationNumber,
            String rejectionReason,
            String rejectionComments
    ) {
        try {
            Context context = new Context();
            context.setVariable("firstName", parentFirstName);
            context.setVariable("applicationNumber", applicationNumber);
            context.setVariable("brandName", brandName); // nombre de la plataforma/colegio
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("rejectionReason", rejectionReason);
            context.setVariable("rejectionComments", rejectionComments != null ? rejectionComments : "Se ha rechazado la solicitud por motivos administrativos.");

            // Procesar template Thymeleaf
            String htmlContent = templateEngine.process("email/rejected-application", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(parentEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("\u26A0️ Solicitud de admisión rechazada - %s", brandName));
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo de notificación de rechazo de solicitud", e);
        }
    }

    /**
     * Sends admission application submitted confirmation email to parent.
     * 
     * Creates HTML email with branded template containing:
     * - Confirmation of successful submission
     * - Application number for tracking
     * - Next steps in the admission process
     * - Timeline for review (5 business days)
     * - Contact information for inquiries
     * 
     * This email is sent immediately after the parent submits their
     * complete admission application and serves as proof of receipt.
     * 
     * @param parentEmail Email address of the parent/guardian
     * @param parentName Full name of the parent for personalization
     * @param aspirantName Full name of the student applicant
     * @param applicationNumber Unique application identifier (e.g., ADM-2025-045)
     * @param processName Name of the admission process (e.g., "Proceso de Admisión 2025")
     * @param submittedDate Formatted submission date (e.g., "20/10/2024 12:30")
     * @param institutionName Name of the educational institution
     * @param institutionEmail Contact email for the institution
     * @param institutionPhone Contact phone for the institution
     */
    @Async
    public void sendApplicationSubmittedEmail(
            String parentEmail,
            String parentName,
            String aspirantName,
            String applicationNumber,
            String processName,
            String submittedDate,
            String institutionName,
            String institutionEmail,
            String institutionPhone) {
        
        log.info("Sending application submitted confirmation email to: {}", parentEmail);

        try {
            Context context = new Context();
            context.setVariable("parentName", parentName);
            context.setVariable("aspirantName", aspirantName);
            context.setVariable("applicationNumber", applicationNumber);
            context.setVariable("processName", processName);
            context.setVariable("submittedDate", submittedDate);
            context.setVariable("institutionName", institutionName);
            context.setVariable("institutionEmail", institutionEmail);
            context.setVariable("institutionPhone", institutionPhone);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);

            String htmlContent = templateEngine.process("email/application-submitted", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(parentEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("✅ Solicitud de Admisión Recibida - %s", institutionName));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Application submitted confirmation email sent successfully to: {}", parentEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to create application submitted email for: {} - Error: {}", parentEmail, e.getMessage());
        } catch (MailException e) {
            log.error("Failed to send application submitted email to: {} - Error: {}", parentEmail, e.getMessage());
        }
    }

    /**
     * Sends email to parent requesting additional information for admission application.
     * 
     * Creates HTML email with branded template containing:
     * - Message from administrator explaining what information is needed
     * - Direct link to the admission application form
     * - Instructions on which fields need to be updated
     * - Application number for reference
     * - Contact information for support
     * 
     * This email is sent when an administrator requests additional information
     * before approving the admission application.
     * 
     * @param parentEmail Email address of the parent/guardian
     * @param parentName Full name of the parent for personalization
     * @param applicationNumber Unique application identifier (e.g., ADM-2025-045)
     * @param adminMessage Message from administrator explaining what information is needed
     * @param applicationLink Direct link to the admission application form
     */
    @Async
    public void sendAdditionalInfoRequestEmail(
            String parentEmail,
            String parentName,
            String applicationNumber,
            String adminMessage,
            String applicationLink) {
        
        log.info("Sending additional info request email to: {}", parentEmail);

        try {
            Context context = new Context();
            context.setVariable("parentName", parentName);
            context.setVariable("applicationNumber", applicationNumber);
            context.setVariable("adminMessage", adminMessage);
            context.setVariable("applicationLink", frontendUrl + applicationLink);
            context.setVariable("brandName", brandName);
            context.setVariable("supportEmail", supportEmail);

            String htmlContent = templateEngine.process("email/additional-info-request", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(parentEmail);
            helper.setFrom(fromEmail, brandName);
            helper.setSubject(String.format("📋 Información Adicional Requerida - Solicitud %s", applicationNumber));
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("Additional info request email sent successfully to: {}", parentEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to create additional info request email for: {} - Error: {}", parentEmail, e.getMessage());
        } catch (MailException e) {
            log.error("Failed to send additional info request email to: {} - Error: {}", parentEmail, e.getMessage());
        }
    }
}