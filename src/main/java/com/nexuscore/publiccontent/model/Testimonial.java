package com.nexuscore.publiccontent.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a Testimonial in the public content system.
 * Maps the 'testimonials' table in the public schema.
 * 
 * This entity is used for user testimonials that can be either global
 * (system-wide) or specific to a tenant (school).
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "testimonials", schema = "public",
    indexes = {
        @Index(name = "idx_testimonial_approved_featured", 
               columnList = "is_approved, is_featured"),
        @Index(name = "idx_testimonial_tenant", columnList = "tenant_id"),
        @Index(name = "idx_testimonial_display_order", columnList = "display_order"),
        @Index(name = "idx_testimonial_approved_order", 
               columnList = "is_approved, display_order"),
        @Index(name = "idx_testimonial_rating", columnList = "rating")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Testimonial {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    // Testimonial puede ser específico de un tenant O global del sistema
    @Column(name = "tenant_id", columnDefinition = "UUID")
    private UUID tenantId;  // NULL = testimonio global del sistema

    @NotBlank(message = "Author name is required")
    @Size(max = 100, message = "Author name must not exceed 100 characters")
    @Column(name = "author_name", nullable = false, length = 100)
    private String authorName;

    @Size(max = 100, message = "Author role must not exceed 100 characters")
    @Column(name = "author_role", length = 100)
    private String authorRole;  // Ej: "Padre de familia", "Director", "Estudiante"

    @Size(max = 500, message = "Author photo URL must not exceed 500 characters")
    @Pattern(regexp = "^(https?://|/|null).*", message = "Invalid photo URL format")
    @Column(name = "author_photo_url", length = 500)
    private String authorPhotoUrl;

    @NotBlank(message = "Testimonial content is required")
    @Size(min = 10, max = 2000, message = "Content must be between 10 and 2000 characters")
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    @Column(name = "rating")
    private Integer rating;  // Escala 1-5 estrellas (puede ser null)

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_approved", nullable = false)
    @Builder.Default
    private Boolean isApproved = false;  // Requiere aprobación manual

    @Min(value = 0, message = "Display order cannot be negative")
    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;  // Para ordenar en frontend

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /*
     * LIFECYCLE METHODS
     */
    @PrePersist
    private void prePersist() {
        // Los testimonios nuevos siempre inician como no aprobados
        if (this.isApproved == null) {
            this.isApproved = false;
        }
        
        // Los testimonios destacados deben estar aprobados
        if (Boolean.TRUE.equals(this.isFeatured) && !Boolean.TRUE.equals(this.isApproved)) {
            this.isFeatured = false;  // No puede ser destacado si no está aprobado
        }
        
        // Asegurar display_order válido
        if (this.displayOrder == null || this.displayOrder < 0) {
            this.displayOrder = 0;
        }
    }

    @PreUpdate
    private void preUpdate() {
        // Validar consistencia: destacado solo si aprobado
        if (Boolean.TRUE.equals(this.isFeatured) && !Boolean.TRUE.equals(this.isApproved)) {
            this.isFeatured = false;
        }
    }

    /*
     * BUSINESS METHODS
     */
    
    /**
     * Verificar si está visible públicamente
     */
    public boolean isPubliclyVisible() {
        return Boolean.TRUE.equals(this.isApproved) && 
               Boolean.TRUE.equals(this.isActive);
    }

    /**
     * Verificar si es testimonio destacado y visible
     */
    public boolean isFeaturedAndVisible() {
        return Boolean.TRUE.equals(this.isFeatured) && 
               isPubliclyVisible();
    }

    /**
     * Verificar si es testimonio global (no específico de tenant)
     */
    public boolean isGlobalTestimonial() {
        return this.tenantId == null;
    }

    /**
     * Verificar si pertenece a un tenant específico
     */
    public boolean belongsToTenant(UUID tenantId) {
        if (tenantId == null) return false;
        return tenantId.equals(this.tenantId);
    }

    /**
     * Obtener nombre completo del autor con rol
     */
    public String getFullAuthorInfo() {
        if (this.authorRole != null && !this.authorRole.trim().isEmpty()) {
            return this.authorName + " - " + this.authorRole;
        }
        return this.authorName;
    }

    /**
     * Obtener extracto del contenido para listados
     */
    public String getContentSummary(int maxLength) {
        if (this.content == null) return "";
        
        if (this.content.length() <= maxLength) {
            return this.content;
        }
        
        return this.content.substring(0, maxLength - 3) + "...";
    }

    /**
     * Obtener extracto por defecto (150 caracteres)
     */
    public String getContentSummary() {
        return getContentSummary(150);
    }

    /*
     * RATING METHODS
     */
    
    /**
     * Obtener rating como estrellas (string visual)
     */
    public String getRatingStars() {
        if (this.rating == null) return "";
        
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < this.rating; i++) {
            stars.append("★");
        }
        for (int i = this.rating; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }

    /**
     * Verificar si tiene rating alto (4-5 estrellas)
     */
    public boolean isHighRating() {
        return this.rating != null && this.rating >= 4;
    }

    /**
     * Obtener rating como porcentaje
     */
    public Double getRatingPercentage() {
        if (this.rating == null) return null;
        return (this.rating * 100.0) / 5.0;
    }

    /*
     * WORKFLOW METHODS
     */
    
    /**
     * Aprobar testimonio
     */
    public void approve() {
        this.isApproved = true;
    }

    /**
     * Rechazar/desaprobar testimonio
     */
    public void reject() {
        this.isApproved = false;
        this.isFeatured = false;  // Si se rechaza, no puede ser destacado
    }

    /**
     * Marcar como destacado (solo si está aprobado)
     */
    public boolean markAsFeatured() {
        if (Boolean.TRUE.equals(this.isApproved)) {
            this.isFeatured = true;
            return true;
        }
        return false;
    }

    /**
     * Quitar de destacados
     */
    public void unmarkAsFeatured() {
        this.isFeatured = false;
    }

    /**
     * Desactivar testimonio
     */
    public void deactivate() {
        this.isActive = false;
        this.isFeatured = false;  // Si se desactiva, no puede ser destacado
    }

    /*
     * TO STRING AND COMPARISON
     */
    
    @Override
    public String toString() {
        return "Testimonial{" +
                "id=" + id +
                ", authorName='" + authorName + '\'' +
                ", authorRole='" + authorRole + '\'' +
                ", rating=" + rating +
                ", isApproved=" + isApproved +
                ", isFeatured=" + isFeatured +
                ", displayOrder=" + displayOrder +
                ", tenantId=" + tenantId +
                '}';
    }

    /**
     * Comparar por display_order y fecha de creación
     */
    public static class DisplayOrderComparator implements java.util.Comparator<Testimonial> {
        @Override
        public int compare(Testimonial t1, Testimonial t2) {
            // Primero por display_order (ascendente)
            int orderCompare = Integer.compare(t1.getDisplayOrder(), t2.getDisplayOrder());
            if (orderCompare != 0) {
                return orderCompare;
            }
            
            // Luego por fecha de creación (descendente - más recientes primero)
            return t2.getCreatedAt().compareTo(t1.getCreatedAt());
        }
    }
}
