package com.nexuscore.admissions.parent.validation;

import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.Period;

/**
 * Utilidad para calcular y validar la edad de los aspirantes.
 * <p>
 * Esta clase proporciona métodos para calcular la edad basándose en
 * la fecha de nacimiento y validar que esté en rangos permitidos.
 * </p>
 * 
 * @author NexusCore Team
 * @version 1.0
 * @since 2024-10
 */
@UtilityClass
public class AgeValidator {

    /**
     * Calcula la edad en años basándose en la fecha de nacimiento.
     * <p>
     * La edad se calcula considerando la fecha actual y la fecha de nacimiento.
     * Si la persona no ha cumplido años este año, se resta un año.
     * </p>
     * 
     * @param dateOfBirth Fecha de nacimiento del aspirante
     * @return Edad en años completos
     * @throws IllegalArgumentException si dateOfBirth es null o fecha futura
     * 
     * @example
     * <pre>
     * LocalDate birthDate = LocalDate.of(2015, 3, 15);
     * int age = AgeValidator.calculateAge(birthDate); // Retorna 9 (en 2024)
     * </pre>
     */
    public static Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser null");
        }
        
        LocalDate today = LocalDate.now();
        
        if (dateOfBirth.isAfter(today)) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        
        return Period.between(dateOfBirth, today).getYears();
    }

    /**
     * Valida si la edad calculada está dentro del rango permitido.
     * 
     * @param dateOfBirth Fecha de nacimiento del aspirante
     * @param minAge Edad mínima permitida (inclusiva)
     * @param maxAge Edad máxima permitida (inclusiva)
     * @return true si la edad está en el rango, false en caso contrario
     * @throws IllegalArgumentException si dateOfBirth es null o fecha futura
     * 
     * @example
     * <pre>
     * LocalDate birthDate = LocalDate.of(2015, 3, 15);
     * boolean isValid = AgeValidator.isValidAge(birthDate, 5, 12); // true
     * </pre>
     */
    public static boolean isValidAge(LocalDate dateOfBirth, int minAge, int maxAge) {
        Integer age = calculateAge(dateOfBirth);
        return age >= minAge && age <= maxAge;
    }
    
    /**
     * Valida si el aspirante es mayor de edad.
     * 
     * @param dateOfBirth Fecha de nacimiento del aspirante
     * @return true si es mayor de 18 años, false en caso contrario
     * @throws IllegalArgumentException si dateOfBirth es null o fecha futura
     * 
     * @example
     * <pre>
     * LocalDate birthDate = LocalDate.of(2000, 1, 1);
     * boolean isAdult = AgeValidator.isAdult(birthDate); // true (en 2024)
     * </pre>
     */
    public static boolean isAdult(LocalDate dateOfBirth) {
        return calculateAge(dateOfBirth) >= 18;
    }
}
