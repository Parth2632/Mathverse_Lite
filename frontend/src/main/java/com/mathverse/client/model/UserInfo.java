package com.mathverse.client.model;

/**
 * The logged-in user, filled from the JSON returned by POST /api/login.
 * Concepts: encapsulation; Jackson uses the empty constructor + setters to fill it.
 */
public class UserInfo {

    private Long id;
    private String username;
    private String role;            // "STUDENT" or "PARENT"
    private Long linkedStudentId;   // only for parents

    public UserInfo() {
    }

    public boolean isParent() {
        return "PARENT".equals(role);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getLinkedStudentId() { return linkedStudentId; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
    public void setLinkedStudentId(Long linkedStudentId) { this.linkedStudentId = linkedStudentId; }
}
