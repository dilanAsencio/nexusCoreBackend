package com.nexuscore.academic.exception;

import java.util.UUID;

/**
 * Exception thrown when grade capacity is exceeded
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
public class GradeCapacityExceededException extends RuntimeException {

    private final UUID gradeId;
    private final Integer currentEnrollment;
    private final Integer maxCapacity;
    private final Integer requestedEnrollment;

    public GradeCapacityExceededException(UUID gradeId, Integer currentEnrollment, Integer maxCapacity) {
        super("La capacidad del grado académico con ID: " + gradeId + 
              " ha sido excedida. Matrícula actual: " + currentEnrollment + 
              ", Capacidad máxima: " + maxCapacity);
        this.gradeId = gradeId;
        this.currentEnrollment = currentEnrollment;
        this.maxCapacity = maxCapacity;
        this.requestedEnrollment = null;
    }

    public GradeCapacityExceededException(UUID gradeId, Integer currentEnrollment, Integer maxCapacity, Integer requestedEnrollment) {
        super("No se puede matricular " + requestedEnrollment + " estudiantes en el grado académico con ID: " + gradeId + 
              ". Matrícula actual: " + currentEnrollment + ", Capacidad máxima: " + maxCapacity);
        this.gradeId = gradeId;
        this.currentEnrollment = currentEnrollment;
        this.maxCapacity = maxCapacity;
        this.requestedEnrollment = requestedEnrollment;
    }

    public GradeCapacityExceededException(UUID gradeId, Integer currentEnrollment, Integer maxCapacity, String message) {
        super(message);
        this.gradeId = gradeId;
        this.currentEnrollment = currentEnrollment;
        this.maxCapacity = maxCapacity;
        this.requestedEnrollment = null;
    }

    public GradeCapacityExceededException(UUID gradeId, Integer currentEnrollment, Integer maxCapacity, String message, Throwable cause) {
        super(message, cause);
        this.gradeId = gradeId;
        this.currentEnrollment = currentEnrollment;
        this.maxCapacity = maxCapacity;
        this.requestedEnrollment = null;
    }

    public UUID getGradeId() {
        return gradeId;
    }

    public Integer getCurrentEnrollment() {
        return currentEnrollment;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public Integer getRequestedEnrollment() {
        return requestedEnrollment;
    }

    public Integer getAvailableCapacity() {
        return maxCapacity - currentEnrollment;
    }
}
