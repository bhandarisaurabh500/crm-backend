package com.example.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // ✅ FIXED (int → Long)

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String otp;
    private LocalDateTime otpExpiry;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(nullable = false)
    private String role = "ROLE_USER";

    public User() {}

    // ================= GETTERS & SETTERS =================

    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }

    public String getUsername() { 
        return username; 
    }

    public void setUsername(String username) { 
        this.username = username; 
    }

    public String getEmail() { 
        return email; 
    }

    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getPassword() { 
        return password; 
    }

    public void setPassword(String password) { 
        this.password = password; 
    }

    public String getOtp() { 
        return otp; 
    }

    public void setOtp(String otp) { 
        this.otp = otp; 
    }

    public LocalDateTime getOtpExpiry() { 
        return otpExpiry; 
    }

    public void setOtpExpiry(LocalDateTime otpExpiry) { 
        this.otpExpiry = otpExpiry; 
    }

    public boolean isEnabled() { 
        return enabled; 
    }

    public void setEnabled(boolean enabled) { 
        this.enabled = enabled; 
    }

    public String getRole() { 
        return role; 
    }

    public void setRole(String role) { 
        this.role = role; 
    }
}
