package com.ayoub.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendResetPasswordEmail(String email, String token) {

        String resetLink =
                "http://localhost:5173/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Reset Password");
        message.setText(
                "Hello,\n\n" +
                        "Click the link below to reset your password:\n\n" +
                        resetLink +
                        "\n\nThis link expires in 30 minutes."
        );

        mailSender.send(message);
    }

    public void sendNewPasswordEmail(String email, String newPassword) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Your New Password");
        message.setText(
                "Hello,\n\n" +
                        "Your password has been reset. Your new temporary password is:\n\n" +
                        newPassword +
                        "\n\nPlease login using this password and change it as soon as possible."
        );

        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("DEBUG: Failed to send email via SMTP: " + e.getMessage());
            throw new RuntimeException("SMTP Mail server error: " + e.getMessage() + ". (Please check your spring.mail configuration in application.properties)");
        }
    }
}