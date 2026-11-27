package com.mathverse.client.logic;

/**
 * Thrown when the student tries to use a power-up (50-50 or Hint) that is used up.
 * Concept: custom CHECKED exception (extends Exception), so the caller is forced
 * by the compiler to handle it with try/catch.
 */
public class PowerUpUnavailableException extends Exception {

    public PowerUpUnavailableException(String message) {
        super(message);
    }
}
