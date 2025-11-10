package com.nexuscore.academic.exception;

import com.nexuscore.common.util.constants.GradeValidationError;
import lombok.Getter;

/**
 * Excepción lanzada cuando falla una regla de negocio en la creación
 * o actualización de un AcademicGrade (HU-INFRA-003).
 */
@Getter
public class GradeValidationException extends RuntimeException {

    private final GradeValidationError error;
    private final String details;

    public GradeValidationException(GradeValidationError error, String details) {
        // Mensaje combina el código de error y los detalles
        super(String.format("%s: %s", error.name(), details));
        this.error = error;
        this.details = details;
    }
}