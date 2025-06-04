package com.nexuscore.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when attempting to authenticate with a locked account.
 * 
 * Accounts are typically locked after multiple failed login attempts
 * for security purposes. The lockout is usually temporary.
 */
@ResponseStatus(HttpStatus.LOCKED)
public class AccountLockedException extends RuntimeException {

    private final int lockoutDurationMinutes;
    private final int failedAttempts;

    /**
     * Creates exception with default message
     */
    public AccountLockedException() {
        super("Account is temporarily locked due to failed login attempts");
        this.lockoutDurationMinutes = 0;
        this.failedAttempts = 0;
    }

    /**
     * Creates exception with custom message
     * 
     * @param message Custom error message
     */
    public AccountLockedException(String message) {
        super(message);
        this.lockoutDurationMinutes = 0;
        this.failedAttempts = 0;
    }

    /**
     * Creates exception with lockout details
     * 
     * @param message Custom error message
     * @param lockoutDurationMinutes Duration of lockout in minutes
     * @param failedAttempts Number of failed attempts that caused lockout
     */
    public AccountLockedException(String message, int lockoutDurationMinutes, int failedAttempts) {
        super(message);
        this.lockoutDurationMinutes = lockoutDurationMinutes;
        this.failedAttempts = failedAttempts;
    }

    /**
     * Creates exception with custom message and cause
     * 
     * @param message Custom error message
     * @param cause Root cause of the exception
     */
    public AccountLockedException(String message, Throwable cause) {
        super(message, cause);
        this.lockoutDurationMinutes = 0;
        this.failedAttempts = 0;
    }

    /**
     * Gets the lockout duration in minutes
     * 
     * @return Lockout duration in minutes
     */
    public int getLockoutDurationMinutes() {
        return lockoutDurationMinutes;
    }

    /**
     * Gets the number of failed attempts that caused the lockout
     * 
     * @return Number of failed attempts
     */
    public int getFailedAttempts() {
        return failedAttempts;
    }
}