package com.firstword.backend.dto;

import jakarta.validation.constraints.Email;

public class AuthRequest {
    private String handle;
    
    @Email
    private String email;
    
    private String phoneNumber;

    // Constructors
    public AuthRequest() {}

    // Getters and Setters
    public String getHandle() {
        return handle;
    }

    public void setHandle(String handle) {
        this.handle = handle;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
