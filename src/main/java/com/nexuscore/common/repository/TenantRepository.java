package com.nexuscore.common.repository;

import com.nexuscore.common.model.TenantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing tenant entities in the NexusCore system.
 * Provides methods for CRUD operations and specialized queries related to tenants.
 * 
 * @author Secure Core Consulting
 * @version 1.0
 */
@Repository
public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {
    
    Optional<TenantEntity> findBySubdomain(String subdomain);
    
    Optional<TenantEntity> findBySchemaName(String schemaName);
    
    Optional<TenantEntity> findBySubdomainAndIsActive(String subdomain, Boolean isActive);
    
    Optional<TenantEntity> findByIdAndIsActive(UUID id, Boolean isActive);
    
    List<TenantEntity> findByIsActive(Boolean isActive);
    
    Page<TenantEntity> findByIsActive(Boolean isActive, Pageable pageable);
    
    List<TenantEntity> findByPlanTypeAndIsActive(TenantEntity.PlanType planType, Boolean isActive);
    
    @Query("SELECT COUNT(t) FROM TenantEntity t WHERE t.planType = :planType AND t.isActive = true")
    Long countByPlanType(@Param("planType") TenantEntity.PlanType planType);
    
    @Query("SELECT t FROM TenantEntity t WHERE t.isActive = true AND " +
           "(t.subscriptionEndDate IS NULL OR t.subscriptionEndDate > CURRENT_TIMESTAMP)")
    List<TenantEntity> findActiveSubscriptions();
    
    @Query("SELECT t FROM TenantEntity t WHERE t.isActive = true AND " +
           "t.subscriptionEndDate IS NOT NULL AND t.subscriptionEndDate <= :threshold")
    List<TenantEntity> findExpiringSubscriptions(@Param("threshold") LocalDateTime threshold);
    
    @Query("SELECT t FROM TenantEntity t WHERE t.isActive = true AND " +
           "t.subscriptionEndDate IS NOT NULL AND t.subscriptionEndDate < CURRENT_TIMESTAMP")
    List<TenantEntity> findExpiredSubscriptions();
    
    @Query("SELECT t FROM TenantEntity t WHERE " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.subdomain) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.contactEmail) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<TenantEntity> searchTenants(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM TenantEntity t WHERE t.isActive = true")
    Long countActiveTenants();
    
    @Query("SELECT t.planType, COUNT(t) FROM TenantEntity t WHERE t.isActive = true GROUP BY t.planType")
    List<Object[]> getTenantCountByPlanType();
    
    @Query("SELECT COUNT(t) FROM TenantEntity t WHERE t.createdAt >= :since")
    Long countTenantsCreatedSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT t FROM TenantEntity t WHERE t.isActive = true AND " +
           "(SELECT COUNT(u) FROM UserEntity u WHERE u.tenantId = t.id AND u.isActive = true) >= (t.maxUsers * 0.9)")
    List<TenantEntity> findTenantsNearUserLimit();
    
    @Query("SELECT t.id, COUNT(u) FROM TenantEntity t LEFT JOIN UserEntity u ON u.tenantId = t.id AND u.isActive = true " +
           "WHERE t.isActive = true GROUP BY t.id")
    List<Object[]> getUserCountPerTenant();

    
    boolean existsBySubdomain(String subdomain);
    
    boolean existsBySchemaName(String schemaName);
    
    boolean existsBySubdomainAndIdNot(String subdomain, UUID id);
    
    boolean existsBySchemaNameAndIdNot(String schemaName, UUID id);
    
    boolean existsByContactEmailAndIdNot(String contactEmail, UUID id);
    
    List<TenantEntity> findByContactEmail(String contactEmail);
    
    @Query("SELECT t FROM TenantEntity t WHERE t.contactEmail IS NOT NULL AND t.isActive = true")
    List<TenantEntity> findTenantsWithContactEmail();
    
    @Modifying
    @Query("UPDATE TenantEntity t SET t.isActive = :isActive WHERE t.id IN :tenantIds")
    int bulkUpdateActiveStatus(@Param("tenantIds") List<UUID> tenantIds, @Param("isActive") Boolean isActive);
    
    @Modifying
    @Query("UPDATE TenantEntity t SET t.planType = :planType WHERE t.id = :tenantId")
    int updatePlanType(@Param("tenantId") UUID tenantId, @Param("planType") TenantEntity.PlanType planType);
    
    @Query("SELECT t FROM TenantEntity t WHERE t.isActive = false AND t.updatedAt < :threshold")
    List<TenantEntity> findInactiveTenantsOlderThan(@Param("threshold") LocalDateTime threshold);
    
    @Query("SELECT DISTINCT t.schemaName FROM TenantEntity t WHERE t.isActive = true")
    List<String> findAllActiveSchemaNames();
    
    @Query("SELECT t.schemaName FROM TenantEntity t WHERE t.id = :tenantId")
    Optional<String> findSchemaNameById(@Param("tenantId") UUID tenantId);

    
    @Query("SELECT " +
           "t.planType, " +
           "COUNT(t) as tenant_count, " +
           "SUM(CASE WHEN t.subscriptionEndDate > CURRENT_TIMESTAMP OR t.subscriptionEndDate IS NULL THEN 1 ELSE 0 END) as active_subscriptions " +
           "FROM TenantEntity t WHERE t.isActive = true GROUP BY t.planType")
    List<Object[]> getSubscriptionAnalytics();
    
    @Query("SELECT " +
           "DATE_TRUNC('month', t.createdAt) as month, " +
           "COUNT(t) as new_tenants " +
           "FROM TenantEntity t " +
           "WHERE t.createdAt >= :startDate " +
           "GROUP BY DATE_TRUNC('month', t.createdAt) " +
           "ORDER BY month")
    List<Object[]> getMonthlyTenantGrowth(@Param("startDate") LocalDateTime startDate);
}