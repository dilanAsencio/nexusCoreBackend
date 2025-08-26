package com.nexuscore.academic.exception;

import com.nexuscore.common.exception.BusinessException;

import java.util.UUID;

/**
 * Exception thrown when there are duplicate academic levels.
 * This includes duplicate codes or grade orders within the same tenant.
 */
public class DuplicateAcademicLevelException extends BusinessException {

    public DuplicateAcademicLevelException(String message) {
        super(message);
    }

    public DuplicateAcademicLevelException(String code, UUID tenantId) {
        super(String.format("Academic level with code '%s' already exists for this institution", code));
    }

    public DuplicateAcademicLevelException(Integer gradeOrder, UUID tenantId) {
        super(String.format("Academic level with grade order '%d' already exists for this institution", gradeOrder));
    }

    public DuplicateAcademicLevelException(String code, Integer gradeOrder, UUID tenantId) {
        super(String.format("Academic level with code '%s' and grade order '%d' already exists for this institution", 
                code, gradeOrder));
    }

    public DuplicateAcademicLevelException(String code, UUID tenantId, UUID existingId) {
        super(String.format("Academic level with code '%s' already exists (ID: %s) for this institution", 
                code, existingId));
    }

    public DuplicateAcademicLevelException(Integer gradeOrder, UUID tenantId, UUID existingId) {
        super(String.format("Academic level with grade order '%d' already exists (ID: %s) for this institution", 
                gradeOrder, existingId));
    }
}
