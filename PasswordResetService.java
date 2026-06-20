package com.javabank.jwt_auth_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ── Forgot Password — Generate token & send email ─────────────────────────
    @Transactional
    public String processForgotPassword(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("No account found with email: " + email));

        // Delete any existing tokens for this user
        tokenRepository.deleteByUser(user);

        // Generate secure random token
        String token = UUID.randomUUID().toString();

        // Save token to DB
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        tokenRepository.save(resetToken);

        // Send email
        emailService.sendPasswordResetEmail(user.getEmail(), token);

        return "Password reset email sent to: " + email;
    }

    // ── Reset Password — Validate token & update password ────────────────────
    @Transactional
    public String processResetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> optToken = tokenRepository.findByToken(token);

        if (optToken.isEmpty()) {
            throw new RuntimeException("Invalid password reset token.");
        }

        PasswordResetToken resetToken = optToken.get();

        // Check if token is expired
        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new RuntimeException("Password reset token has expired. Please request a new one.");
        }

        // Check if token already used
        if (resetToken.isUsed()) {
            throw new RuntimeException("Password reset token has already been used.");
        }

        // Update password
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Mark token as used
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        return "Password reset successfully. You can now login with your new password.";
    }

    // ── Validate Token ────────────────────────────────────────────────────────
    public boolean validateToken(String token) {
        Optional<PasswordResetToken> optToken = tokenRepository.findByToken(token);
        if (optToken.isEmpty()) return false;
        PasswordResetToken resetToken = optToken.get();
        return !resetToken.isExpired() && !resetToken.isUsed();
    }
}
