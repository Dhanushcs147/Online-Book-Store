package com.bookstore.model;

import java.time.LocalDateTime;

public class User {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String role;
    private LocalDateTime createdAt;

    public User() {}

    public User(Long id, String name, String email, String password,
                String role, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()                { return id; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public String getPassword()        { return password; }
    public String getRole()            { return role; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                     { this.id = id; }
    public void setName(String name)               { this.name = name; }
    public void setEmail(String email)             { this.email = email; }
    public void setPassword(String password)       { this.password = password; }
    public void setRole(String role)               { this.role = role; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
}
