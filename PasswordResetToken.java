package com.javabank.jwt_auth_api;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    private boolean used = false;

    public PasswordResetToken() {}

    public PasswordResetToken(String token, User user) {
        this.token      = token;
        this.user       = user;
        this.expiryDate = LocalDateTime.now().plusMinutes(30); // expires in 30 minutes
        this.used       = false;
    }

    public Long getId()                { return id; }
    public String getToken()           { return token; }
    public User getUser()              { return user; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public boolean isUsed()            { return used; }

    public void setToken(String token)             { this.token = token; }
    public void setUser(User user)                 { this.user = user; }
    public void setExpiryDate(LocalDateTime date)  { this.expiryDate = date; }
    public void setUsed(boolean used)              { this.used = used; }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiryDate);
    }
}
