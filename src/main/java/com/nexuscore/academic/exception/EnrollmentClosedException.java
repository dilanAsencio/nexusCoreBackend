package com.nexuscore.academic.exception;

import java.util.UUID;

/**
 * Exception thrown when enrollment is closed for an academic grade
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class EnrollmentClosedException extends RuntimeException {

    private final UUID gradeId;
    private final String gradeName;

    public EnrollmentClosedException(UUID gradeId) {
        super("La matrícula está cerrada para el grado académico con ID: " + gradeId);
        this.gradeId = gradeId;
        this.gradeName = null;
    }

    public EnrollmentClosedException(UUID gradeId, String gradeName) {
        super("La matrícula está cerrada para el grado académico: " + gradeName + " (ID: " + gradeId + ")");
        this.gradeId = gradeId;
        this.gradeName = gradeName;
    }

    public EnrollmentClosedException(UUID gradeId, String gradeName, String message) {
        super(message);
        this.gradeId = gradeId;
        this.gradeName = gradeName;
    }

    public EnrollmentClosedException(UUID gradeId, String gradeName, String message, Throwable cause) {
        super(message, cause);
        this.gradeId = gradeId;
        this.gradeName = gradeName;
    }

    public UUID getGradeId() {
        return gradeId;
    }

    public String getGradeName() {
        return gradeName;
    }
}
