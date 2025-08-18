package com.nexuscore.common.controller;

import com.nexuscore.common.model.TenantEntity;
import com.nexuscore.common.service.TenantProvisioningService;
import com.nexuscore.common.service.TenantSchemaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Controller for managing tenant operations.
 * 
 * This controller provides endpoints for tenant provisioning, management,
 * and schema operations. It's primarily used for administrative purposes.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/admin/tenants")
@RequiredArgsConstructor
@Slf4j
public class TenantController {

    private final TenantProvisioningService tenantProvisioningService;
    private final TenantSchemaService tenantSchemaService;

    /**
     * Creates a new tenant with complete setup.
     * 
     * @param request The tenant creation request
     * @return The created tenant information
     */
    @PostMapping("/provision")
    public ResponseEntity<Map<String, Object>> provisionTenant(@RequestBody TenantProvisionRequest request) {
        log.info("Received tenant provisioning request for: {}", request.getTenantName());
        
        try {
            TenantEntity tenant = tenantProvisioningService.provisionNewTenant(
                request.getTenantName(),
                request.getSubdomain(),
                request.getPlanType(),
                request.getAdminUsername(),
                request.getAdminEmail(),
                request.getAdminPassword()
            );
            
            Map<String, Object> response = Map.of(
                "success", true,
                "tenantId", tenant.getId(),
                "tenantName", tenant.getName(),
                "subdomain", tenant.getSubdomain(),
                "schemaName", tenant.getSchemaName(),
                "message", "Tenant provisioned successfully"
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error provisioning tenant: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Deactivates a tenant.
     * 
     * @param tenantId The tenant ID to deactivate
     * @param dropSchema Whether to drop the tenant schema
     * @return Success response
     */
    @PostMapping("/{tenantId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateTenant(
            @PathVariable UUID tenantId,
            @RequestParam(defaultValue = "false") boolean dropSchema) {
        
        log.info("Deactivating tenant: {} (dropSchema: {})", tenantId, dropSchema);
        
        try {
            tenantProvisioningService.deactivateTenant(tenantId, dropSchema);
            
            Map<String, Object> response = Map.of(
                "success", true,
                "message", "Tenant deactivated successfully"
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error deactivating tenant: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Reactivates a tenant.
     * 
     * @param tenantId The tenant ID to reactivate
     * @return Success response
     */
    @PostMapping("/{tenantId}/reactivate")
    public ResponseEntity<Map<String, Object>> reactivateTenant(@PathVariable UUID tenantId) {
        log.info("Reactivating tenant: {}", tenantId);
        
        try {
            tenantProvisioningService.reactivateTenant(tenantId);
            
            Map<String, Object> response = Map.of(
                "success", true,
                "message", "Tenant reactivated successfully"
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error reactivating tenant: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Gets tenant provisioning statistics.
     * 
     * @return Statistics about tenant provisioning
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getProvisioningStats() {
        log.info("Getting tenant provisioning statistics");
        
        try {
            Map<String, Object> stats = tenantProvisioningService.getProvisioningStats();
            stats.put("success", true);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting provisioning stats: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Validates a tenant schema.
     * 
     * @param schemaName The schema name to validate
     * @return Validation result
     */
    @GetMapping("/schema/{schemaName}/validate")
    public ResponseEntity<Map<String, Object>> validateSchema(@PathVariable String schemaName) {
        log.info("Validating schema: {}", schemaName);
        
        try {
            boolean isValid = tenantSchemaService.validateTenantSchema(schemaName);
            
            Map<String, Object> response = Map.of(
                "success", true,
                "schemaName", schemaName,
                "isValid", isValid,
                "message", isValid ? "Schema is valid" : "Schema is invalid"
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error validating schema: {}", e.getMessage(), e);
            
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Request DTO for tenant provisioning.
     */
    public static class TenantProvisionRequest {
        private String tenantName;
        private String subdomain;
        private TenantEntity.PlanType planType;
        private String adminUsername;
        private String adminEmail;
        private String adminPassword;

        public String getTenantName() { return tenantName; }
        public void setTenantName(String tenantName) { this.tenantName = tenantName; }

        public String getSubdomain() { return subdomain; }
        public void setSubdomain(String subdomain) { this.subdomain = subdomain; }

        public TenantEntity.PlanType getPlanType() { return planType; }
        public void setPlanType(TenantEntity.PlanType planType) { this.planType = planType; }

        public String getAdminUsername() { return adminUsername; }
        public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }

        public String getAdminEmail() { return adminEmail; }
        public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }

        public String getAdminPassword() { return adminPassword; }
        public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }
    }
}
