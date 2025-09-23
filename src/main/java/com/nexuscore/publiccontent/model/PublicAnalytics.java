package com.nexuscore.publiccontent.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Entity representing public analytics events in the system.
 * Maps the 'public_analytics' table in the public schema.
 * 
 * This entity is designed to be GDPR compliant and tracks anonymous
 * analytics events without storing any personally identifiable information.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Table(name = "public_analytics", schema = "public",
    indexes = {
        @Index(name = "idx_analytics_event_date", columnList = "event_type, created_at"),
        @Index(name = "idx_analytics_resource", columnList = "resource_type, resource_id"),
        @Index(name = "idx_analytics_created_at", columnList = "created_at"),
        @Index(name = "idx_analytics_session", columnList = "session_id"),
        @Index(name = "idx_analytics_event_type", columnList = "event_type"),
        @Index(name = "idx_analytics_country", columnList = "country_code"),
        @Index(name = "idx_analytics_referrer", columnList = "referrer_domain")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode(callSuper = false)
public class PublicAnalytics {

    /**
     * Enum for analytics event types
     */
    public enum EventType {
        // Eventos de navegación
        PAGE_VIEW("page_view"),
        SITE_VISIT("site_visit"),
        
        // Eventos de búsqueda
        TENANT_SEARCH("tenant_search"),
        TENANT_VIEW("tenant_view"),
        TENANT_CLICK("tenant_click"),
        
        // Eventos de contenido
        NEWS_VIEW("news_view"),
        NEWS_CLICK("news_click"),
        TESTIMONIAL_VIEW("testimonial_view"),
        
        // Eventos de interacción
        DOWNLOAD("download"),
        EXTERNAL_LINK_CLICK("external_link_click"),
        CONTACT_FORM_VIEW("contact_form_view"),
        
        // Eventos de admisiones
        ADMISSION_INTEREST("admission_interest"),
        PRE_REGISTER_START("pre_register_start"),
        DOCUMENT_DOWNLOAD("document_download"),
        
        // Eventos de sistema
        API_CALL("api_call"),
        ERROR_404("error_404"),
        ERROR_500("error_500"),
        RATE_LIMIT_HIT("rate_limit_hit");
        
        private final String value;
        
        EventType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static EventType fromValue(String value) {
            for (EventType type : EventType.values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            return PAGE_VIEW; // Valor por defecto
        }
        
        // Verificar si es evento de alto volumen (para optimización)
        public boolean isHighVolumeEvent() {
            return this == PAGE_VIEW || this == API_CALL || this == TENANT_SEARCH;
        }
        
        // Verificar si es evento de error
        public boolean isErrorEvent() {
            return this == ERROR_404 || this == ERROR_500 || this == RATE_LIMIT_HIT;
        }
    }

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @NotBlank(message = "Event type is required")
    @Size(max = 50, message = "Event type must not exceed 50 characters")
    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "resource_id", columnDefinition = "UUID")
    private UUID resourceId;  // ID del recurso relacionado (tenant, news, etc.)

    @Size(max = 50, message = "Resource type must not exceed 50 characters")
    @Column(name = "resource_type", length = 50)
    private String resourceType;  // "tenant", "news_article", "testimonial", etc.

    // Hash SHA-256 del User-Agent (para estadísticas de browsers/dispositivos)
    @Size(max = 64, message = "User agent hash must not exceed 64 characters")
    @Column(name = "user_agent_hash", length = 64)
    private String userAgentHash;

    // Hash SHA-256 de la IP + sal diaria (para prevenir spam, no identificación)
    @Size(max = 64, message = "IP hash must not exceed 64 characters")
    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    // Código de país ISO (para estadísticas geográficas)
    @Size(max = 2, message = "Country code must be 2 characters")
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country code must be 2 uppercase letters")
    @Column(name = "country_code", length = 2)
    private String countryCode;

    // Dominio del referrer (sin path completa por privacidad)
    @Size(max = 100, message = "Referrer domain must not exceed 100 characters")
    @Column(name = "referrer_domain", length = 100)
    private String referrerDomain;

    // ID de sesión anónima (UUID temporal, no persistente entre visitas)
    @Size(max = 100, message = "Session ID must not exceed 100 characters")
    @Column(name = "session_id", length = 100)
    private String sessionId;

    // Metadata adicional en JSON (sin datos personales)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /*
     * HASH METHODS FOR PRIVACY
     */
    
    /**
     * Hash SHA-256 con sal diaria para IPs (GDPR compliant)
     */
    public static String hashIpWithDailySalt(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return null;
        }
        
        // Sal basada en el día actual (cambia diariamente)
        String dailySalt = LocalDateTime.now().toLocalDate().toString();
        String toHash = ipAddress.trim() + ":" + dailySalt;
        
        return hashWithSHA256(toHash);
    }

    /**
     * Hash SHA-256 para User-Agent
     */
    public static String hashUserAgent(String userAgent) {
        if (userAgent == null || userAgent.trim().isEmpty()) {
            return null;
        }
        
        return hashWithSHA256(userAgent.trim());
    }

    /**
     * Hash SHA-256 genérico
     */
    private static String hashWithSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Extraer dominio del referrer (sin path)
     */
    public static String extractReferrerDomain(String fullReferrer) {
        if (fullReferrer == null || fullReferrer.trim().isEmpty()) {
            return null;
        }
        
        try {
            String referrer = fullReferrer.trim();
            
            // Remover protocolo
            referrer = referrer.replaceFirst("^https?://", "");
            
            // Extraer solo el dominio (antes del primer /)
            int slashIndex = referrer.indexOf('/');
            if (slashIndex > 0) {
                referrer = referrer.substring(0, slashIndex);
            }
            
            // Remover puerto si existe
            int colonIndex = referrer.lastIndexOf(':');
            if (colonIndex > 0 && referrer.substring(colonIndex + 1).matches("\\d+")) {
                referrer = referrer.substring(0, colonIndex);
            }
            
            return referrer.toLowerCase();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /*
     * METADATA HELPER METHODS
     */
    
    /**
     * Agregar metadata de forma segura
     */
    public void addMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new HashMap<>();
        }
        
        // Solo agregar valores no sensibles
        if (isNonSensitiveKey(key) && isNonSensitiveValue(value)) {
            this.metadata.put(key, value);
        }
    }

    /**
     * Obtener metadata específica
     */
    public Object getMetadata(String key) {
        return this.metadata != null ? this.metadata.get(key) : null;
    }

    /**
     * Obtener metadata como String
     */
    public String getMetadataAsString(String key) {
        Object value = getMetadata(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Obtener metadata como Integer
     */
    public Integer getMetadataAsInteger(String key) {
        Object value = getMetadata(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Verificar si una clave es no sensible (permitida)
     */
    private boolean isNonSensitiveKey(String key) {
        // Lista blanca de claves permitidas
        Set<String> allowedKeys = Set.of(
            "search_query", "page_path", "button_clicked", "form_field",
            "browser_language", "screen_resolution", "viewport_size",
            "time_on_page", "scroll_depth", "click_count", "feature_used",
            "error_code", "api_endpoint", "response_time", "cache_hit"
        );
        
        return allowedKeys.contains(key);
    }

    /**
     * Verificar si un valor es no sensible
     */
    private boolean isNonSensitiveValue(Object value) {
        if (value == null) return true;
        
        String stringValue = value.toString().toLowerCase();
        
        // Rechazar cualquier cosa que parezca información personal
        return !stringValue.matches(".*(?:email|phone|nombre|cedula|password|token).*");
    }

    /*
     * ANALYSIS AND QUERY METHODS
     */
    
    /**
     * Verificar si es evento de tipo específico
     */
    public boolean isEventOfType(EventType type) {
        return type.getValue().equals(this.eventType);
    }

    /**
     * Obtener tipo de evento como enum
     */
    public EventType getEventTypeEnum() {
        return EventType.fromValue(this.eventType);
    }

    /**
     * Verificar si tiene recurso asociado
     */
    public boolean hasAssociatedResource() {
        return this.resourceId != null && this.resourceType != null;
    }

    /**
     * Verificar si es evento de error
     */
    public boolean isErrorEvent() {
        return getEventTypeEnum().isErrorEvent();
    }

    /**
     * Verificar si es evento de alto volumen
     */
    public boolean isHighVolumeEvent() {
        return getEventTypeEnum().isHighVolumeEvent();
    }

    /**
     * Obtener información del recurso como string
     */
    public String getResourceInfo() {
        if (!hasAssociatedResource()) {
            return "No resource";
        }
        return this.resourceType + ":" + this.resourceId;
    }

    /**
     * Verificar si tiene información geográfica
     */
    public boolean hasGeographicInfo() {
        return this.countryCode != null && !this.countryCode.trim().isEmpty();
    }

    /**
     * Verificar si proviene de referrer externo
     */
    public boolean hasExternalReferrer() {
        return this.referrerDomain != null && 
               !this.referrerDomain.trim().isEmpty() &&
               !this.referrerDomain.contains("nexuscore");  // Ajustar según dominio del sistema
    }

    /*
     * BUILDER PATTERN WITH VALIDATIONS
     */
    
    /**
     * Método estático para crear analytics de forma segura
     */
    public static PublicAnalytics createEvent(EventType eventType, 
                                            String ipAddress, 
                                            String userAgent,
                                            String referrer) {
        return PublicAnalytics.builder()
                .eventType(eventType.getValue())
                .ipHash(hashIpWithDailySalt(ipAddress))
                .userAgentHash(hashUserAgent(userAgent))
                .referrerDomain(extractReferrerDomain(referrer))
                .sessionId(generateAnonymousSessionId())
                .build();
    }

    /**
     * Generar ID de sesión anónima
     */
    private static String generateAnonymousSessionId() {
        return "anon_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * Builder con validaciones para eventos de recurso
     */
    public static PublicAnalytics createResourceEvent(EventType eventType,
                                                    UUID resourceId,
                                                    String resourceType,
                                                    String ipAddress,
                                                    String userAgent) {
        return createEvent(eventType, ipAddress, userAgent, null)
                .toBuilder()
                .resourceId(resourceId)
                .resourceType(resourceType)
                .build();
    }

    /*
     * TO STRING AND REPRESENTATION
     */
    
    @Override
    public String toString() {
        return "PublicAnalytics{" +
                "id=" + id +
                ", eventType='" + eventType + '\'' +
                ", resourceType='" + resourceType + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", hasMetadata=" + (metadata != null && !metadata.isEmpty()) +
                ", createdAt=" + createdAt +
                '}';
    }

    /**
     * Representación para logs (sin datos sensibles)
     */
    public String toLogString() {
        return String.format("Analytics[%s] event=%s resource=%s country=%s session=%s", 
                            id != null ? id.toString().substring(0, 8) + "..." : "new",
                            eventType,
                            getResourceInfo(),
                            countryCode != null ? countryCode : "unknown",
                            sessionId != null ? sessionId.substring(0, 8) + "..." : "none");
    }
}
