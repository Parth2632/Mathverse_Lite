package com.mathverse.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Turns exceptions thrown anywhere in the controllers into clean JSON error responses.
 * Concepts: exception handling, HTTP status codes, collections (Map).
 */
// @RestControllerAdvice = this class watches ALL controllers and handles their exceptions.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // @ExceptionHandler = run this method when an InvalidLoginException is thrown.
    @ExceptionHandler(InvalidLoginException.class)
    public ResponseEntity<Map<String, String>> handleInvalidLogin(InvalidLoginException ex) {
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage()); // 401
    }

    // Used when the client sends bad data (e.g. total = 0).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadInput(IllegalArgumentException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage()); // 400
    }

    private ResponseEntity<Map<String, String>> buildError(HttpStatus status, String message) {
        Map<String, String> body = new HashMap<>();
        body.put("error", message);
        return ResponseEntity.status(status).body(body);
    }
}
