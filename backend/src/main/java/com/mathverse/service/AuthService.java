package com.mathverse.service;

import com.mathverse.entity.User;
import com.mathverse.exception.InvalidLoginException;
import com.mathverse.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Business logic for logging in.
 * Concepts: service layer, constructor dependency injection, throwing a custom exception.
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
        User user = userRepository.findByUsername(username);

        // Plain-text comparison to keep it simple.
        // A real app would compare HASHED passwords using Spring Security.
        if (user == null || !user.getPassword().equals(password)) {
            throw new InvalidLoginException("Wrong username or password");
        }
        return user;
    }
}
