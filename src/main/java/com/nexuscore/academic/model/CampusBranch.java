package com.nexuscore.academic.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.model.Territory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Entity representing a Branch of a Campus in the system.
 * Maps the 'campus_branch' table in the specific tenant schema.
 */
@Entity
@Table(name = "campus_branch", indexes = {
        @Index(name = "idx_branch_by_campus", columnList = "campus_id"),
        @Index(name = "idx_branch_active", columnList = "is_active"),
        @Index(name = "idx_branch_city", columnList = "city"),
        @Index(name = "idx_branch_department", columnList = "department"),
        @Index(name = "idx_branch_created_at", columnList = "created_at"),
        @Index(name = "idx_branch_name_campus", columnList = "name, campus_id"),
        @Index(name = "idx_branch_location", columnList = "department, city"),
        @Index(name = "idx_branch_territory_id", columnList = "territory_id"),
        @Index(name = "idx_branch_status_id", columnList = "status_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = { "photos" })
public class CampusBranch {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "campus_id", nullable = false)
    @NotNull(message = "Campus ID is required")
    private UUID campusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", insertable = false, updatable = false)
    @JsonIgnore
    private Campus campus;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "Branch name is required")
    @Size(min = 2, max = 255, message = "Branch name must be between 2 and 255 characters")
    private String name;

    /*
     * STRUCTURED ADDRESS
     */
    @Column(name = "street_type", length = 20)
    @Size(max = 20, message = "Street type must not exceed 20 characters")
    private String streetType;

    @Column(name = "street_name")
    @Size(max = 255, message = "Street name must not exceed 255 characters")
    private String streetName;

    @Column(name = "number_primary", length = 20)
    @Size(max = 20, message = "Primary number must not exceed 20 characters")
    private String numberPrimary;

    @Column(name = "complement_primary", length = 50)
    @Size(max = 50, message = "Primary complement must not exceed 50 characters")
    private String complementPrimary;

    @Column(name = "number_secondary", length = 20)
    @Size(max = 20, message = "Secondary number must not exceed 20 characters")
    private String numberSecondary;

    @Column(name = "complement_secondary", length = 50)
    @Size(max = 50, message = "Secondary complement must not exceed 50 characters")
    private String complementSecondary;

    @Column(name = "department", length = 100)
    @NotBlank(message = "Department is required")
    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    private String department;

    @Column(name = "city", length = 100)
    @NotBlank(message = "City is required")
    @Size(min = 2, max = 100, message = "City must be between 2 and 100 characters")
    private String city;

    @Column(name = "neighborhood", length = 100)
    @Size(max = 100, message = "Neighborhood must not exceed 100 characters")
    private String neighborhood;

    @Column(name = "territory_id")
    private UUID territoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "territory_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_branch_territory_id"))
    @JsonIgnore
    private Territory territoryEntity;

    @Column(name = "status_id", nullable = false)
    @NotNull(message = "Status ID is required")
    private UUID statusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_branch_status"))
    @JsonIgnore
    private StatusEntity status;

    @Column(name = "calendar_type", length = 50)
    @Pattern(regexp = "^(SEMESTER|TRIMESTER|BIMESTER)$", message = "Calendar type must be: Semester, Trimester OR Bimester")
    private String calendarType;

    @Column(name = "longitude", precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "latitude", precision = 10, scale = 6)
    private BigDecimal latitude;

    /*
     * BRANCH PHOTOS
     */
    /**
     * List of branch photo URLs stored as JSONB.
     * Allows multiple photos per branch to show facilities.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "photos", columnDefinition = "jsonb")
    @Size(max = 20, message = "Maximum 20 photos allowed per branch")
    @Builder.Default
    private List<String> photos = new ArrayList<>();

    /*
     * BRANCH FEATURES
     */
    @Column(name = "has_green_zones", nullable = false)
    @Builder.Default
    private boolean hasGreenZones = false;

    @Column(name = "has_laboratory", nullable = false)
    @Builder.Default
    private boolean hasLaboratory = false;

    @Column(name = "has_sports_zones", nullable = false)
    @Builder.Default
    private boolean hasSportsZones = false;

    /*
     * CONTROL FIELDS
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /*
     * LIFECYCLE METHODS
     */
    @PrePersist
    void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.photos == null) {
            this.photos = new ArrayList<>();
        }
        normalizeAddressFields();
    }

    @PreUpdate
    void preUpdate() {
        normalizeAddressFields();
    }

    private void normalizeAddressFields() {
        this.city = normalizeText(this.city);
        this.department = normalizeText(this.department);
        this.neighborhood = normalizeText(this.neighborhood);
        this.streetType = normalizeText(this.streetType);
        this.streetName = normalizeText(this.streetName);
    }

    private String normalizeText(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        return text.trim();
    }

    /*
     * BUSINESS METHODS
     */
    /**
     * Builds the complete formatted address
     */
    @JsonIgnore
    public String getFullAddress() {
        StringBuilder address = new StringBuilder();

        if (StringUtils.hasText(streetType)) {
            address.append(streetType).append(" ");
        }
        if (StringUtils.hasText(streetName)) {
            address.append(streetName);
        }
        if (StringUtils.hasText(numberPrimary)) {
            address.append(" #").append(numberPrimary);
        }
        if (StringUtils.hasText(complementPrimary)) {
            address.append(complementPrimary);
        }
        if (StringUtils.hasText(numberSecondary)) {
            address.append("-").append(numberSecondary);
        }
        if (StringUtils.hasText(complementSecondary)) {
            address.append(" ").append(complementSecondary);
        }
        if (StringUtils.hasText(neighborhood)) {
            address.append(", ").append(neighborhood);
        }
        if (StringUtils.hasText(city)) {
            address.append(", ").append(city);
        }
        if (StringUtils.hasText(department)) {
            address.append(", ").append(department);
        }

        return address.toString().trim();
    }

    /**
     * Gets the primary address (without complements)
     */
    @JsonIgnore
    public String getPrimaryAddress() {
        StringBuilder address = new StringBuilder();

        if (StringUtils.hasText(streetType)) {
            address.append(streetType).append(" ");
        }
        if (StringUtils.hasText(streetName)) {
            address.append(streetName);
        }
        if (StringUtils.hasText(numberPrimary)) {
            address.append(" #").append(numberPrimary);
        }
        if (StringUtils.hasText(numberSecondary)) {
            address.append("-").append(numberSecondary);
        }

        return address.toString().trim();
    }

    /**
     * Checks if the branch is operational
     */
    @JsonIgnore
    public boolean isOperational() {
        return isActive && hasCompleteBasicInfo();
    }

    /**
     * Checks if it has complete basic information
     */
    @JsonIgnore
    public boolean hasCompleteBasicInfo() {
        return StringUtils.hasText(name) &&
                StringUtils.hasText(city) &&
                StringUtils.hasText(department);
    }

    /**
     * Checks if it has a complete address
     */
    @JsonIgnore
    public boolean hasCompleteAddress() {
        return hasCompleteBasicInfo() &&
                StringUtils.hasText(streetType) &&
                StringUtils.hasText(streetName) &&
                StringUtils.hasText(numberPrimary);
    }

    /**
     * Gets the list of available features
     */
    @JsonIgnore
    public List<String> getAvailableFeatures() {
        List<String> features = new ArrayList<>();

        if (hasGreenZones) {
            features.add("Green Zones");
        }
        if (hasLaboratory) {
            features.add("Laboratory");
        }
        if (hasSportsZones) {
            features.add("Sports Zones");
        }

        return features;
    }

    /**
     * Counts the total available features
     */
    @JsonIgnore
    public int getTotalFeatures() {
        int count = 0;
        if (hasGreenZones)
            count++;
        if (hasLaboratory)
            count++;
        if (hasSportsZones)
            count++;
        return count;
    }

    /**
     * Checks if it has photos
     */
    @JsonIgnore
    public boolean hasPhotos() {
        return photos != null && !photos.isEmpty();
    }

    /**
     * Gets the number of photos
     */
    @JsonIgnore
    public int getPhotoCount() {
        return photos != null ? photos.size() : 0;
    }

    /**
     * Adds a photo if it does not exist
     */
    public boolean addPhoto(String photoUrl) {
        if (!StringUtils.hasText(photoUrl)) {
            return false;
        }

        if (this.photos == null) {
            this.photos = new ArrayList<>();
        }

        if (!this.photos.contains(photoUrl)) {
            this.photos.add(photoUrl);
            return true;
        }

        return false;
    }

    /**
     * Removes a specific photo
     */
    public boolean removePhoto(String photoUrl) {
        if (photos != null) {
            return photos.remove(photoUrl);
        }
        return false;
    }

    /**
     * Gets valid photos (non-empty URLs)
     */
    @JsonIgnore
    public List<String> getValidPhotos() {
        if (photos == null) {
            return new ArrayList<>();
        }

        return photos.stream()
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    /**
     * Cleans invalid photos
     */
    public void cleanInvalidPhotos() {
        if (photos != null) {
            photos.removeIf(photo -> !StringUtils.hasText(photo));
        }
    }

    /**
     * Gets a summary of the branch
     */
    @JsonIgnore
    public String getBranchSummary() {
        StringBuilder summary = new StringBuilder();

        summary.append(name);

        if (StringUtils.hasText(city)) {
            summary.append(" - ").append(city);
        }

        List<String> features = getAvailableFeatures();
        if (!features.isEmpty()) {
            summary.append(" (").append(String.join(", ", features)).append(")");
        }

        return summary.toString();
    }

    /**
     * Checks if the branch is in a specific city
     */
    public boolean isInCity(String cityName) {
        return this.city != null && this.city.equalsIgnoreCase(cityName);
    }

    /**
     * Checks if the branch is in a specific department
     */
    public boolean isInDepartment(String departmentName) {
        return this.department != null && this.department.equalsIgnoreCase(departmentName);
    }

    /*
     * EQUALS AND HASHCODE
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        CampusBranch that = (CampusBranch) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(campusId, that.campusId) &&
                Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, campusId, name);
    }

    /*
     * HELPER METHODS FOR BUILDER
     */
    /**
     * Helper method to add a photo after creating the instance
     */
    public CampusBranch withPhoto(String photoUrl) {
        addPhoto(photoUrl);
        return this;
    }

    /**
     * Helper method to set all features
     */
    public CampusBranch withAllFeatures() {
        this.hasGreenZones = true;
        this.hasLaboratory = true;
        this.hasSportsZones = true;
        return this;
    }
}