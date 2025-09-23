package com.nexuscore.publiccontent.exception;

/**
 * Base exception for public API operations.
 * <p>
 * Provides a common base class for all public API related exceptions.
 * This allows for centralized exception handling and consistent error
 * responses across public endpoints.
 * </p>
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class PublicApiException extends RuntimeException {
    
    /**
     * Constructs a new PublicApiException with the specified detail message.
     *
     * @param message the detail message
     */
    public PublicApiException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new PublicApiException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public PublicApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
