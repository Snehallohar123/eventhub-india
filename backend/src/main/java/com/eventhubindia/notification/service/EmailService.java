package com.eventhubindia.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Wraps Spring Mail. Requires spring.mail.* (host/port/username/password)
 * in application-dev.yml — for local dev, a free option is Gmail SMTP with
 * an App Password, or a service like Mailtrap for a fake inbox that never
 * sends real email. Until configured (app.mail.enabled=false by default),
 * sends are logged and skipped rather than crashing the calling code —
 * notifications are best-effort side effects, not something that should
 * fail a booking/payment action.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@eventhubindia.com}")
    private String fromAddress;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    public void send(String toEmail, String subject, String body) {
        if (!enabled) {
            log.info("[EMAIL disabled - app.mail.enabled=false] would send to {}: {}", toEmail, subject);
            return;
        }
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Skipping email send - recipient has no email address on file");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
        }
    }
}
