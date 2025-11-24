package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.BranchCreateDto;
import com.nexuscore.academic.dto.BranchUpdateDto;
import com.nexuscore.academic.dto.BranchResponseDto;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.repository.CampusBranchRepository;
import com.nexuscore.academic.repository.AcademicLevelRepository;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.common.exception.BusinessException;
import com.nexuscore.common.exception.ErrorCode;
import com.nexuscore.common.exception.ResourceNotFoundException;
import com.nexuscore.common.service.TenantContextService;
import com.nexuscore.common.service.CustomAttributeService;
import com.nexuscore.common.service.TerritoryService;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.model.StatusEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CampusBranchService {

    private final CampusBranchRepository campusBranchRepository;
    private final CampusRepository campusRepository;
    private final TenantContextService tenantContextService;
    private final CustomAttributeService customAttributeService;
    private final AcademicLevelRepository academicLevelRepository;
    private final AcademicGradeRepository academicGradeRepository;
    private final TerritoryService territoryService;
    private final StatusRepository statusRepository;

    @Transactional
    public BranchResponseDto createBranch(UUID campusId, BranchCreateDto createDto) {
        log.info("Creating new branch '{}' for campus: {}", createDto.getName(), campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Campus campus = validateCampusExists(campusId, tenantId);

        validateBranchNameUniqueness(createDto.getName(), campusId, null);

        // Validate territory if provided
        if (createDto.getTerritoryId() != null) {
            territoryService.validateTerritoryExistsAndActiveById(createDto.getTerritoryId());
        }

        // Validate status exists
        statusRepository.findById(createDto.getStatusId())
                .orElseThrow(() -> {
                    log.warn("Status not found with ID: {}", createDto.getStatusId());
                    return new ResourceNotFoundException("Status with ID '" + createDto.getStatusId() + "' not found", ErrorCode.NOT_FOUND);
                });

        CampusBranch branch = CampusBranch.builder()
                .campusId(campusId)
                .name(createDto.getName())
                .streetType(createDto.getStreetType())
                .streetName(createDto.getStreetName())
                .numberPrimary(createDto.getNumberPrimary())
                .complementPrimary(createDto.getComplementPrimary())
                .numberSecondary(createDto.getNumberSecondary())
                .complementSecondary(createDto.getComplementSecondary())
                .department(createDto.getDepartment())
                .city(createDto.getCity())
                .calendarType(createDto.getCalendarType())
                .longitude(createDto.getLongitude())
                .latitude(createDto.getLatitude())
                .neighborhood(createDto.getNeighborhood())
                .photos(createDto.getPhotos() != null ? createDto.getPhotos() : new ArrayList<>())
                .hasGreenZones(createDto.getHasGreenZones() != null ? createDto.getHasGreenZones() : false)
                .hasLaboratory(createDto.getHasLaboratory() != null ? createDto.getHasLaboratory() : false)
                .hasSportsZones(createDto.getHasSportsZones() != null ? createDto.getHasSportsZones() : false)
                .territoryId(createDto.getTerritoryId())
                .statusId(createDto.getStatusId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        CampusBranch savedBranch = campusBranchRepository.save(branch);

        updateCampusBranchCount(campusId);

        log.info("Branch created successfully with ID: {} for campus: {}", savedBranch.getId(), campusId);
        return mapToResponseDto(savedBranch, campus);
    }

    public Page<BranchResponseDto> listBranches(UUID campusId, Pageable pageable, String name,
            String city, String department, Boolean isActive, String search) {
        log.debug(
                "Listing branches for campus: {} with filters - name: {}, city: {}, department: {}, isActive: {}, search: {}",
                campusId, name, city, department, isActive, search);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Campus campus = validateCampusExists(campusId, tenantId);

        Specification<CampusBranch> spec = createBranchSpecification(campusId, name, city, department, isActive,
                search);
        Page<CampusBranch> branches = campusBranchRepository.findAll(spec, pageable);

        return branches.map(branch -> mapToResponseDto(branch, campus));
    }

    public BranchResponseDto getBranchById(UUID campusId, UUID branchId) {
        log.debug("Getting branch by ID: {} for campus: {}", branchId, campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Campus campus = validateCampusExists(campusId, tenantId);

        CampusBranch branch = campusBranchRepository.findByIdAndCampusId(branchId, campusId)
                .orElseThrow(() -> {
                    log.warn("Branch not found with ID {} for campus {}", branchId, campusId);
                    return ResourceNotFoundException.branch(branchId.toString());
                });

        return mapToResponseDto(branch, campus);
    }

    @Transactional
    public BranchResponseDto updateBranch(UUID campusId, UUID branchId, BranchUpdateDto updateDto) {
        log.info("Updating branch with ID: {} for campus: {}", branchId, campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Campus campus = validateCampusExists(campusId, tenantId);

        CampusBranch branch = campusBranchRepository.findByIdAndCampusId(branchId, campusId)
                .orElseThrow(() -> {
                    log.warn("Branch not found with ID {} for campus {} during update", branchId, campusId);
                    return ResourceNotFoundException.branch(branchId.toString());
                });

        if (StringUtils.hasText(updateDto.getName()) &&
                !updateDto.getName().equalsIgnoreCase(branch.getName())) {
            validateBranchNameUniqueness(updateDto.getName(), campusId, branchId);
        }

        // Validate territory if provided
        if (updateDto.getTerritoryId() != null) {
            territoryService.validateTerritoryExistsAndActiveById(updateDto.getTerritoryId());
        }

        // Validate status if provided
        if (updateDto.getStatusId() != null) {
            statusRepository.findById(updateDto.getStatusId())
                    .orElseThrow(() -> {
                        log.warn("Status not found with ID: {}", updateDto.getStatusId());
                        return new ResourceNotFoundException("Status with ID '" + updateDto.getStatusId() + "' not found", ErrorCode.NOT_FOUND);
                    });
        }

        updateBranchFields(branch, updateDto);
        branch.setUpdatedAt(LocalDateTime.now());

        CampusBranch savedBranch = campusBranchRepository.save(branch);

        log.info("Branch updated successfully with ID: {} for campus: {}", savedBranch.getId(), campusId);
        return mapToResponseDto(savedBranch, campus);
    }

    @Transactional
    public void deleteBranch(UUID campusId, UUID branchId) {
        log.info("Deleting branch with ID: {} for campus: {}", branchId, campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        validateCampusExists(campusId, tenantId);

        CampusBranch branch = campusBranchRepository.findByIdAndCampusId(branchId, campusId)
                .orElseThrow(() -> {
                    log.warn("Branch not found with ID {} for campus {} during deletion", branchId, campusId);
                    return ResourceNotFoundException.branch(branchId.toString());
                });

        validateNoDependencies(branchId);

        branch.setActive(false);
        branch.setUpdatedAt(LocalDateTime.now());
        campusBranchRepository.save(branch);

        updateCampusBranchCount(campusId);

        log.info("Branch soft-deleted successfully with ID: {} for campus: {}", branchId, campusId);
    }

    @Cacheable(value = "branchFormSchema", key = "#root.target.tenantContextService.getCurrentTenantId()")
    public Map<String, Object> getBranchFormSchema() {
        log.debug("Getting branch form schema");

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Map<String, Object> schema = new HashMap<>();

        schema.put("basicFields", createBasicBranchFieldsSchema());

        List<Map<String, Object>> customFields = customAttributeService
                .getCustomAttributesForEntity("campus_branch", tenantId);
        schema.put("customFields", customFields);

        schema.put("options", createBranchOptionsSchema());

        return schema;
    }

    public Map<String, Object> getBranchStatistics(UUID campusId) {
        log.debug("Getting branch statistics for campus: {}", campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        validateCampusExists(campusId, tenantId);

        Map<String, Object> stats = new HashMap<>();

        List<CampusBranch> branches = campusBranchRepository.findByCampusId(campusId);

        stats.put("totalBranches", branches.size());
        stats.put("activeBranches", branches.stream().filter(CampusBranch::isActive).count());
        stats.put("inactiveBranches", branches.stream().filter(b -> !b.isActive()).count());

        stats.put("withGreenZones", branches.stream().filter(CampusBranch::isHasGreenZones).count());
        stats.put("withLaboratory", branches.stream().filter(CampusBranch::isHasLaboratory).count());
        stats.put("withSportsZones", branches.stream().filter(CampusBranch::isHasSportsZones).count());

        stats.put("byCity", getBranchStatsByCity(branches));
        stats.put("byDepartment", getBranchStatsByDepartment(branches));

        stats.put("averagePhotosPerBranch", branches.stream()
                .filter(b -> b.getPhotos() != null)
                .mapToInt(b -> b.getPhotos().size())
                .average()
                .orElse(0.0));

        return stats;
    }

    public Page<BranchResponseDto> listAllBranches(Pageable pageable, String name, String city,
            String department, String campusName, Boolean isActive, String search) {
        log.debug(
                "Listing all branches for tenant with filters - name: {}, city: {}, department: {}, campusName: {}, isActive: {}, search: {}",
                name, city, department, campusName, isActive, search);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Specification<CampusBranch> spec = createAllBranchesSpecification(
                tenantId, name, city, department, campusName, isActive, search);
        Page<CampusBranch> branches = campusBranchRepository.findAll(spec, pageable);

        return branches.map(branch -> {
            Campus campus = campusRepository.findById(branch.getCampusId())
                    .orElse(null);
            return mapToResponseDto(branch, campus);
        });
    }

    private Campus validateCampusExists(UUID campusId, UUID tenantId) {
        return campusRepository.findByIdAndTenantId(campusId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID {} for tenant {}", campusId, tenantId);
                    return ResourceNotFoundException.campus(campusId.toString());
                });
    }

    private void validateBranchNameUniqueness(String name, UUID campusId, UUID excludeBranchId) {
        boolean exists;
        if (excludeBranchId != null) {
            exists = campusBranchRepository.existsByNameAndCampusIdAndIdNot(name, campusId, excludeBranchId);
        } else {
            exists = campusBranchRepository.existsByNameAndCampusId(name, campusId);
        }

        if (exists) {
            log.warn("Branch name '{}' already exists for campus {}", name, campusId);
            throw new BusinessException(
                    "Branch name '" + name + "' already exists for campus " + campusId,
                    ErrorCode.BRANCH_001);
        }
    }

    private void validateNoDependencies(UUID branchId) {
        // Aquí se pueden agregar validaciones con otros módulos
        // Por ejemplo: activos asignados, registros de acceso, estudiantes, etc.
        // Por ahora no hay dependencias implementadas

        log.debug("Validating dependencies for branch: {}", branchId);
        
        // Ejemplo de validación futura con ErrorCode.BRANCH_003:
        // if (assetRepository.countByBranchIdAndIsActive(branchId, true) > 0) {
        //     log.warn("Cannot delete branch {} - has active assets", branchId);
        //     throw new BusinessException("Cannot delete branch with active assets", ErrorCode.BRANCH_003);
        // }
    }

    @Transactional
    protected void updateCampusBranchCount(UUID campusId) {
        int activeBranchCount = campusBranchRepository.countByCampusIdAndIsActive(campusId, true);
        campusRepository.updateBranchCount(campusId, activeBranchCount);
    }

    private Specification<CampusBranch> createBranchSpecification(UUID campusId, String name, String city,
            String department, Boolean isActive, String search) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("campusId"), campusId));

            if (isActive != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), isActive));
            } else {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), true));
            }

            if (StringUtils.hasText(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("name")),
                        "%" + name.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(city)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("city")),
                        "%" + city.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(department)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("department")),
                        "%" + department.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toUpperCase() + "%";
                Predicate searchPredicate = criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("name")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("city")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("department")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("neighborhood")), searchPattern));
                predicates.add(searchPredicate);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<CampusBranch> createAllBranchesSpecification(UUID tenantId, String name, String city,
            String department, String campusName,
            Boolean isActive, String search) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<CampusBranch, Campus> campusJoin = root.join("campus");
            predicates.add(criteriaBuilder.equal(campusJoin.get("tenantId"), tenantId));

            if (isActive != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), isActive));
            } else {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), true));
            }

            if (StringUtils.hasText(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("name")),
                        "%" + name.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(city)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("city")),
                        "%" + city.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(department)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("department")),
                        "%" + department.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(campusName)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(campusJoin.get("name")),
                        "%" + campusName.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toUpperCase() + "%";
                Predicate searchPredicate = criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("name")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("city")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("department")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("neighborhood")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(campusJoin.get("name")), searchPattern));
                predicates.add(searchPredicate);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void updateBranchFields(CampusBranch branch, BranchUpdateDto updateDto) {
        if (StringUtils.hasText(updateDto.getName())) {
            branch.setName(updateDto.getName());
        }
        if (updateDto.getStreetType() != null) {
            branch.setStreetType(updateDto.getStreetType());
        }
        if (updateDto.getStreetName() != null) {
            branch.setStreetName(updateDto.getStreetName());
        }
        if (updateDto.getNumberPrimary() != null) {
            branch.setNumberPrimary(updateDto.getNumberPrimary());
        }
        if (updateDto.getComplementPrimary() != null) {
            branch.setComplementPrimary(updateDto.getComplementPrimary());
        }
        if (updateDto.getNumberSecondary() != null) {
            branch.setNumberSecondary(updateDto.getNumberSecondary());
        }
        if (updateDto.getComplementSecondary() != null) {
            branch.setComplementSecondary(updateDto.getComplementSecondary());
        }
        if (updateDto.getDepartment() != null) {
            branch.setDepartment(updateDto.getDepartment());
        }
        if (updateDto.getCity() != null) {
            branch.setCity(updateDto.getCity());
        }
        if (updateDto.getCalendarType() != null) {
            branch.setCalendarType(updateDto.getCalendarType());
        }
        if (updateDto.getLongitude() != null) {
            branch.setLongitude(updateDto.getLongitude());
        }
        if (updateDto.getLatitude() != null) {
            branch.setLatitude(updateDto.getLatitude());
        }
        if (updateDto.getNeighborhood() != null) {
            branch.setNeighborhood(updateDto.getNeighborhood());
        }
        if (updateDto.getPhotos() != null) {
            branch.setPhotos(updateDto.getPhotos());
        }
        if (updateDto.getHasGreenZones() != null) {
            branch.setHasGreenZones(updateDto.getHasGreenZones());
        }
        if (updateDto.getHasLaboratory() != null) {
            branch.setHasLaboratory(updateDto.getHasLaboratory());
        }
        if (updateDto.getHasSportsZones() != null) {
            branch.setHasSportsZones(updateDto.getHasSportsZones());
        }
        if (updateDto.getIsActive() != null) {
            branch.setActive(updateDto.getIsActive());
        }
        if (updateDto.getTerritoryId() != null) {
            branch.setTerritoryId(updateDto.getTerritoryId());
        }
        if (updateDto.getStatusId() != null) {
            branch.setStatusId(updateDto.getStatusId());
        }
    }

    private BranchResponseDto mapToResponseDto(CampusBranch branch, Campus campus) {
        String fullAddress = buildFullAddress(branch);

        List<String> features = buildFeaturesList(branch);

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Long levelCount = academicLevelRepository.countByCampusBranchIdAndTenantIdAndIsActiveTrue(branch.getId(),
                tenantId);
        Long gradeCount = academicGradeRepository.countByCampusBranchIdAndTenantId(branch.getId(), tenantId);

        BranchResponseDto.CampusBasicInfoDto campusInfo = null;
        if (campus != null) {
            campusInfo = BranchResponseDto.CampusBasicInfoDto.builder()
                    .id(campus.getId())
                    .code(campus.getCode())
                    .name(campus.getName())
                    .logoUrl(campus.getLogoUrl())
                    .build();
        }

        return BranchResponseDto.builder()
                .id(branch.getId())
                .campusId(branch.getCampusId())
                .name(branch.getName())
                .streetType(branch.getStreetType())
                .streetName(branch.getStreetName())
                .numberPrimary(branch.getNumberPrimary())
                .complementPrimary(branch.getComplementPrimary())
                .numberSecondary(branch.getNumberSecondary())
                .complementSecondary(branch.getComplementSecondary())
                .department(branch.getDepartment())
                .city(branch.getCity())
                .calendarType(branch.getCalendarType())
                .longitude(branch.getLongitude())
                .latitude(branch.getLatitude())
                .neighborhood(branch.getNeighborhood())
                .photos(branch.getPhotos())
                .hasGreenZones(branch.isHasGreenZones())
                .hasLaboratory(branch.isHasLaboratory())
                .hasSportsZones(branch.isHasSportsZones())
                .territoryId(branch.getTerritoryId())
                .territoryCode(branch.getTerritoryEntity() != null ? branch.getTerritoryEntity().getTerritoryCode() : null)
                .territoryName(branch.getTerritoryEntity() != null ? branch.getTerritoryEntity().getTerritoryName() : null)
                .statusId(branch.getStatusId())
                .statusCode(branch.getStatus() != null ? branch.getStatus().getCode() : null)
                .isActive(branch.isActive())
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .campusInfo(campusInfo)
                .fullAddress(fullAddress)
                .photoCount(branch.getPhotos() != null ? branch.getPhotos().size() : 0)
                .features(features)
                .hasAcademicLevels(levelCount > 0)
                .academicLevelCount(levelCount.intValue())
                .hasAcademicGrades(gradeCount > 0)
                .academicGradeCount(gradeCount.intValue())
                .build();
    }

    private String buildFullAddress(CampusBranch branch) {
        StringBuilder address = new StringBuilder();

        if (StringUtils.hasText(branch.getStreetType())) {
            address.append(branch.getStreetType()).append(" ");
        }
        if (StringUtils.hasText(branch.getStreetName())) {
            address.append(branch.getStreetName());
        }
        if (StringUtils.hasText(branch.getNumberPrimary())) {
            address.append(" #").append(branch.getNumberPrimary());
        }
        if (StringUtils.hasText(branch.getComplementPrimary())) {
            address.append(branch.getComplementPrimary());
        }
        if (StringUtils.hasText(branch.getNumberSecondary())) {
            address.append("-").append(branch.getNumberSecondary());
        }
        if (StringUtils.hasText(branch.getComplementSecondary())) {
            address.append(" ").append(branch.getComplementSecondary());
        }
        if (StringUtils.hasText(branch.getNeighborhood())) {
            address.append(", ").append(branch.getNeighborhood());
        }
        if (StringUtils.hasText(branch.getCity())) {
            address.append(", ").append(branch.getCity());
        }
        if (StringUtils.hasText(branch.getDepartment())) {
            address.append(", ").append(branch.getDepartment());
        }

        return address.toString().trim();
    }

    private List<String> buildFeaturesList(CampusBranch branch) {
        List<String> features = new ArrayList<>();

        if (branch.isHasGreenZones()) {
            features.add("Green Zones");
        }
        if (branch.isHasLaboratory()) {
            features.add("Laboratory");
        }
        if (branch.isHasSportsZones()) {
            features.add("Sports Zones");
        }

        return features;
    }

    private List<Map<String, Object>> createBasicBranchFieldsSchema() {
        List<Map<String, Object>> fields = new ArrayList<>();

        fields.add(Map.of(
                "name", "name",
                "type", "text",
                "label", "Branch Name",
                "required", true,
                "maxLength", 255));

        fields.add(Map.of(
                "name", "address",
                "type", "group",
                "label", "Address",
                "fields", List.of(
                        Map.of("name", "streetType", "type", "select", "label", "Street Type", "options",
                                List.of("Calle", "Carrera", "Avenida", "Diagonal", "Transversal")),
                        Map.of("name", "streetName", "type", "text", "label", "Street Name"),
                        Map.of("name", "numberPrimary", "type", "text", "label", "Primary Number"),
                        Map.of("name", "numberSecondary", "type", "text", "label", "Secondary Number"))));

        fields.add(Map.of(
                "name", "location",
                "type", "group",
                "label", "Location",
                "fields", List.of(
                        Map.of("name", "department", "type", "text", "label", "Department", "required", true),
                        Map.of("name", "city", "type", "text", "label", "City", "required", true),
                        Map.of("name", "neighborhood", "type", "text", "label", "Neighborhood"))));

        fields.add(Map.of(
                "name", "features",
                "type", "group",
                "label", "Features",
                "fields", List.of(
                        Map.of("name", "hasGreenZones", "type", "checkbox", "label", "Has Green Zones"),
                        Map.of("name", "hasLaboratory", "type", "checkbox", "label", "Has Laboratory"),
                        Map.of("name", "hasSportsZones", "type", "checkbox", "label", "Has Sports Zones"))));

        return fields;
    }

    private Map<String, Object> createBranchOptionsSchema() {
        Map<String, Object> options = new HashMap<>();

        options.put("streetTypes", List.of("Calle", "Carrera", "Avenida", "Diagonal", "Transversal", "Autopista"));
        options.put("departments",
                List.of("Cundinamarca", "Antioquia", "Valle del Cauca", "Atlántico", "Santander", "Bolívar"));

        return options;
    }

    private Map<String, Long> getBranchStatsByCity(List<CampusBranch> branches) {
        return branches.stream()
                .filter(branch -> StringUtils.hasText(branch.getCity()))
                .collect(Collectors.groupingBy(
                        CampusBranch::getCity,
                        Collectors.counting()));
    }

    private Map<String, Long> getBranchStatsByDepartment(List<CampusBranch> branches) {
        return branches.stream()
                .filter(branch -> StringUtils.hasText(branch.getDepartment()))
                .collect(Collectors.groupingBy(
                        CampusBranch::getDepartment,
                        Collectors.counting()));
    }
}