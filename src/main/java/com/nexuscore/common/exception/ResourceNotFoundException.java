package com.nexuscore.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for not found resources.
 * Automatically mapped to HTTP 404 (Not Found).
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceType;
    private final String resourceId;
    
    /**
     * Basic constructor with message.
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceType = null;
        this.resourceId = null;
    }
    
    /**
     * Constructor with message and cause.
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.resourceType = null;
        this.resourceId = null;
    }
    
    /**
     * Constructor with resource type and ID.
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(String.format("%s not found with ID: %s", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    
    /**
     * Constructor with resource type, ID, and custom message.
     */
    public ResourceNotFoundException(String resourceType, String resourceId, String customMessage) {
        super(customMessage);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    
    // Static methods for common cases
    
    /**
     * Creates an exception for Campus not found.
     */
    public static ResourceNotFoundException campus(String campusId) {
        return new ResourceNotFoundException("Campus", campusId);
    }
    
    /**
     * Creates an exception for Branch not found.
     */
    public static ResourceNotFoundException branch(String branchId) {
        return new ResourceNotFoundException("Campus Branch", branchId);
    }
    
    /**
     * Creates an exception for User not found.
     */
    public static ResourceNotFoundException user(String userId) {
        return new ResourceNotFoundException("User", userId);
    }
    
    /**
     * Creates an exception for Tenant not found.
     */
    public static ResourceNotFoundException tenant(String tenantId) {
        return new ResourceNotFoundException("Tenant", tenantId);
    }
    
    // Getters
    
    public String getResourceType() {
        return resourceType;
    }
    
    public String getResourceId() {
        return resourceId;
    }
}