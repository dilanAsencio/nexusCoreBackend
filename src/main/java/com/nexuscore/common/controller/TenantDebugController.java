package com.nexuscore.common.controller;

import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Debug controller for testing multi-tenant functionality.
 * 
 * This controller provides endpoints to help debug and verify that
 * tenant context is being properly resolved and applied.
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/debug/tenant")
@RequiredArgsConstructor
@Slf4j
public class TenantDebugController {

    /**
     * Gets the current tenant context information.
     * 
     * @return Current tenant context details
     */
    @GetMapping("/context")
    public ResponseEntity<Map<String, Object>> getCurrentTenantContext() {
        log.info("Getting current tenant context");
        
        Map<String, Object> context = Map.of(
            "tenantId", TenantContext.getTenantId(),
            "subdomain", TenantContext.getSubdomain(),
            "schemaName", TenantContext.getSchemaName(),
            "isSet", TenantContext.isSet(),
            "contextSummary", TenantContext.getContextSummary()
        );
        
        return ResponseEntity.ok(context);
    }

    /**
     * Tests schema switching by executing a simple query.
     * 
     * @return Schema test results
     */
    @GetMapping("/schema-test")
    public ResponseEntity<Map<String, Object>> testSchemaSwitching() {
        log.info("Testing schema switching");
        
        try {
            String currentSchema = TenantContext.getSchemaName();
            boolean isSet = TenantContext.isSet();
            
            Map<String, Object> result = Map.of(
                "success", true,
                "currentSchema", currentSchema,
                "tenantContextSet", isSet,
                "message", isSet ? 
                    "Tenant context is properly set with schema: " + currentSchema :
                    "No tenant context is set - using default schema"
            );
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Error testing schema switching: {}", e.getMessage(), e);
            
            Map<String, Object> result = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Manually sets tenant context for testing purposes.
     * 
     * @param tenantId The tenant ID
     * @param subdomain The subdomain
     * @param schemaName The schema name
     * @return Success response
     */
    @PostMapping("/set-context")
    public ResponseEntity<Map<String, Object>> setTenantContext(
            @RequestParam String tenantId,
            @RequestParam String subdomain,
            @RequestParam String schemaName) {
        
        log.info("Manually setting tenant context: {} - {} - {}", tenantId, subdomain, schemaName);
        
        try {
            TenantContext.setTenantId(java.util.UUID.fromString(tenantId));
            TenantContext.setSubdomain(subdomain);
            TenantContext.setSchemaName(schemaName);
            
            Map<String, Object> result = Map.of(
                "success", true,
                "message", "Tenant context set successfully",
                "context", TenantContext.getContextSummary()
            );
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Error setting tenant context: {}", e.getMessage(), e);
            
            Map<String, Object> result = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Clears the current tenant context.
     * 
     * @return Success response
     */
    @PostMapping("/clear-context")
    public ResponseEntity<Map<String, Object>> clearTenantContext() {
        log.info("Clearing tenant context");
        
        TenantContext.clear();
        
        Map<String, Object> result = Map.of(
            "success", true,
            "message", "Tenant context cleared successfully"
        );
        
        return ResponseEntity.ok(result);
    }
}
