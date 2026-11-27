package com.mathverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the backend. Starts the embedded web server and Spring.
 * Concept: Spring Boot auto-configuration.
 */
// @SpringBootApplication = scan this package for components + auto-configure Spring (web, JPA, H2).
@SpringBootApplication
public class MathVerseApplication {

    public static void main(String[] args) {
        SpringApplication.run(MathVerseApplication.class, args);
    }
}
