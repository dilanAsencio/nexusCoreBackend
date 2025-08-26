package com.nexuscore.auth.exception;

/**
 * Exception thrown when a temporary password has been sent to user's email
 * during first login process.
 * 
 * This exception is used to indicate that the system has generated and sent
 * a temporary password to the user's email address, and they should check
 * their email to proceed with the login process.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class TemporaryPasswordSentException extends RuntimeException {

    /**
     * Constructs a new TemporaryPasswordSentException with the specified detail message.
     * 
     * @param message the detail message explaining why the temporary password was sent
     */
    public TemporaryPasswordSentException(String message) {
        super(message);
    }

    /**
     * Constructs a new TemporaryPasswordSentException with the specified detail message and cause.
     * 
     * @param message the detail message explaining why the temporary password was sent
     * @param cause   the cause of this exception
     */
    public TemporaryPasswordSentException(String message, Throwable cause) {
        super(message, cause);
    }
}