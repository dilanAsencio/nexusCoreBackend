package com.nexuscore.common.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a geographic territory (department, province, state, region).
 * Maps the 'territories' table in the public schema.
 * 
 * This entity is used for multi-country support and geographic filtering
 * of campuses and branches.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-15
 */
@Entity
@Table(name = "territories", schema = "public", indexes = {
    @Index(name = "idx_territories_country_code", columnList = "country_code"),
    @Index(name = "idx_territories_territory_code", columnList = "territory_code"),
    @Index(name = "idx_territories_country_active", columnList = "country_code, is_active"),
    @Index(name = "idx_territories_type", columnList = "territory_type"),
    @Index(name = "idx_territories_parent", columnList = "parent_territory_id"),
    @Index(name = "idx_territories_active", columnList = "is_active"),
    @Index(name = "idx_territories_status_id", columnList = "status_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Territory {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "country_code", length = 3, nullable = false)
    @NotBlank(message = "Country code is required")
    @Size(min = 2, max = 3, message = "Country code must be between 2 and 3 characters")
    private String countryCode;

    @Column(name = "territory_code", length = 10, nullable = false)
    @NotBlank(message = "Territory code is required")
    @Size(min = 2, max = 10, message = "Territory code must be between 2 and 10 characters")
    private String territoryCode;

    @Column(name = "territory_name", nullable = false)
    @NotBlank(message = "Territory name is required")
    @Size(min = 2, max = 255, message = "Territory name must be between 2 and 255 characters")
    private String territoryName;

    @Column(name = "territory_type", length = 50, nullable = false)
    @NotBlank(message = "Territory type is required")
    @Pattern(regexp = "^(DEPARTMENT|PROVINCE|STATE|REGION)$", 
            message = "Territory type must be: DEPARTMENT, PROVINCE, STATE, or REGION")
    private String territoryType;

    @Column(name = "parent_territory_id")
    private UUID parentTerritoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_territory_id", insertable = false, updatable = false)
    @ToString.Exclude
    private Territory parentTerritory;

    @Column(name = "status_id", nullable = false)
    @NotNull(message = "Status ID is required")
    private UUID statusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_territory_status"))
    @ToString.Exclude
    private StatusEntity status;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Checks if the territory is active
     */
    public boolean isActiveTerritory() {
        return isActive != null && isActive;
    }

    /**
     * Gets the full territory identifier (country-territory)
     */
    public String getFullCode() {
        return countryCode + "-" + territoryCode;
    }
}

