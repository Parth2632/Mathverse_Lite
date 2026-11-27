package com.mathverse.entity;

import com.mathverse.model.Badge;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

/**
 * A user of the app (a student or a parent). Each object = one row in the "app_users" table.
 * Concepts: ORM with JPA, encapsulation (private fields + getters/setters), constructors, collections.
 */
// @Entity = this class is mapped to a database table by JPA/Hibernate.
@Entity
// @Table = choose the table name ("user" is a reserved word in H2, so we use "app_users").
@Table(name = "app_users")
public class User {

    // @Id = primary key. @GeneratedValue = the database creates the id number for us.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(unique = true) = the DATABASE refuses two users with the same username.
    // Usernames are stored in lower case, so "Alex" and "alex" count as the same name.
    // This matters because parents link to a child by username.
    @Column(unique = true, nullable = false)
    private String username;

    // NOTE: plain text only to keep the project simple.
    // A real app would HASH passwords (e.g. BCrypt) and use Spring Security.
    private String password;

    // @Enumerated(STRING) = store the enum as text ("STUDENT") instead of a number.
    @Enumerated(EnumType.STRING)
    private Role role;

    // Only used by parents: the id of their child's account.
    private Long linkedStudentId;

    // Total experience points earned in the game (students only).
    private int xp;

    // @ElementCollection = a simple collection stored in its own small table (user_badges).
    // EAGER = load the badges together with the user.
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<Badge> badges = new HashSet<>();

    // JPA needs an empty constructor to create objects when reading rows.
    public User() {
    }

    public User(String username, String password, Role role, Long linkedStudentId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.linkedStudentId = linkedStudentId;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public Long getLinkedStudentId() { return linkedStudentId; }
    public int getXp() { return xp; }
    public Set<Badge> getBadges() { return badges; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(Role role) { this.role = role; }
    public void setLinkedStudentId(Long linkedStudentId) { this.linkedStudentId = linkedStudentId; }
    public void setXp(int xp) { this.xp = xp; }
    public void setBadges(Set<Badge> badges) { this.badges = badges; }
}
