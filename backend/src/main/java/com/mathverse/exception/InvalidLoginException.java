package com.mathverse.exception;

/**
 * Thrown when the username or password is wrong.
 * Concept: custom exception. It extends RuntimeException, so it is "unchecked"
 * (methods do not have to declare it with "throws").
 */
public class InvalidLoginException extends RuntimeException {

    public InvalidLoginException(String message) {
        super(message); // pass the message to the parent Exception class
    }
}
