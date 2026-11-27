package com.mathverse.service;

import com.mathverse.dto.RegisterRequest;
import com.mathverse.entity.Role;
import com.mathverse.entity.User;
import com.mathverse.exception.InvalidLoginException;
import com.mathverse.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Business logic for signing up and logging in.
 * Concepts: service layer, constructor dependency injection, validation, throwing exceptions.
 */
// @Service = marks this as a business-logic component. Spring creates it and injects it where needed.
@Service
public class AuthService {

    private final UserRepository userRepository;

    // Constructor injection: Spring passes the UserRepository in automatically.
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(clean(username));

        // Plain-text comparison to keep it simple.
        // A real app would compare HASHED passwords using Spring Security.
        if (user == null || !user.getPassword().equals(password)) {
            throw new InvalidLoginException("Wrong username or password");
        }
        return user;
    }

    /** Creates a new student, or a parent linked to an existing student. */
    public User register(RegisterRequest request) {
        String username = clean(request.getUsername());
        String password = request.getPassword();

        // ----- validation: IllegalArgumentException becomes HTTP 400 with this message -----
        if (username.length() < 3 || username.length() > 20) {
            throw new IllegalArgumentException("Username must be 3 to 20 characters.");
        }
        if (!username.matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException("Username can only use letters, numbers, - and _.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }

        if ("PARENT".equals(request.getRole())) {
            User child = userRepository.findByUsername(clean(request.getChildUsername()));
            if (child == null || child.getRole() != Role.STUDENT) {
                throw new IllegalArgumentException("No student account called '" + request.getChildUsername()
                        + "'. Create the child's account first.");
            }
            return userRepository.save(new User(username, password, Role.PARENT, child.getId()));
        }
        return userRepository.save(new User(username, password, Role.STUDENT, null));
    }

    // Usernames are stored lower-case without spaces, so "Alex " and "alex" are the same account.
    private String clean(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }
}
