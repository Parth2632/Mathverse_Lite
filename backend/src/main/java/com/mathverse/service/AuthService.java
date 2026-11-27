package com.mathverse.service;

import com.mathverse.dto.RegisterRequest;
import com.mathverse.entity.Role;
import com.mathverse.entity.User;
import com.mathverse.exception.InvalidLoginException;
import com.mathverse.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Business logic for signing up and logging in.
 * Concepts: service layer, constructor dependency injection, validation, throwing exceptions,
 * password hashing (BCrypt): only the HASH of a password is stored, never the password itself.
 */
// @Service = marks this as a business-logic component. Spring creates it and injects it where needed.
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection: Spring passes in the repository and the BCrypt encoder (see PasswordConfig).
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(clean(username));
        if (user == null || password == null || !passwordMatches(user, password)) {
            throw new InvalidLoginException("Wrong username or password");
        }
        return user;
    }

    /**
     * Checks a password against the stored BCrypt hash.
     * Accounts created before hashing was added still hold plain text: if that matches,
     * we replace it with a hash now ("upgrade on login"), so no account is lost.
     */
    private boolean passwordMatches(User user, String password) {
        String stored = user.getPassword();
        if (isHash(stored)) {
            return passwordEncoder.matches(password, stored); // hashes the attempt and compares
        }
        if (stored.equals(password)) {
            user.setPassword(passwordEncoder.encode(password)); // old plain-text account: upgrade it
            userRepository.save(user);
            return true;
        }
        return false;
    }

    // BCrypt hashes always start with "$2a$", "$2b$" or "$2y$".
    private boolean isHash(String stored) {
        return stored != null && stored.startsWith("$2");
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

        String hash = passwordEncoder.encode(password); // store only the hash
        if ("PARENT".equals(request.getRole())) {
            User child = userRepository.findByUsername(clean(request.getChildUsername()));
            if (child == null || child.getRole() != Role.STUDENT) {
                throw new IllegalArgumentException("No student account called '" + request.getChildUsername()
                        + "'. Create the child's account first.");
            }
            return userRepository.save(new User(username, hash, Role.PARENT, child.getId()));
        }
        return userRepository.save(new User(username, hash, Role.STUDENT, null));
    }

    // Usernames are stored lower-case without spaces, so "Alex " and "alex" are the same account.
    private String clean(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }
}
