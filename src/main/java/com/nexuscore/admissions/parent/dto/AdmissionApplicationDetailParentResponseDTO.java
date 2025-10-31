package com.nexuscore.admissions.parent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO de respuesta con información detallada de una solicitud de admisión para padres
 * Historia de Usuario: HU-ADM-021
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información detallada de una solicitud de admisión")
public class AdmissionApplicationDetailParentResponseDTO {

    @Schema(description = "ID único del proceso de admisión", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID admissionProcessId;

    @Schema(description = "ID único de la solicitud", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID applicationId;

    @Schema(description = "Número de solicitud", example = "ADM-2025-045")
    private String applicationNumber;

    @Schema(description = "Código del estado actual", example = "SUBMITTED")
    private String status;

    @Schema(description = "Etiqueta del estado actual", example = "En revisión")
    private String statusLabel;

    @Schema(description = "Descripción del estado actual", example = "Su solicitud está siendo revisada por nuestro equipo de admisiones.")
    private String statusDescription;

    @Schema(description = "Información del proceso de admisión")
    private ProcessInfoDTO process;

    @Schema(description = "Información del campus/sede")
    private CampusInfoDTO campus;

    @Schema(description = "Información del grado académico")
    private GradeInfoDTO grade;

    @Schema(description = "Información del aspirante")
    private AspirantInfoDTO aspirant;

    @Schema(description = "Información del padre/madre")
    private ParentInfoDTO parent;

    @Schema(description = "Información del contacto de emergencia")
    private EmergencyContactInfoDTO emergencyContact;

    @Schema(description = "Lista de documentos cargados")
    private List<DocumentInfoDTO> documents;

    @Schema(description = "Historial de estados (timeline)")
    private List<TimelineItemDTO> timeline;

    @Schema(description = "Indica si la solicitud puede ser editada", example = "false")
    private Boolean canEdit;

    @Schema(description = "Indica si la solicitud puede ser eliminada", example = "false")
    private Boolean canDelete;

    @Schema(description = "Porcentaje de completitud", example = "100")
    private Integer completionPercentage;

    @Schema(description = "Fecha de creación", example = "2024-10-07T10:30:00Z")
    private OffsetDateTime createdAt;

    @Schema(description = "Fecha de envío", example = "2024-10-07T12:00:00Z")
    private OffsetDateTime submittedAt;

    /**
     * DTO para información del proceso de admisión
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del proceso de admisión")
    public static class ProcessInfoDTO {
        
        @Schema(description = "ID del proceso", example = "123e4567-e89b-12d3-a456-426614174001")
        private UUID processId;
        
        @Schema(description = "Nombre del proceso", example = "Proceso de Admisión 2025")
        private String name;
        
        @Schema(description = "Año académico", example = "2025")
        private Integer academicYear;
    }

    /**
     * DTO para información del campus/sede
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del campus/sede")
    public static class CampusInfoDTO {
        
        @Schema(description = "ID del campus", example = "123e4567-e89b-12d3-a456-426614174002")
        private UUID campusId;
        
        @Schema(description = "Nombre del campus", example = "Campus Norte")
        private String name;
        
        @Schema(description = "Dirección del campus", example = "Calle 100 #45-67")
        private String address;
        
        @Schema(description = "Ciudad del campus", example = "Bogotá")
        private String city;
    }

    /**
     * DTO para información del grado académico
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del grado académico")
    public static class GradeInfoDTO {
        
        @Schema(description = "ID del grado", example = "123e4567-e89b-12d3-a456-426614174003")
        private UUID gradeId;
        
        @Schema(description = "Nombre del grado", example = "Primero")
        private String name;
        
        @Schema(description = "Nivel académico", example = "Primaria")
        private String level;
        
        @Schema(description = "Orden del grado", example = "1")
        private Integer order;
        
        @Schema(description = "Valor/costo del grado académico", example = "1500000.00")
        private BigDecimal value;
    }

    /**
     * DTO para información del aspirante
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del aspirante")
    public static class AspirantInfoDTO {
        
        @Schema(description = "Nombres del aspirante", example = "Juan Carlos")
        private String firstName;
        
        @Schema(description = "Apellidos del aspirante", example = "Pérez García")
        private String lastName;

        @Schema(description = "ID del tipo de documento", example = "123e4567-e89b-12d3-a456-426614174002")
        private UUID documentTypeId;

        @Schema(description = "Número de documento", example = "12345678")
        private String documentNumber;
        
        @Schema(description = "Fecha de nacimiento", example = "2015-03-15")
        private String dateOfBirth;
        
        @Schema(description = "Edad calculada", example = "9")
        private Integer age;
    }

    /**
     * DTO para información del padre/madre
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del padre/madre")
    public static class ParentInfoDTO {
        
        @Schema(description = "Nombres del padre/madre", example = "María Elena")
        private String firstName;
        
        @Schema(description = "Apellidos del padre/madre", example = "García López")
        private String lastName;
        
        @Schema(description = "Email del padre/madre", example = "maria.garcia@email.com")
        private String email;

        @Schema(description = "ID del tipo de documento", example = "123e4567-e89b-12d3-a456-426614174002")
        private UUID documentTypeId;

        @Schema(description = "Número de documento", example = "87654321")
        private String documentNumber;
        
        @Schema(description = "Número de teléfono", example = "+57 300 123 4567")
        private String phone;
        
        @Schema(description = "Relación con el aspirante", example = "Madre")
        private String relationship;

        private Map<String, Object> address;
    }

    /**
     * DTO para información del contacto de emergencia
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información del contacto de emergencia")
    public static class EmergencyContactInfoDTO {
        
        @Schema(description = "Nombres del contacto", example = "Carlos Alberto")
        private String firstName;
        
        @Schema(description = "Apellidos del contacto", example = "Pérez")
        private String lastName;
        
        @Schema(description = "Número de teléfono", example = "+57 310 987 6543")
        private String phone;
        
        @Schema(description = "Relación con el aspirante", example = "Tío")
        private String relationship;
    }

    /**
     * DTO para información de documentos
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Información de documento cargado")
    public static class DocumentInfoDTO {

        @Schema(description = "ID del tipo de documento", example = "123e4567-e89b-12d3-a456-426614174004")
        private UUID documentTypeId;

        @Schema(description = "ID del documento", example = "123e4567-e89b-12d3-a456-426614174004")
        private UUID documentId;
        
        @Schema(description = "Nombre del documento", example = "Documento de identidad del aspirante")
        private String name;
        
        @Schema(description = "Nombre del archivo", example = "documento_identidad.pdf")
        private String fileName;
        
        @Schema(description = "URL del archivo", example = "/api/documents/123e4567-e89b-12d3-a456-426614174004")
        private String fileUrl;
        
        @Schema(description = "Estado del documento", example = "APPROVED")
        private String status;
        
        @Schema(description = "Indica si es obligatorio", example = "true")
        private Boolean isRequired;
        
        @Schema(description = "Fecha de carga", example = "2024-10-07T11:00:00Z")
        private OffsetDateTime uploadedAt;
    }

    /**
     * DTO para elementos del timeline
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Elemento del historial de estados")
    public static class TimelineItemDTO {
        
        @Schema(description = "Código del estado", example = "DRAFT")
        private String status;
        
        @Schema(description = "Etiqueta del estado", example = "Borrador")
        private String label;
        
        @Schema(description = "Fecha del cambio", example = "2024-10-07T10:30:00Z")
        private OffsetDateTime date;
        
        @Schema(description = "Descripción del cambio (opcional)", example = "Su solicitud fue enviada exitosamente")
        private String description;
    }
}
