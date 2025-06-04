package com.nexuscore.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.ArrayList;

/**
 * Exception thrown when password validation fails.
 * 
 * This exception is thrown when:
 * - Password doesn't meet complexity requirements
 * - Password is too short or too long
 * - Password confirmation doesn't match
 * - Password is the same as current password
 * - Password contains forbidden patterns
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PasswordValidationException extends RuntimeException {

    private final List<String> validationErrors;

    /**
     * Creates exception with single validation error
     * 
     * @param message Validation error message
     */
    public PasswordValidationException(String message) {
        super(message);
        this.validationErrors = new ArrayList<>();
        this.validationErrors.add(message);
    }

    /**
     * Creates exception with multiple validation errors
     * 
     * @param validationErrors List of validation error messages
     */
    public PasswordValidationException(List<String> validationErrors) {
        super(String.join("; ", validationErrors));
        this.validationErrors = new ArrayList<>(validationErrors);
    }

    /**
     * Creates exception with custom message and cause
     * 
     * @param message Custom error message
     * @param cause Root cause of the exception
     */
    public PasswordValidationException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = new ArrayList<>();
        this.validationErrors.add(message);
    }

    /**
     * Gets all validation errors
     * 
     * @return List of validation error messages
     */
    public List<String> getValidationErrors() {
        return new ArrayList<>(validationErrors);
    }

    /**
     * Adds a validation error to the list
     * 
     * @param error Validation error message to add
     */
    public void addValidationError(String error) {
        this.validationErrors.add(error);
    }

    /**
     * Checks if there are validation errors
     * 
     * @return true if there are validation errors, false otherwise
     */
    public boolean hasValidationErrors() {
        return !validationErrors.isEmpty();
    }

    /**
     * Gets the number of validation errors
     * 
     * @return Number of validation errors
     */
    public int getValidationErrorCount() {
        return validationErrors.size();
    }
}