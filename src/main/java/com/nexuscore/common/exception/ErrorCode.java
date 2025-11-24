package com.nexuscore.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    
    CAMPUS_001("CAMPUS_001", "El campus con el código especificado ya existe", HttpStatus.CONFLICT),
    CAMPUS_002("CAMPUS_002", "Campus no encontrado", HttpStatus.NOT_FOUND),
    CAMPUS_003("CAMPUS_003", "No se puede eliminar el campus porque tiene datos asociados", HttpStatus.CONFLICT),
    
    BRANCH_001("BRANCH_001", "La sede con el nombre especificado ya existe para este campus", HttpStatus.CONFLICT),
    BRANCH_002("BRANCH_002", "Sede no encontrada", HttpStatus.NOT_FOUND),
    BRANCH_003("BRANCH_003", "No se puede eliminar la sede porque tiene datos asociados", HttpStatus.CONFLICT),
    
    LEVEL_001("LEVEL_001", "El nivel académico con el código especificado ya existe", HttpStatus.CONFLICT),
    LEVEL_002("LEVEL_002", "Nivel académico no encontrado", HttpStatus.NOT_FOUND),
    LEVEL_003("LEVEL_003", "No se puede eliminar el nivel académico porque tiene grados asociados", HttpStatus.CONFLICT),
    
    GRADE_001("GRADE_001", "El grado con el código especificado ya existe", HttpStatus.CONFLICT),
    GRADE_002("GRADE_002", "Grado no encontrado", HttpStatus.NOT_FOUND),
    GRADE_003("GRADE_003", "No se puede eliminar el grado porque tiene estudiantes asignados", HttpStatus.CONFLICT),
    
    PERSON_001("PERSON_001", "La persona con el documento especificado ya existe", HttpStatus.CONFLICT),
    PERSON_002("PERSON_002", "Persona no encontrada", HttpStatus.NOT_FOUND),
    PERSON_003("PERSON_003", "El tipo de persona no es válido", HttpStatus.BAD_REQUEST),
    
    TENANT_001("TENANT_001", "El colegio con el subdominio especificado ya existe", HttpStatus.CONFLICT),
    TENANT_002("TENANT_002", "El colegio con el código especificado ya existe", HttpStatus.CONFLICT),
    TENANT_003("TENANT_003", "Colegio no encontrado", HttpStatus.NOT_FOUND),
    TENANT_004("TENANT_004", "Error al crear el colegio", HttpStatus.INTERNAL_SERVER_ERROR),
    
    ADMISSION_001("ADMISSION_001", "La solicitud de admisión ya existe", HttpStatus.CONFLICT),
    ADMISSION_002("ADMISSION_002", "Solicitud de admisión no encontrada", HttpStatus.NOT_FOUND),
    ADMISSION_003("ADMISSION_003", "No se puede procesar la admisión en el estado actual", HttpStatus.BAD_REQUEST),
    
    VALIDATION_001("VALIDATION_001", "Datos de entrada inválidos", HttpStatus.BAD_REQUEST),
    VALIDATION_002("VALIDATION_002", "Campo requerido faltante", HttpStatus.BAD_REQUEST),
    
    AUTH_001("AUTH_001", "Credenciales inválidas", HttpStatus.UNAUTHORIZED),
    AUTH_002("AUTH_002", "Token expirado", HttpStatus.UNAUTHORIZED),
    AUTH_003("AUTH_003", "Sin permisos suficientes", HttpStatus.FORBIDDEN),
    
    INTERNAL_ERROR("INTERNAL_ERROR", "Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR),
    NOT_FOUND("NOT_FOUND", "Recurso no encontrado", HttpStatus.NOT_FOUND),
    
    // International Program Error Codes
    INTERNATIONAL_PROGRAM_001("INTERNATIONAL_PROGRAM_001", "Ya existe un programa internacional con el mismo tipo y nivel para este campus", HttpStatus.CONFLICT),
    INTERNATIONAL_PROGRAM_002("INTERNATIONAL_PROGRAM_002", "Programa internacional no encontrado", HttpStatus.NOT_FOUND),
    INTERNATIONAL_PROGRAM_003("INTERNATIONAL_PROGRAM_003", "No se puede eliminar el programa internacional porque tiene dependencias", HttpStatus.CONFLICT),
    INTERNATIONAL_PROGRAM_004("INTERNATIONAL_PROGRAM_004", "El orden de visualización ya está en uso para este campus", HttpStatus.CONFLICT),
    INTERNATIONAL_PROGRAM_005("INTERNATIONAL_PROGRAM_005", "El campus no pertenece al tenant actual", HttpStatus.FORBIDDEN),
    
    // Program Type Dictionary Error Codes
    PROGRAM_TYPE_001("PROGRAM_TYPE_001", "Ya existe un tipo de programa con el código especificado", HttpStatus.CONFLICT),
    PROGRAM_TYPE_002("PROGRAM_TYPE_002", "Tipo de programa no encontrado", HttpStatus.NOT_FOUND),
    
    // Certification Level Dictionary Error Codes
    CERTIFICATION_LEVEL_001("CERTIFICATION_LEVEL_001", "Ya existe un nivel de certificación con el código especificado para este tipo de programa", HttpStatus.CONFLICT),
    CERTIFICATION_LEVEL_002("CERTIFICATION_LEVEL_002", "Nivel de certificación no encontrado", HttpStatus.NOT_FOUND),
    CERTIFICATION_LEVEL_003("CERTIFICATION_LEVEL_003", "El nivel de certificación no pertenece al tipo de programa especificado", HttpStatus.BAD_REQUEST);
    
    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
    
    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}

