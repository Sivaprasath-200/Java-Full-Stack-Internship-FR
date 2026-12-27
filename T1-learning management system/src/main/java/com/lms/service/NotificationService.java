package com.lms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    public void sendEnrollmentConfirmation(String toEmail, String studentName, String courseTitle) {
        if (!mailEnabled) {
            log.info("Mail disabled. Skipping enrollment email to {} for course {}", toEmail, courseTitle);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("LEARNHUB: Enrolled in " + courseTitle);
            message.setText("Hi " + studentName + ",\n\nYou have successfully enrolled in \"" + courseTitle
                    + "\". Start learning on LEARNHUB!\n\nBest regards,\nLEARNHUB Team");
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", toEmail, ex.getMessage());
        }
    }
}
