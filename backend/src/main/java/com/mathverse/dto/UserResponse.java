package com.mathverse.dto;

import com.mathverse.entity.User;

/**
 * What we send back after a successful login. It has NO password field,
 * so the password never leaves the server.
 * Concepts: DTO, encapsulation, constructor.
 */
public class UserResponse {

    private final Long id;
    private final String username;
    private final String role;
    private final Long linkedStudentId;

    public UserResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole().name();
        this.linkedStudentId = user.getLinkedStudentId();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getLinkedStudentId() { return linkedStudentId; }
}
