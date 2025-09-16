package com.nexuscore.academic.controller;

import com.nexuscore.academic.dto.BranchCreateDto;
import com.nexuscore.academic.dto.BranchUpdateDto;
import com.nexuscore.academic.dto.BranchResponseDto;
import com.nexuscore.academic.service.CampusBranchService;
import com.nexuscore.common.exception.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/campus")
@RequiredArgsConstructor
@Tag(name = "Campus Branch Management", description = "Campus branch (sede) management endpoints")
@CrossOrigin(origins = { "http://localhost:3000", "https://*.nexuscore.com" })
public class CampusBranchController {

    private final CampusBranchService campusBranchService;

    @PostMapping("/{campusId}/branches")
    @Operation(summary = "Create new campus branch", description = "Creates a new branch (sede) for the specified campus")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Branch created successfully",
            content = @Content(schema = @Schema(implementation = BranchResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Branch name already exists for this campus"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<BranchResponseDto>> createBranch(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @Valid @RequestBody BranchCreateDto createDto,
            Authentication auth) {
        
        log.info("Creating new branch '{}' for campus: {} by user: {}", 
                createDto.getName(), campusId, auth.getName());
        
        BranchResponseDto response = campusBranchService.createBranch(campusId, createDto);
        
        log.info("Branch created successfully with ID: {} for campus: {}", response.getId(), campusId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Branch created successfully", response));
    }

    @GetMapping("/{campusId}/branches")
    @Operation(summary = "List campus branches", description = "Retrieves paginated list of branches for a specific campus")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Branches retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Page<BranchResponseDto>>> listBranches(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "Filter by branch name") @RequestParam(required = false) String name,
            @Parameter(description = "Filter by city") @RequestParam(required = false) String city,
            @Parameter(description = "Filter by department") @RequestParam(required = false) String department,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "Search text") @RequestParam(required = false) String search,
            Authentication auth) {
        
        log.debug("Listing branches for campus: {} by user: {} with filters - name: {}, city: {}, department: {}, isActive: {}, search: {}", 
                campusId, auth.getName(), name, city, department, isActive, search);
        
        Page<BranchResponseDto> branches = campusBranchService.listBranches(
                campusId, pageable, name, city, department, isActive, search);
        
        return ResponseEntity.ok(ApiResponse.success("Branches retrieved successfully", branches));
    }

    @GetMapping("/{campusId}/branches/{branchId}")
    @Operation(summary = "Get branch by ID", description = "Retrieves a specific branch by its ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Branch retrieved successfully",
            content = @Content(schema = @Schema(implementation = BranchResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus or branch not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<BranchResponseDto>> getBranchById(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @Parameter(description = "Branch ID") @PathVariable UUID branchId,
            Authentication auth) {
        
        log.debug("Getting branch by ID: {} for campus: {} by user: {}", branchId, campusId, auth.getName());
        
        BranchResponseDto branch = campusBranchService.getBranchById(campusId, branchId);
        
        return ResponseEntity.ok(ApiResponse.success("Branch retrieved successfully", branch));
    }

    @PutMapping("/{campusId}/branches/{branchId}")
    @Operation(summary = "Update branch", description = "Updates data of an existing campus branch")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Branch updated successfully",
            content = @Content(schema = @Schema(implementation = BranchResponseDto.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or validation errors"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus or branch not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Branch name already exists for this campus"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<BranchResponseDto>> updateBranch(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @Parameter(description = "Branch ID") @PathVariable UUID branchId,
            @Valid @RequestBody BranchUpdateDto updateDto,
            Authentication auth) {
        
        log.info("Updating branch with ID: {} for campus: {} by user: {}", branchId, campusId, auth.getName());
        
        BranchResponseDto response = campusBranchService.updateBranch(campusId, branchId, updateDto);
        
        log.info("Branch updated successfully with ID: {} for campus: {}", response.getId(), campusId);
        return ResponseEntity.ok(ApiResponse.success("Branch updated successfully", response));
    }

    @DeleteMapping("/{campusId}/branches/{branchId}")
    @Operation(summary = "Delete branch", description = "Soft-deletes a campus branch if no active dependencies exist")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Branch deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus or branch not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409", 
            description = "Cannot delete branch with active dependencies"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteBranch(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            @Parameter(description = "Branch ID") @PathVariable UUID branchId,
            Authentication auth) {
        
        log.info("Deleting branch with ID: {} for campus: {} by user: {}", branchId, campusId, auth.getName());
        
        campusBranchService.deleteBranch(campusId, branchId);
        
        log.info("Branch deleted successfully with ID: {} for campus: {}", branchId, campusId);
        return ResponseEntity.ok(ApiResponse.success("Branch deleted successfully", null));
    }

    @GetMapping("/branches/form-schema")
    @Operation(summary = "Get branch form schema", description = "Returns the dynamic form schema for creating/editing branches based on custom attribute templates")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Form schema retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBranchFormSchema(Authentication auth) {
        
        log.debug("Getting branch form schema for user: {}", auth.getName());
        
        Map<String, Object> formSchema = campusBranchService.getBranchFormSchema();
        
        return ResponseEntity.ok(ApiResponse.success("Form schema retrieved successfully", formSchema));
    }

    @GetMapping("/{campusId}/branches/statistics")
    @Operation(summary = "Get branch statistics", description = "Returns statistics about branches for a specific campus")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statistics retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Campus not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBranchStatistics(
            @Parameter(description = "Campus ID") @PathVariable UUID campusId,
            Authentication auth) {
        
        log.debug("Getting branch statistics for campus: {} by user: {}", campusId, auth.getName());
        
        Map<String, Object> statistics = campusBranchService.getBranchStatistics(campusId);
        
        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }

    @GetMapping("/branches")
    @Operation(summary = "List all branches", description = "Retrieves paginated list of all branches across all campuses for the tenant")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "All branches retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "User not authenticated"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Insufficient permissions"
        )
    })
    public ResponseEntity<ApiResponse<Page<BranchResponseDto>>> listAllBranches(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "Filter by branch name") @RequestParam(required = false) String name,
            @Parameter(description = "Filter by city") @RequestParam(required = false) String city,
            @Parameter(description = "Filter by department") @RequestParam(required = false) String department,
            @Parameter(description = "Filter by campus name") @RequestParam(required = false) String campusName,
            @Parameter(description = "Filter by active status") @RequestParam(required = false, defaultValue = "true") Boolean isActive,
            @Parameter(description = "Search text") @RequestParam(required = false) String search,
            Authentication auth) {
        
        log.debug("Listing all branches for user: {} with filters - name: {}, city: {}, department: {}, campusName: {}, isActive: {}, search: {}", 
                auth.getName(), name, city, department, campusName, isActive, search);
        
        Page<BranchResponseDto> branches = campusBranchService.listAllBranches(
                pageable, name, city, department, campusName, isActive, search);
        
        return ResponseEntity.ok(ApiResponse.success("All branches retrieved successfully", branches));
    }
}