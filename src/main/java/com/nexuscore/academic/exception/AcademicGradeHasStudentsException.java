package com.nexuscore.academic.exception;

import java.util.UUID;

/**
 * Exception thrown when an academic grade has enrolled students and cannot be deleted
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class AcademicGradeHasStudentsException extends RuntimeException {

    private final UUID gradeId;
    private final Long studentCount;

    public AcademicGradeHasStudentsException(UUID gradeId, Long studentCount) {
        super("No se puede eliminar el grado académico con ID: " + gradeId + 
              " porque tiene " + studentCount + " estudiantes matriculados");
        this.gradeId = gradeId;
        this.studentCount = studentCount;
    }

    public AcademicGradeHasStudentsException(UUID gradeId, Long studentCount, String message) {
        super(message);
        this.gradeId = gradeId;
        this.studentCount = studentCount;
    }

    public AcademicGradeHasStudentsException(UUID gradeId, Long studentCount, String message, Throwable cause) {
        super(message, cause);
        this.gradeId = gradeId;
        this.studentCount = studentCount;
    }

    public UUID getGradeId() {
        return gradeId;
    }

    public Long getStudentCount() {
        return studentCount;
    }
}
