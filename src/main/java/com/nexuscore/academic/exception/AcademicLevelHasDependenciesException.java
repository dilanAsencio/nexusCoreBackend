package com.nexuscore.academic.exception;

import com.nexuscore.common.exception.BusinessException;

import java.util.UUID;

/**
 * Exception thrown when an academic level has dependencies that prevent deletion.
 * This includes academic grades, students, or other related entities.
 */
public class AcademicLevelHasDependenciesException extends BusinessException {

    public AcademicLevelHasDependenciesException(String message) {
        super(message);
    }

    public AcademicLevelHasDependenciesException(UUID academicLevelId, String dependencyType, Long count) {
        super(String.format("Cannot delete academic level with ID %s because it has %d %s associated", 
                academicLevelId, count, dependencyType));
    }

    public AcademicLevelHasDependenciesException(UUID academicLevelId, String dependencyType) {
        super(String.format("Cannot delete academic level with ID %s because it has %s associated", 
                academicLevelId, dependencyType));
    }

    public AcademicLevelHasDependenciesException(String code, UUID tenantId, String dependencyType, Long count) {
        super(String.format("Cannot delete academic level with code %s (tenant: %s) because it has %d %s associated", 
                code, tenantId, count, dependencyType));
    }
}
