package com.nexuscore.publiccontent.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.UUID;

/**
 * Entity representing a materialized view for public tenant search.
 * Maps the 'public_tenants_search' materialized view in the public schema.
 * 
 * This entity is optimized for public searches of schools/tenants with
 * pre-computed search fields and full-text search capabilities.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Entity
@Immutable  // Hibernate: Esta entidad es de solo lectura
@Subselect("SELECT * FROM public.public_tenants_search")  // Vista materializada
@Table(name = "public_tenants_search", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PublicTenantSearch {

    @Id
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "subdomain", nullable = false, length = 100)
    private String subdomain;

    @Column(name = "plan_type", length = 20)
    private String planType;  // Bronce, Plata, Oro

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "display_name", length = 200)
    private String displayName;  // Nombre público del colegio

    @Column(name = "public_description", columnDefinition = "TEXT")
    private String publicDescription;  // Descripción pública

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "website_url", length = 255)
    private String websiteUrl;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "department", length = 100)
    private String department;  // Departamento/Estado

    @Column(name = "city", length = 100)
    private String city;  // Ciudad

    @Column(name = "address_summary", columnDefinition = "TEXT")
    private String addressSummary;  // Dirección resumida para mostrar públicamente

    @Column(name = "featured_order", nullable = false)
    private Integer featuredOrder;

    @Column(name = "is_public_visible", nullable = false)
    private Boolean isPublicVisible;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured;  // Campo computado

    @Column(name = "search_name", length = 200)
    private String searchName;  // Nombre optimizado para búsqueda

    @Column(name = "search_text", columnDefinition = "TEXT")
    private String searchText;  // Texto combinado para búsqueda full-text

    // Vector de búsqueda PostgreSQL (para búsquedas avanzadas)
    @Column(name = "search_vector", columnDefinition = "tsvector")
    private String searchVector;  // Se maneja como String en JPA

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;  // Última actualización de tenant o config

    /*
     * QUERY AND FILTERING METHODS
     */
    
    /**
     * Obtener nombre para mostrar (display_name o name como fallback)
     */
    public String getEffectiveName() {
        return (displayName != null && !displayName.trim().isEmpty()) 
               ? displayName : name;
    }

    /**
     * Obtener URL completa del sitio web
     */
    public String getFullWebsiteUrl() {
        if (websiteUrl == null || websiteUrl.trim().isEmpty()) {
            return null;
        }
        
        String url = websiteUrl.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return "https://" + url;
        }
        return url;
    }

    /**
     * Verificar si tiene información de contacto completa
     */
    public boolean hasCompleteContactInfo() {
        return (contactEmail != null && !contactEmail.trim().isEmpty()) ||
               (contactPhone != null && !contactPhone.trim().isEmpty());
    }

    /**
     * Verificar si tiene ubicación completa
     */
    public boolean hasCompleteLocation() {
        return (city != null && !city.trim().isEmpty()) &&
               (department != null && !department.trim().isEmpty());
    }

    /**
     * Obtener ubicación completa como string
     */
    public String getFullLocation() {
        if (!hasCompleteLocation()) {
            return city != null ? city : (department != null ? department : "");
        }
        return city + ", " + department;
    }

    /**
     * Verificar si es colegio destacado
     */
    public boolean isFeaturedTenant() {
        return Boolean.TRUE.equals(isFeatured) && featuredOrder > 0;
    }

    /**
     * Obtener descripción truncada para listados
     */
    public String getTruncatedDescription(int maxLength) {
        if (publicDescription == null || publicDescription.trim().isEmpty()) {
            return "";
        }
        
        String description = publicDescription.trim();
        if (description.length() <= maxLength) {
            return description;
        }
        
        return description.substring(0, maxLength - 3) + "...";
    }

    /**
     * Descripción por defecto (150 caracteres)
     */
    public String getTruncatedDescription() {
        return getTruncatedDescription(150);
    }

    /*
     * SEARCH AND MATCHING METHODS
     */
    
    /**
     * Verificar si el tenant coincide con una consulta de búsqueda
     */
    public boolean matchesSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;  // Sin filtro = mostrar todos
        }
        
        String lowerQuery = query.toLowerCase().trim();
        String lowerSearchText = searchText != null ? searchText.toLowerCase() : "";
        
        // Búsqueda simple de contención
        return lowerSearchText.contains(lowerQuery);
    }

    /**
     * Calcular score de relevancia para una consulta
     */
    public double calculateRelevanceScore(String query) {
        if (query == null || query.trim().isEmpty()) {
            return isFeaturedTenant() ? 1.0 : 0.5;  // Destacados tienen score base mayor
        }
        
        double score = 0.0;
        String lowerQuery = query.toLowerCase().trim();
        
        // Score base por featured
        if (isFeaturedTenant()) {
            score += 0.3;
        }
        
        // Score por coincidencia en nombre
        String effectiveName = getEffectiveName().toLowerCase();
        if (effectiveName.contains(lowerQuery)) {
            score += 0.4;
            
            // Bonus si coincide exactamente
            if (effectiveName.equals(lowerQuery)) {
                score += 0.3;
            }
        }
        
        // Score por coincidencia en descripción
        if (publicDescription != null && 
            publicDescription.toLowerCase().contains(lowerQuery)) {
            score += 0.2;
        }
        
        // Score por coincidencia en ciudad
        if (city != null && city.toLowerCase().contains(lowerQuery)) {
            score += 0.3;
        }
        
        return Math.min(score, 1.0);  // Máximo 1.0
    }

    /**
     * Verificar si coincide con filtros específicos
     */
    public boolean matchesFilters(String city, String department, Boolean onlyFeatured) {
        // Filtro por ciudad
        if (city != null && !city.trim().isEmpty()) {
            if (this.city == null || !this.city.toLowerCase().contains(city.toLowerCase())) {
                return false;
            }
        }
        
        // Filtro por departamento
        if (department != null && !department.trim().isEmpty()) {
            if (this.department == null || !this.department.toLowerCase().contains(department.toLowerCase())) {
                return false;
            }
        }
        
        // Filtro solo destacados
        if (Boolean.TRUE.equals(onlyFeatured) && !isFeaturedTenant()) {
            return false;
        }
        
        return true;
    }

    /*
     * COMPARISON AND SORTING METHODS
     */
    
    /**
     * Comparador para ordenamiento por relevancia
     */
    public static class RelevanceComparator implements Comparator<PublicTenantSearch> {
        private final String query;
        
        public RelevanceComparator(String query) {
            this.query = query;
        }
        
        @Override
        public int compare(PublicTenantSearch t1, PublicTenantSearch t2) {
            // Primero por score de relevancia (descendente)
            double score1 = t1.calculateRelevanceScore(query);
            double score2 = t2.calculateRelevanceScore(query);
            int scoreCompare = Double.compare(score2, score1);
            
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            
            // Luego por featured_order (ascendente - menor número = mayor prioridad)
            if (t1.isFeaturedTenant() && t2.isFeaturedTenant()) {
                int orderCompare = Integer.compare(t1.getFeaturedOrder(), t2.getFeaturedOrder());
                if (orderCompare != 0) {
                    return orderCompare;
                }
            }
            
            // Destacados antes que no destacados
            if (t1.isFeaturedTenant() && !t2.isFeaturedTenant()) {
                return -1;
            }
            if (!t1.isFeaturedTenant() && t2.isFeaturedTenant()) {
                return 1;
            }
            
            // Finalmente por nombre alfabético
            return t1.getEffectiveName().compareToIgnoreCase(t2.getEffectiveName());
        }
    }

    /**
     * Comparador por ubicación
     */
    public static class LocationComparator implements Comparator<PublicTenantSearch> {
        @Override
        public int compare(PublicTenantSearch t1, PublicTenantSearch t2) {
            // Primero por departamento
            String dept1 = t1.getDepartment() != null ? t1.getDepartment() : "";
            String dept2 = t2.getDepartment() != null ? t2.getDepartment() : "";
            int deptCompare = dept1.compareToIgnoreCase(dept2);
            
            if (deptCompare != 0) {
                return deptCompare;
            }
            
            // Luego por ciudad
            String city1 = t1.getCity() != null ? t1.getCity() : "";
            String city2 = t2.getCity() != null ? t2.getCity() : "";
            int cityCompare = city1.compareToIgnoreCase(city2);
            
            if (cityCompare != 0) {
                return cityCompare;
            }
            
            // Finalmente por nombre
            return t1.getEffectiveName().compareToIgnoreCase(t2.getEffectiveName());
        }
    }

    /*
     * TO STRING AND REPRESENTATION
     */
    
    @Override
    public String toString() {
        return "PublicTenantSearch{" +
                "id=" + id +
                ", name='" + getEffectiveName() + '\'' +
                ", subdomain='" + subdomain + '\'' +
                ", city='" + city + '\'' +
                ", department='" + department + '\'' +
                ", isFeatured=" + isFeatured +
                ", isActive=" + isActive +
                '}';
    }

    /**
     * Representación completa para debugging
     */
    public String toDetailedString() {
        return "PublicTenantSearch{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", displayName='" + displayName + '\'' +
                ", subdomain='" + subdomain + '\'' +
                ", location='" + getFullLocation() + '\'' +
                ", planType='" + planType + '\'' +
                ", isFeatured=" + isFeatured +
                ", featuredOrder=" + featuredOrder +
                ", hasDescription=" + (publicDescription != null && !publicDescription.isEmpty()) +
                ", hasContactInfo=" + hasCompleteContactInfo() +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
