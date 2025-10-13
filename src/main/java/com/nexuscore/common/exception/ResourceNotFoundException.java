package com.nexuscore.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for not found resources.
 * HTTP status is determined dynamically from the ErrorCode enum.
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceType;
    private final String resourceId;
    private final ErrorCode errorCode;
    
    /**
     * Basic constructor with message and error code.
     */
    public ResourceNotFoundException(String message, ErrorCode errorCode) {
        super(message);
        this.resourceType = null;
        this.resourceId = null;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with message, cause, and error code.
     */
    public ResourceNotFoundException(String message, Throwable cause, ErrorCode errorCode) {
        super(message, cause);
        this.resourceType = null;
        this.resourceId = null;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with resource type, ID, and error code.
     */
    public ResourceNotFoundException(String resourceType, String resourceId, ErrorCode errorCode) {
        super(String.format("%s not found with ID: %s", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with resource type, ID, custom message, and error code.
     */
    public ResourceNotFoundException(String resourceType, String resourceId, String customMessage, ErrorCode errorCode) {
        super(customMessage);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.errorCode = errorCode;
    }
    
    // Static factory methods for common cases
    
    /**
     * Creates an exception for Campus not found.
     */
    public static ResourceNotFoundException campus(String campusId) {
        return new ResourceNotFoundException("Campus", campusId, ErrorCode.CAMPUS_002);
    }
    
    /**
     * Creates an exception for Branch not found.
     */
    public static ResourceNotFoundException branch(String branchId) {
        return new ResourceNotFoundException("Campus Branch", branchId, ErrorCode.NOT_FOUND);
    }
    
    /**
     * Creates an exception for User not found.
     */
    public static ResourceNotFoundException user(String userId) {
        return new ResourceNotFoundException("User", userId, ErrorCode.PERSON_002);
    }
    
    /**
     * Creates an exception for Tenant not found.
     */
    public static ResourceNotFoundException tenant(String tenantId) {
        return new ResourceNotFoundException("Tenant", tenantId, ErrorCode.TENANT_003);
    }
    
    /**
     * Creates an exception for Grade not found.
     */
    public static ResourceNotFoundException grade(String gradeId) {
        return new ResourceNotFoundException("Grade", gradeId, ErrorCode.GRADE_002);
    }
    
    /**
     * Creates an exception for Person not found.
     */
    public static ResourceNotFoundException person(String personId) {
        return new ResourceNotFoundException("Person", personId, ErrorCode.PERSON_002);
    }
    
    // Getters
    
    public String getResourceType() {
        return resourceType;
    }
    
    public String getResourceId() {
        return resourceId;
    }
    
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