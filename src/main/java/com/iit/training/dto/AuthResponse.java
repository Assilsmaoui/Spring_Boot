// com.ilt.training.dto.AuthResponse.java
package com.iit.training.dto;

public class AuthResponse {
    private String username;
    private String email;
    private String role;
    private String token;
    private String message;
    private boolean success;
    
    // Constructeurs
    public AuthResponse() {}
    
    public AuthResponse(String username, String email, String role, String token, String message, boolean success) {
        this.username = username;
        this.email = email;
        this.role = role;
        this.token = token;
        this.message = message;
        this.success = success;
    }
    
    // Getters et Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}