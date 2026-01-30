package com.example.entity;

public class UserDTO {

    private Long id;   // ✅ FIXED
    private String username;
    private String email;
    private String role;

    public UserDTO(Long id, String username, String email, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    // getters only
    public Long getId() { 
        return id; 
    }

    public String getUsername() { 
        return username; 
    }

    public String getEmail() { 
        return email; 
    }

    public String getRole() { 
        return role; 
    }
}
