package com.mathverse.controller;

import com.mathverse.dto.LoginRequest;
import com.mathverse.dto.RegisterRequest;
import com.mathverse.dto.UserResponse;
import com.mathverse.entity.User;
import com.mathverse.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for accounts:
 *   POST /api/register -> create a student or parent account
 *   POST /api/login    -> check username + password
 * Concepts: controller layer, REST, JSON <-> Java objects, dependency injection.
 * The controller stays thin: it only handles HTTP and calls the service.
 */
// @RestController = this class handles HTTP requests and returns JSON (not HTML pages).
@RestController
// @RequestMapping = every URL in this class starts with /api.
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // @PostMapping = handle HTTP POST. @RequestBody = convert the incoming JSON into a Java object.
    // If the data is not valid, AuthService throws IllegalArgumentException -> 400 (see GlobalExceptionHandler).
    @PostMapping("/register")
    public UserResponse register(@RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return new UserResponse(user);
    }

    // If the login is wrong, AuthService throws InvalidLoginException -> 401.
    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        User user = authService.login(request.getUsername(), request.getPassword());
        return new UserResponse(user);
    }
}
