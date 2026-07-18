package com.ayoub.auth.service;

import com.ayoub.auth.entity.PasswordResetToken;
import com.ayoub.auth.entity.User;
import com.ayoub.auth.repository.PasswordResetTokenRepository;
import com.ayoub.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public void forgotPassword(String email) {
        String cleanEmail = email != null ? email.trim() : "";
        System.out.println("DEBUG: forgotPassword called with email: [" + cleanEmail + "]");

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> {
                    try {
                        var allEmails = userRepository.findAll().stream().map(User::getEmail).toList();
                        System.out.println("DEBUG: Email '" + cleanEmail + "' not found. Registered emails in database: " + allEmails);
                    } catch (Exception ex) {
                        System.err.println("DEBUG: Could not list emails: " + ex.getMessage());
                    }
                    return new RuntimeException("Email not found");
                });

        // Generate a new random 8-character password
        String newPassword = UUID.randomUUID().toString().substring(0, 8);

        // Update the user's password in the database after hashing it
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Send the new password via email
        emailService.sendNewPasswordEmail(email, newPassword);
    }

    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        tokenRepository.delete(resetToken);
    }
}