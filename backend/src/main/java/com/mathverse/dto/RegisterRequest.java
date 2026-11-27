package com.mathverse.dto;

/**
 * The JSON body sent to POST /api/register, e.g.
 * {"username":"sam","password":"abcd","role":"STUDENT"}  or
 * {"username":"sams-mum","password":"abcd","role":"PARENT","childUsername":"sam"}
 * Concept: DTO.
 */
public class RegisterRequest {

    private String username;
    private String password;
    private String role;           // "STUDENT" or "PARENT"
    private String childUsername;  // only for parents: the child's username to link to

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getChildUsername() { return childUsername; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setChildUsername(String childUsername) { this.childUsername = childUsername; }
}
