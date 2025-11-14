package com.nexuscore.payment.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Contenedor para DTOs relacionados con la vista de Estudiantes (Admin).
 */
public class StudentPaymentDtos {

    /**
     * DTO de respuesta para la lista de estudiantes/cargos.
     */
    @Data
    @Builder
    public static class StudentPaymentResponseDto {

        private UUID id;
        private String studentFirstName;
        private String studentLastName;
        private UUID campusId;
        private String campusName;
        private UUID campusBranchId;
        private String campusBranchName;
        private UUID gradeId;
        private String gradeName;
        private OffsetDateTime createdAt;
    }

    @Data
    @Builder
    public static class StudentDetailResponseDto {

        private UUID id;
        private String studentName;
        private LocalDate dateOfBrith;
        private Integer age;

        private UUID campusId;
        private String campusName;

        private UUID campusBranchId;
        private String campusBranchName;
        private UUID gradeId;
        private String gradeName;

        private String address;
        private String parentName;
    }
}