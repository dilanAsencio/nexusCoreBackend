package com.nexuscore.common.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonValue;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name = "tenants", schema = "public",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"subdomain"}),
           @UniqueConstraint(columnNames = {"schema_name"})
       },
       indexes = {
           @Index(name = "idx_tenant_subdomain", columnList = "subdomain"),
           @Index(name = "idx_tenant_schema", columnList = "schema_name"),
           @Index(name = "idx_tenant_active", columnList = "is_active")
       })
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantEntity {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "subdomain", nullable = false, length = 50)
    private String subdomain;

    @Column(name = "schema_name", nullable = false, length = 50)
    private String schemaName;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_type", nullable = false, length = 20)
    @Builder.Default
    private PlanType planType = PlanType.bronce;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "subscription_start_date")
    private LocalDateTime subscriptionStartDate;

    @Column(name = "subscription_end_date")
    private LocalDateTime subscriptionEndDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


    /**
     * Enumeration representing different subscription plan types for tenants.
     * Each plan type has specific characteristics including a display name,
     * maximum number of allowed users, and a description.
     * 
     * Plans available:
     * - bronce: Basic plan for small institutions (1,000 users max)
     * - plata: Standard plan for medium institutions (10,000 users max)
     * - oro: Premium plan for large institutions (unlimited users)
     * 
     * @since 1.0
     */
    public enum PlanType {
        bronce("bronce", 1000, "Plan básico para instituciones pequeñas"),
        plata("plata", 10000, "Plan estándar para instituciones medianas"),
        oro("oro", Integer.MAX_VALUE, "Plan premium para instituciones grandes");

        private final String displayName;
        private final int maxUsers;
        private final String description;

        PlanType(String displayName, int maxUsers, String description) {
            this.displayName = displayName;
            this.maxUsers = maxUsers;
            this.description = description;
        }

        @JsonValue
        public String getDisplayName() {
            return displayName;
        }

        public int getMaxUsers() {
            return maxUsers;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Checks if the tenant's subscription is currently active.
     * 
     * The subscription is considered active if all the following conditions are met:
     * - The tenant itself is active
     * - Current date is not before subscription start date (if set)
     * - Current date is not after subscription end date (if set)
     * 
     * If start/end dates are null, those specific date checks are ignored.
     *
     * @return true if the subscription is active, false otherwise
     */
    public boolean isSubscriptionActive() {
        if (!isActive) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        return (subscriptionStartDate == null || !now.isBefore(subscriptionStartDate)) &&
               (subscriptionEndDate == null || !now.isAfter(subscriptionEndDate));
    }

    /**
     * Retrieves the maximum number of users allowed for the current plan type.
     * 
     * @return The maximum number of users permitted under the current plan
     */
    public int getMaxUsersForPlan() {
        return planType.getMaxUsers();
    }

    /**
     * Determines if the tenant can add more users based on the current user count and plan limits.
     *
     * @param currentUserCount The current number of users in the tenant
     * @return true if more users can be added, false if the maximum user limit for the plan has been reached
     */
    public double getUserUsagePercentage(int currentUserCount) {
        int maxUsers = getMaxUsersForPlan();
        if (maxUsers == Integer.MAX_VALUE) {
            return 0.0;
        }
        
        return ((double) currentUserCount / maxUsers) * 100.0;
    }

    /**
     * Lifecycle callback method executed before persisting a new tenant entity.
     * This method initializes default values for various fields if they are not already set:
     * 
     * - Sets createdAt and updatedAt timestamps to current time if null
     * - Generates schema name based on subdomain if not provided
     * - Sets maximum users based on plan type if not specified
     * 
     * Schema name is generated by prefixing "tenant_" to the lowercase subdomain
     * with special characters replaced by underscores.
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        
        if (schemaName == null || schemaName.isEmpty()) {
            schemaName = "tenant_" + subdomain.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        }
        
        if (maxUsers == null) {
            maxUsers = planType.getMaxUsers();
        }
    }

    /**
     * Hook method called before an entity is updated in the database.
     * Updates the 'updatedAt' field with the current timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}