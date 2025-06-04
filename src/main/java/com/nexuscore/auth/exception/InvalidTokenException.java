package com.nexuscore.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a JWT token or other security token is invalid.
 * 
 * This exception is thrown when:
 * - JWT token is malformed or corrupted
 * - Token has expired
 * - Token signature is invalid
 * - Refresh token is not found or expired
 * - Password reset token is invalid or expired
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidTokenException extends RuntimeException {

    private final String tokenType;

    /**
     * Creates exception with default message
     */
    public InvalidTokenException() {
        super("Invalid or expired token");
        this.tokenType = "unknown";
    }

    /**
     * Creates exception with custom message
     * 
     * @param message Custom error message
     */
    public InvalidTokenException(String message) {
        super(message);
        this.tokenType = "unknown";
    }

    /**
     * Creates exception with token type information
     * 
     * @param message Custom error message
     * @param tokenType Type of token that was invalid (e.g., "JWT", "refresh", "reset")
     */
    public InvalidTokenException(String message, String tokenType) {
        super(message);
        this.tokenType = tokenType;
    }

    /**
     * Creates exception with custom message and cause
     * 
     * @param message Custom error message
     * @param cause Root cause of the exception
     */
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
        this.tokenType = "unknown";
    }

    /**
     * Creates exception with full details
     * 
     * @param message Custom error message
     * @param tokenType Type of token that was invalid
     * @param cause Root cause of the exception
     */
    public InvalidTokenException(String message, String tokenType, Throwable cause) {
        super(message, cause);
        this.tokenType = tokenType;
    }

    /**
     * Gets the type of token that was invalid
     * 
     * @return Token type
     */
    public String getTokenType() {
        return tokenType;
    }
}