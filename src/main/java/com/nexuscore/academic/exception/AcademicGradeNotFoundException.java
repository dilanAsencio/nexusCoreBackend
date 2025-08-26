package com.nexuscore.academic.exception;

import java.util.UUID;

/**
 * Exception thrown when an academic grade is not found
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class AcademicGradeNotFoundException extends RuntimeException {

    private final UUID gradeId;

    public AcademicGradeNotFoundException(UUID gradeId) {
        super("Grado académico no encontrado con ID: " + gradeId);
        this.gradeId = gradeId;
    }

    public AcademicGradeNotFoundException(UUID gradeId, String message) {
        super(message);
        this.gradeId = gradeId;
    }

    public AcademicGradeNotFoundException(UUID gradeId, String message, Throwable cause) {
        super(message, cause);
        this.gradeId = gradeId;
    }

    public UUID getGradeId() {
        return gradeId;
    }
}
