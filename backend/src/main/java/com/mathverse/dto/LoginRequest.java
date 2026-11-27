package com.mathverse.dto;

/**
 * The JSON body sent to POST /api/login, e.g. {"username":"alex","password":"1234"}.
 * Concept: DTO (Data Transfer Object) - a simple class that only carries data.
 */
public class LoginRequest {

    private String username;
    private String password;

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
}
