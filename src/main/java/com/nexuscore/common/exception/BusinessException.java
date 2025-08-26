package com.nexuscore.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for business logic errors.
 * Automatically mapped to HTTP 400 (Bad Request) or 409 (Conflict) depending on the context.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus httpStatus;
    
    /**
     * Basic constructor with message.
     */
    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }
    
    /**
     * Constructor with message and cause.
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "BUSINESS_ERROR";
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }
    
    /**
     * Constructor with message, error code, and HTTP status.
     */
    public BusinessException(String message, String errorCode, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    
    /**
     * Full constructor.
     */
    public BusinessException(String message, Throwable cause, String errorCode, HttpStatus httpStatus) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    
    // Specific constructors for common cases
    
    /**
     * Creates a BusinessException for conflicts (HTTP 409).
     */
    public static BusinessException conflict(String message) {
        return new BusinessException(message, "CONFLICT", HttpStatus.CONFLICT);
    }
    
    /**
     * Creates a BusinessException for validations (HTTP 400).
     */
    public static BusinessException validation(String message) {
        return new BusinessException(message, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Creates a BusinessException for not found resources (HTTP 404).
     */
    public static BusinessException notFound(String message) {
        return new BusinessException(message, "NOT_FOUND", HttpStatus.NOT_FOUND);
    }
    
    // Getters
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}