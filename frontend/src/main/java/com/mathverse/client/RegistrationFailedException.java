package com.mathverse.client;

/**
 * Thrown by ApiClient.register() when the server refuses the sign-up
 * (e.g. "That username is already taken."). The message comes from the server.
 * Concept: custom checked exception that carries an error message across layers.
 */
public class RegistrationFailedException extends Exception {

    public RegistrationFailedException(String message) {
        super(message);
    }
}
