package com.nexuscore.common.util.constants;

/**
 * Códigos de error específicos para validaciones de negocio de AcademicGrade (HU-INFRA-003).
 */
public enum GradeValidationError {
    /**
     * El academic_level_id no existe o es nulo.
     */
    ACADEMIC_LEVEL_NOT_FOUND,

    /**
     * El academic_level_id existe pero tiene is_active = false.
     * (AC: Nivel activo)
     */
    INACTIVE_ACADEMIC_LEVEL,

    /**
     * El grade_order ya está en uso para este academic_level_id.
     * (AC: Secuencialidad)
     */
    DUPLICATE_GRADE_ORDER,

    /**
     * El code ya está en uso para este academic_level_id y tenant.
     * (AC: Unicidad)
     */
    DUPLICATE_GRADE_CODE,

    /**
     * max_capacity es 0 o menor.
     * (AC: Capacidad válida)
     */
    INVALID_CAPACITY,

    /**
     * current_enrollment es mayor que max_capacity.
     * (AC: Enrollment válido)
     */
    ENROLLMENT_EXCEEDS_CAPACITY
}