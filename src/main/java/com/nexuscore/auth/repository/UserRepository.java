package com.nexuscore.auth.repository;

import com.nexuscore.auth.model.UserEntity;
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
 * Repository for user management in the authentication module
 * 
 * Provides CRUD operations and specialized queries for users,
 * with support for multi-tenant isolation, authentication, and security
 * features.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

       // ==========================================
       // AUTHENTICATION QUERIES
       // ==========================================

       /**
        * Finds user by username and active status
        * Used for authentication
        * 
        * @param username Username to search for
        * @return Optional user entity
        */
       Optional<UserEntity> findByUsernameAndIsActiveTrue(String username);

       /**
        * Finds user by email and active status
        * Alternative authentication method
        * 
        * @param email Email to search for
        * @return Optional user entity
        */
       Optional<UserEntity> findByEmailAndIsActiveTrue(String email);

       /**
        * Finds user by username or email for authentication
        * Supports login with either username or email
        * 
        * @param username Username to search for
        * @param email    Email to search for
        * @return Optional user entity
        */
       @Query("SELECT u FROM UserEntity u WHERE (u.username = :username OR u.email = :email) AND u.isActive = true")
       Optional<UserEntity> findByUsernameOrEmail(@Param("username") String username, @Param("email") String email);

       // ==========================================
       // MULTI-TENANT QUERIES
       // ==========================================

       /**
        * Finds user by username within specific tenant
        * Ensures tenant isolation
        * 
        * @param tenantId Tenant UUID
        * @param username Username to search for
        * @return Optional user entity
        */
       Optional<UserEntity> findByTenantIdAndUsernameAndIsActiveTrue(UUID tenantId, String username);

       /**
        * Finds user by email within specific tenant
        * 
        * @param tenantId Tenant UUID
        * @param email    Email to search for
        * @return Optional user entity
        */
       Optional<UserEntity> findByTenantIdAndEmailAndIsActiveTrue(UUID tenantId, String email);

       /**
        * Finds all active users for a specific tenant
        * 
        * @param tenantId Tenant UUID
        * @param pageable Pagination parameters
        * @return Page of user entities
        */
       Page<UserEntity> findByTenantIdAndIsActiveTrue(UUID tenantId, Pageable pageable);

       /**
        * Counts active users for a specific tenant
        * 
        * @param tenantId Tenant UUID
        * @return Count of active users
        */
       Long countByTenantIdAndIsActiveTrue(UUID tenantId);

       // ==========================================
       // PASSWORD RESET QUERIES
       // ==========================================

       /**
        * Finds user by password reset token
        * Used for password reset validation
        * 
        * @param resetToken Password reset token
        * @return Optional user entity
        */
       Optional<UserEntity> findByPasswordResetToken(String resetToken);

       /**
        * Finds user by valid password reset token
        * Checks token existence and expiration
        * 
        * @param resetToken  Password reset token
        * @param currentTime Current timestamp
        * @return Optional user entity
        */
       @Query("SELECT u FROM UserEntity u WHERE u.passwordResetToken = :resetToken " +
                     "AND u.passwordResetTokenExpiry > :currentTime AND u.isActive = true")
       Optional<UserEntity> findByValidPasswordResetToken(@Param("resetToken") String resetToken,
                     @Param("currentTime") LocalDateTime currentTime);

       // ==========================================
       // EMAIL VERIFICATION QUERIES
       // ==========================================

       /**
        * Finds user by email verification token
        * 
        * @param verificationToken Email verification token
        * @return Optional user entity
        */
       Optional<UserEntity> findByEmailVerificationToken(String verificationToken);

       /**
        * Finds user by valid email verification token
        * 
        * @param verificationToken Email verification token
        * @param currentTime       Current timestamp
        * @return Optional user entity
        */
       @Query("SELECT u FROM UserEntity u WHERE u.emailVerificationToken = :verificationToken " +
                     "AND u.emailVerificationTokenExpiry > :currentTime AND u.isActive = true")
       Optional<UserEntity> findByValidEmailVerificationToken(@Param("verificationToken") String verificationToken,
                     @Param("currentTime") LocalDateTime currentTime);

       // ==========================================
       // ACCOUNT SECURITY QUERIES
       // ==========================================

       /**
        * Finds locked accounts that should be unlocked
        * 
        * @param maxFailedAttempts    Maximum failed attempts threshold
        * @param lockoutExpiredBefore Timestamp before which lockouts are expired
        * @return List of user entities to unlock
        */
       @Query("SELECT u FROM UserEntity u WHERE u.failedAttempts >= :maxFailedAttempts " +
                     "AND u.lastFailedLogin < :lockoutExpiredBefore AND u.isActive = true")
       List<UserEntity> findAccountsToUnlock(@Param("maxFailedAttempts") Integer maxFailedAttempts,
                     @Param("lockoutExpiredBefore") LocalDateTime lockoutExpiredBefore);

       /**
        * Finds users with first login status
        * 
        * @param tenantId Tenant UUID
        * @param pageable Pagination parameters
        * @return Page of users requiring password change
        */
       Page<UserEntity> findByTenantIdAndIsFirstLoginTrueAndIsActiveTrue(UUID tenantId, Pageable pageable);

       // ==========================================
       // SEARCH AND FILTER QUERIES
       // ==========================================

       /**
        * Searches users by multiple criteria within tenant
        * 
        * @param tenantId Tenant UUID
        * @param search   Search term for username, email, first name, last name
        * @param pageable Pagination parameters
        * @return Page of matching user entities
        */
       @Query("SELECT u FROM UserEntity u WHERE u.tenantId = :tenantId " +
                     "AND (LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) " +
                     "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                     "OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                     "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                     "AND u.isActive = true")
       Page<UserEntity> searchUsers(@Param("tenantId") UUID tenantId,
                     @Param("search") String search,
                     Pageable pageable);

       /**
        * Finds users by role within tenant
        * 
        * @param tenantId Tenant UUID
        * @param roleName Role name to filter by
        * @param pageable Pagination parameters
        * @return Page of users with specified role
        */
       @Query("SELECT DISTINCT u FROM UserEntity u JOIN u.roles r " +
                     "WHERE u.tenantId = :tenantId AND r.name = :roleName AND u.isActive = true")
       Page<UserEntity> findByTenantIdAndRoleName(@Param("tenantId") UUID tenantId,
                     @Param("roleName") String roleName,
                     Pageable pageable);

       // ==========================================
       // VALIDATION QUERIES
       // ==========================================

       /**
        * Checks if username exists within tenant
        * 
        * @param tenantId Tenant UUID
        * @param username Username to check
        * @return true if username exists
        */
       boolean existsByTenantIdAndUsername(UUID tenantId, String username);

       /**
        * Checks if email exists within tenant
        * 
        * @param tenantId Tenant UUID
        * @param email    Email to check
        * @return true if email exists
        */
       boolean existsByTenantIdAndEmail(UUID tenantId, String email);

       /**
        * Checks if username exists within tenant excluding specific user
        * 
        * @param tenantId Tenant UUID
        * @param username Username to check
        * @param userId   User ID to exclude
        * @return true if username exists for another user
        */
       boolean existsByTenantIdAndUsernameAndIdNot(UUID tenantId, String username, UUID userId);

       /**
        * Checks if email exists within tenant excluding specific user
        * 
        * @param tenantId Tenant UUID
        * @param email    Email to check
        * @param userId   User ID to exclude
        * @return true if email exists for another user
        */
       boolean existsByTenantIdAndEmailAndIdNot(UUID tenantId, String email, UUID userId);

       // ==========================================
       // STATISTICS QUERIES
       // ==========================================

       /**
        * Gets user registration statistics by date range
        * 
        * @param tenantId  Tenant UUID
        * @param startDate Start date for statistics
        * @param endDate   End date for statistics
        * @return List of registration counts by date
        */
       @Query("SELECT DATE(u.createdAt), COUNT(u) FROM UserEntity u " +
                     "WHERE u.tenantId = :tenantId AND u.createdAt BETWEEN :startDate AND :endDate " +
                     "GROUP BY DATE(u.createdAt) ORDER BY DATE(u.createdAt)")
       List<Object[]> getUserRegistrationStats(@Param("tenantId") UUID tenantId,
                     @Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate);

       /**
        * Gets user activity statistics
        * 
        * @param tenantId           Tenant UUID
        * @param daysSinceLastLogin Days since last login threshold
        * @return Count of inactive users
        */
       @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.tenantId = :tenantId " +
                     "AND u.isActive = true AND (u.lastLogin IS NULL OR u.lastLogin < :threshold)")
       Long countInactiveUsers(@Param("tenantId") UUID tenantId,
                     @Param("threshold") LocalDateTime threshold);

       // ==========================================
       // BATCH OPERATIONS
       // ==========================================

       /**
        * Bulk update user active status
        * 
        * @param userIds   List of user IDs to update
        * @param isActive  New active status
        * @param updatedBy User ID performing the update
        * @return Number of affected rows
        */
       @Modifying
       @Query("UPDATE UserEntity u SET u.isActive = :isActive, u.updatedBy = :updatedBy, " +
                     "u.updatedAt = CURRENT_TIMESTAMP WHERE u.id IN :userIds")
       int bulkUpdateActiveStatus(@Param("userIds") List<UUID> userIds,
                     @Param("isActive") Boolean isActive,
                     @Param("updatedBy") UUID updatedBy);

       /**
        * Bulk reset failed login attempts
        * 
        * @param userIds List of user IDs to reset
        * @return Number of affected rows
        */
       @Modifying
       @Query("UPDATE UserEntity u SET u.failedAttempts = 0, u.lastFailedLogin = NULL, " +
                     "u.updatedAt = CURRENT_TIMESTAMP WHERE u.id IN :userIds")
       int bulkResetFailedAttempts(@Param("userIds") List<UUID> userIds);

       // ==========================================
       // MAINTENANCE QUERIES
       // ==========================================

       /**
        * Clears expired password reset tokens
        * 
        * @param currentTime Current timestamp
        * @return Number of affected rows
        */
       @Modifying
       @Query("UPDATE UserEntity u SET u.passwordResetToken = NULL, " +
                     "u.passwordResetTokenExpiry = NULL, u.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE u.passwordResetTokenExpiry < :currentTime")
       int clearExpiredPasswordResetTokens(@Param("currentTime") LocalDateTime currentTime);

       /**
        * Clears expired email verification tokens
        * 
        * @param currentTime Current timestamp
        * @return Number of affected rows
        */
       @Modifying
       @Query("UPDATE UserEntity u SET u.emailVerificationToken = NULL, " +
                     "u.emailVerificationTokenExpiry = NULL, u.updatedAt = CURRENT_TIMESTAMP " +
                     "WHERE u.emailVerificationTokenExpiry < :currentTime")
       int clearExpiredEmailVerificationTokens(@Param("currentTime") LocalDateTime currentTime);

       // ==========================================
       // SOFT DELETE OPERATIONS
       // ==========================================

       /**
        * Soft delete user by setting active status to false
        * 
        * @param userId    User ID to soft delete
        * @param updatedBy User ID performing the deletion
        * @return Number of affected rows
        */
       @Modifying
       @Query("UPDATE UserEntity u SET u.isActive = false, u.updatedBy = :updatedBy, " +
                     "u.updatedAt = CURRENT_TIMESTAMP WHERE u.id = :userId")
       int softDeleteUser(@Param("userId") UUID userId, @Param("updatedBy") UUID updatedBy);

       /**
        * Finds user by username or email within specific tenant
        * Used by CustomUserDetailsService for tenant-aware authentication
        * 
        * @param usernameOrEmail Username or email to search for
        * @param tenantId        Tenant UUID to scope the search
        * @return Optional user entity
        */
       @Query("SELECT u FROM UserEntity u WHERE (u.username = :usernameOrEmail OR u.email = :usernameOrEmail) " +
                     "AND u.tenantId = :tenantId AND u.isActive = true")
       Optional<UserEntity> findByUsernameOrEmailAndTenantId(@Param("usernameOrEmail") String usernameOrEmail,
                     @Param("tenantId") UUID tenantId);

       /**
        * Finds user by ID within specific tenant
        * Used for loading user details when you have user ID from JWT token
        * 
        * @param userId   User ID to search for
        * @param tenantId Tenant UUID to scope the search
        * @return Optional user entity
        */
       @Query("SELECT u FROM UserEntity u WHERE u.id = :userId AND u.tenantId = :tenantId AND u.isActive = true")
       Optional<UserEntity> findByIdAndTenantId(@Param("userId") UUID userId,
                     @Param("tenantId") UUID tenantId);

    Optional<UserEntity> findByTenantIdAndEmail(UUID tenantId, String email);

       Optional<UserEntity> findByTenantIdAndUsername(UUID tenantId, String username);
}