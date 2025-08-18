package com.nexuscore.academic.exception;

import com.nexuscore.common.exception.ResourceNotFoundException;

import java.util.UUID;

/**
 * Exception thrown when an academic level is not found.
 * Extends ResourceNotFoundException for consistent error handling.
 */
public class AcademicLevelNotFoundException extends ResourceNotFoundException {

    public AcademicLevelNotFoundException(String message) {
        super(message);
    }

    public AcademicLevelNotFoundException(UUID academicLevelId) {
        super("Academic level not found with ID: " + academicLevelId);
    }

    public AcademicLevelNotFoundException(String code, UUID tenantId) {
        super("Academic level not found with code: " + code + " for tenant: " + tenantId);
    }

    public AcademicLevelNotFoundException(Integer gradeOrder, UUID tenantId) {
        super("Academic level not found with grade order: " + gradeOrder + " for tenant: " + tenantId);
    }
}
