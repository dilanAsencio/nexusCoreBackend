package com.nexuscore.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for business logic errors.
 * HTTP status is determined dynamically from the ErrorCode enum.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    
    /**
     * Basic constructor with message.
     */
    public BusinessException(String message) {
        super(message);
        this.errorCode = ErrorCode.VALIDATION_001;
    }
    
    /**
     * Constructor with message and cause.
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = ErrorCode.VALIDATION_001;
    }
    
    /**
     * Constructor with message and error code.
     */
    public BusinessException(String message, ErrorCode errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * Full constructor with message, cause, and error code.
     */
    public BusinessException(String message, Throwable cause, ErrorCode errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    
    /**
     * Creates a BusinessException for conflicts (HTTP 409).
     */
    public static BusinessException conflict(String message) {
        return new BusinessException(message, ErrorCode.TENANT_001);
    }
    
    /**
     * Creates a BusinessException for validations (HTTP 400).
     */
    public static BusinessException validation(String message) {
        return new BusinessException(message, ErrorCode.VALIDATION_001);
    }
    
    /**
     * Creates a BusinessException for not found resources (HTTP 404).
     */
    public static BusinessException notFound(String message) {
        return new BusinessException(message, ErrorCode.NOT_FOUND);
    }
        
    /**
     * Creates a BusinessException when a campus with the given code already exists.
     */
    public static BusinessException campusAlreadyExists(String code) {
        return new BusinessException(
            String.format("El campus con el código '%s' ya existe", code),
            ErrorCode.CAMPUS_001
        );
    }
    
    /**
     * Creates a BusinessException when a campus is not found.
     */
    public static BusinessException campusNotFound(String id) {
        return new BusinessException(
            String.format("Campus con ID '%s' no encontrado", id),
            ErrorCode.CAMPUS_002
        );
    }
    
    /**
     * Creates a BusinessException when a grade with the given code already exists.
     */
    public static BusinessException gradeAlreadyExists(String code) {
        return new BusinessException(
            String.format("El grado con el código '%s' ya existe", code),
            ErrorCode.GRADE_001
        );
    }
    
    /**
     * Creates a BusinessException when a grade is not found.
     */
    public static BusinessException gradeNotFound(String id) {
        return new BusinessException(
            String.format("Grado con ID '%s' no encontrado", id),
            ErrorCode.GRADE_002
        );
    }
    
    /**
     * Creates a BusinessException when a tenant with the given subdomain already exists.
     */
    public static BusinessException tenantAlreadyExists(String subdomain) {
        return new BusinessException(
            String.format("El colegio con el subdominio '%s' ya existe", subdomain),
            ErrorCode.TENANT_001
        );
    }
    
    // Getters
    
    /**
     * Returns the ErrorCode enum value.
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    
    /**
     * Returns the error code as a String.
     */
    public String getErrorCodeString() {
        return errorCode.getCode();
    }
    
    /**
     * Returns the HTTP status from the ErrorCode.
     */
    public HttpStatus getHttpStatus() {
        return errorCode.getHttpStatus();
    }
}