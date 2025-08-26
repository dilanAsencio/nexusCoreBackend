package com.nexuscore.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when user provides invalid credentials during authentication.
 * 
 * This exception is thrown when:
 * - Username/email does not exist
 * - Password is incorrect
 * - User account is not found
 * 
 * For security reasons, the exact cause should not be revealed to prevent
 * username enumeration attacks.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidCredentialsException extends RuntimeException {

    /**
     * Creates exception with default message
     */
    public InvalidCredentialsException() {
        super("Invalid username or password");
    }

    /**
     * Creates exception with custom message
     * 
     * @param message Custom error message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }

    /**
     * Creates exception with custom message and cause
     * 
     * @param message Custom error message
     * @param cause Root cause of the exception
     */
    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }
}