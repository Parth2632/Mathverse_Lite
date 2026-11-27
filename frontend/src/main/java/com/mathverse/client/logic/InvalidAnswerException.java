package com.mathverse.client.logic;

/**
 * Thrown when the typed answer is empty or not a whole number.
 * Concept: custom CHECKED exception (extends Exception), so the caller is forced
 * by the compiler to handle it with try/catch.
 */
public class InvalidAnswerException extends Exception {

    public InvalidAnswerException(String message) {
        super(message);
    }
}
