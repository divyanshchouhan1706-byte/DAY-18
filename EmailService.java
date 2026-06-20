package com.javabank.jwt_auth_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // ── Send Password Reset Email ─────────────────────────────────────────────
    public void sendPasswordResetEmail(String toEmail, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("JavaBank — Password Reset Request");
        message.setText(
            "Hello,\n\n" +
            "You requested a password reset for your JavaBank account.\n\n" +
            "Use this token to reset your password:\n\n" +
            "Token: " + token + "\n\n" +
            "This token is valid for 30 minutes only.\n\n" +
            "If you did not request a password reset, please ignore this email.\n\n" +
            "Regards,\nJavaBank Team"
        );
        mailSender.send(message);
    }

    // ── Send General Email ────────────────────────────────────────────────────
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
