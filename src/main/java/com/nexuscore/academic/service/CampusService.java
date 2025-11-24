package com.nexuscore.academic.service;

import com.nexuscore.academic.dto.CampusCreateDto;
import com.nexuscore.academic.dto.CampusUpdateDto;
import com.nexuscore.academic.dto.CampusResponseDto;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.academic.repository.CampusBranchRepository;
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

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CampusService {

    private final CampusRepository campusRepository;
    private final CampusBranchRepository campusBranchRepository;
    private final TenantContextService tenantContextService;
    private final CustomAttributeService customAttributeService;
    private final TerritoryService territoryService;
    private final StatusRepository statusRepository;
    private final InternationalProgramService internationalProgramService;

    @Transactional
    public CampusResponseDto createCampus(CampusCreateDto createDto) {
        log.info("Creating new campus with code: {}", createDto.getCode());

        UUID tenantId = tenantContextService.getCurrentTenantId();

        validateCampusCodeUniqueness(createDto.getCode(), tenantId, null);

        if (createDto.getCustomFields() != null) {
            customAttributeService.validateCustomFields("campus", createDto.getCustomFields(), tenantId);
        }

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

        Campus campus = Campus.builder()
                .tenantId(tenantId)
                .code(createDto.getCode().toUpperCase())
                .name(createDto.getName())
                .legalName(createDto.getLegalName())
                .address(createDto.getAddress())
                .maxStudents(createDto.getMaxStudents())
                .branchCount(0) // Inicialmente sin sedes
                .description(createDto.getDescription())
                .foundationYear(createDto.getFoundationYear())
                .gender(createDto.getGender())
                .languages(createDto.getLanguages())
                .religion(createDto.getReligion())
                .mission(createDto.getMission())
                .vision(createDto.getVision())
                .logoUrl(createDto.getLogoUrl())
                .customFields(createDto.getCustomFields())
                .territoryId(createDto.getTerritoryId())
                .statusId(createDto.getStatusId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Campus savedCampus = campusRepository.save(campus);

        log.info("Campus created successfully with ID: {}", savedCampus.getId());
        return mapToResponseDto(savedCampus);
    }

    public Page<CampusResponseDto> listCampuses(Pageable pageable, String code, String name,
            String status, String search, UUID territoryId, UUID statusId) {
        log.debug("Listing campuses with filters - code: {}, name: {}, status: {}, search: {}, territoryId: {}, statusId: {}",
                code, name, status, search, territoryId, statusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();

        Specification<Campus> spec = createCampusSpecification(tenantId, code, name, status, search, territoryId, statusId);
        Page<Campus> campuses = campusRepository.findAll(spec, pageable);

        return campuses.map(this::mapToResponseDto);
    }

    public CampusResponseDto getCampusById(UUID campusId) {
        log.debug("Getting campus by ID: {}", campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Campus campus = campusRepository.findByIdAndTenantId(campusId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID: {} for tenant: {}", campusId, tenantId);
                    return ResourceNotFoundException.campus(campusId.toString());
                });

        return mapToResponseDto(campus);
    }

    @Transactional
    public CampusResponseDto updateCampus(UUID campusId, CampusUpdateDto updateDto) {
        log.info("Updating campus with ID: {}", campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Campus campus = campusRepository.findByIdAndTenantId(campusId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID: {} for tenant: {}", campusId, tenantId);
                    return ResourceNotFoundException.campus(campusId.toString());
                });

        if (StringUtils.hasText(updateDto.getCode()) &&
                !updateDto.getCode().equalsIgnoreCase(campus.getCode())) {
            validateCampusCodeUniqueness(updateDto.getCode(), tenantId, campusId);
        }

        if (updateDto.getCustomFields() != null) {
            customAttributeService.validateCustomFields("campus", updateDto.getCustomFields(), tenantId);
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

        updateCampusFields(campus, updateDto);
        campus.setUpdatedAt(LocalDateTime.now());

        Campus savedCampus = campusRepository.save(campus);

        log.info("Campus updated successfully with ID: {}", savedCampus.getId());
        return mapToResponseDto(savedCampus);
    }

    @Transactional
    public void deleteCampus(UUID campusId) {
        log.info("Deleting campus with ID: {}", campusId);

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Campus campus = campusRepository.findByIdAndTenantId(campusId, tenantId)
                .orElseThrow(() -> {
                    log.warn("Campus not found with ID: {} for tenant: {}", campusId, tenantId);
                    return ResourceNotFoundException.campus(campusId.toString());
                });

        validateNoDependencies(campusId);

        campus.setActive(false);
        campus.setUpdatedAt(LocalDateTime.now());
        campusRepository.save(campus);

        log.info("Campus soft-deleted successfully with ID: {}", campusId);
    }

    @Cacheable(value = "campusFormSchema", key = "#root.target.tenantContextService.getCurrentTenantId()")
    public Map<String, Object> getCampusFormSchema() {
        log.debug("Getting campus form schema");

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Map<String, Object> schema = new HashMap<>();

        schema.put("basicFields", createBasicFieldsSchema());

        List<Map<String, Object>> customFields = customAttributeService
                .getCustomAttributesForEntity("campus", tenantId);
        schema.put("customFields", customFields);

        schema.put("options", createOptionsSchema());

        return schema;
    }

    public Map<String, Object> getCampusStatistics() {
        log.debug("Getting campus statistics");

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalCampuses", campusRepository.countByTenantIdAndIsActive(tenantId, true));
        stats.put("totalBranches", campusBranchRepository.countByTenantId(tenantId));
        stats.put("totalMaxCapacity", campusRepository.sumMaxStudentsByTenantId(tenantId));

        stats.put("byGender", getCampusStatsByGender(tenantId));
        stats.put("byFoundationDecade", getCampusStatsByFoundationDecade(tenantId));
        stats.put("byLanguages", getCampusStatsByLanguages(tenantId));

        stats.put("topByCapacity", getTopCampusByCapacity(tenantId));

        return stats;
    }

    public Map<String, Object> getCampusStatisticsByTerritory() {
        log.debug("Getting campus statistics by territory");

        UUID tenantId = tenantContextService.getCurrentTenantId();
        Map<String, Object> stats = new HashMap<>();

        // Get campus count by territory
        List<Campus> campuses = campusRepository.findByTenantIdAndIsActive(tenantId, true);
        Map<UUID, Long> byTerritoryId = campuses.stream()
                .filter(c -> c.getTerritoryId() != null)
                .collect(Collectors.groupingBy(
                        Campus::getTerritoryId,
                        Collectors.counting()));

        stats.put("byTerritoryId", byTerritoryId);
        stats.put("totalTerritories", byTerritoryId.size());
        stats.put("campusesWithoutTerritory", campuses.stream()
                .filter(c -> c.getTerritoryId() == null)
                .count());

        // Get branch count by territory - using query with join
        Map<UUID, Long> branchesByTerritoryId = new HashMap<>();
        List<Campus> allCampuses = campusRepository.findByTenantIdAndIsActive(tenantId, true);
        for (Campus campus : allCampuses) {
            List<CampusBranch> branches = campusBranchRepository.findByCampusId(campus.getId());
            for (CampusBranch branch : branches) {
                if (branch.getTerritoryId() != null) {
                    branchesByTerritoryId.merge(branch.getTerritoryId(), 1L, Long::sum);
                }
            }
        }

        stats.put("branchesByTerritoryId", branchesByTerritoryId);

        return stats;
    }


    private void validateCampusCodeUniqueness(String code, UUID tenantId, UUID excludeCampusId) {
        boolean exists;
        if (excludeCampusId != null) {
            exists = campusRepository.existsByCodeAndTenantIdAndIdNot(
                    code.toUpperCase(), tenantId, excludeCampusId);
        } else {
            exists = campusRepository.existsByCodeAndTenantId(code.toUpperCase(), tenantId);
        }

        if (exists) {
            log.warn("Campus with code '{}' already exists for tenant: {}", code, tenantId);
            throw BusinessException.campusAlreadyExists(code);
        }
    }

    private void validateNoDependencies(UUID campusId) {
        long activeBranches = campusBranchRepository.countByCampusIdAndIsActive(campusId, true);
        if (activeBranches > 0) {
            log.warn("Cannot delete campus {} - has {} active branches", campusId, activeBranches);
            throw new BusinessException(
                    "Cannot delete campus with " + activeBranches + " active branches",
                    ErrorCode.CAMPUS_003);
        }

    }

    private Specification<Campus> createCampusSpecification(UUID tenantId, String code, String name,
            String status, String search, UUID territoryId, UUID statusId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("tenantId"), tenantId));

            if (StringUtils.hasText(code)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("code")),
                        "%" + code.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(root.get("name")),
                        "%" + name.toUpperCase() + "%"));
            }

            if (StringUtils.hasText(status)) {
                if ("active".equalsIgnoreCase(status)) {
                    predicates.add(criteriaBuilder.isTrue(root.get("isActive")));
                } else if ("inactive".equalsIgnoreCase(status)) {
                    predicates.add(criteriaBuilder.isFalse(root.get("isActive")));
                }
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toUpperCase() + "%";
                Predicate searchPredicate = criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("code")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("name")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("legalName")), searchPattern),
                        criteriaBuilder.like(criteriaBuilder.upper(root.get("description")), searchPattern));
                predicates.add(searchPredicate);
            }

            if (territoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("territoryId"), territoryId));
            }

            if (statusId != null) {
                predicates.add(criteriaBuilder.equal(root.get("statusId"), statusId));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void updateCampusFields(Campus campus, CampusUpdateDto updateDto) {
        if (StringUtils.hasText(updateDto.getCode())) {
            campus.setCode(updateDto.getCode().toUpperCase());
        }
        if (StringUtils.hasText(updateDto.getName())) {
            campus.setName(updateDto.getName());
        }
        if (updateDto.getLegalName() != null) {
            campus.setLegalName(updateDto.getLegalName());
        }
        if (updateDto.getAddress() != null) {
            campus.setAddress(updateDto.getAddress());
        }
        if (updateDto.getMaxStudents() != null) {
            campus.setMaxStudents(updateDto.getMaxStudents());
        }
        if (updateDto.getDescription() != null) {
            campus.setDescription(updateDto.getDescription());
        }
        if (updateDto.getFoundationYear() != null) {
            campus.setFoundationYear(updateDto.getFoundationYear());
        }
        if (updateDto.getGender() != null) {
            campus.setGender(updateDto.getGender());
        }
        if (updateDto.getLanguages() != null) {
            campus.setLanguages(updateDto.getLanguages());
        }
        if (updateDto.getReligion() != null) {
            campus.setReligion(updateDto.getReligion());
        }
        if (updateDto.getMission() != null) {
            campus.setMission(updateDto.getMission());
        }
        if (updateDto.getVision() != null) {
            campus.setVision(updateDto.getVision());
        }
        if (updateDto.getLogoUrl() != null) {
            campus.setLogoUrl(updateDto.getLogoUrl());
        }
        if (updateDto.getCustomFields() != null) {
            campus.setCustomFields(updateDto.getCustomFields());
        }
        if (updateDto.getIsActive() != null) {
            campus.setActive(updateDto.getIsActive());
        }
        if (updateDto.getTerritoryId() != null) {
            campus.setTerritoryId(updateDto.getTerritoryId());
        }
        if (updateDto.getStatusId() != null) {
            campus.setStatusId(updateDto.getStatusId());
        }
    }

    private CampusResponseDto mapToResponseDto(Campus campus) {
        List<String> branchNames = campusBranchRepository
                .findBranchNamesByCampusId(campus.getId());

        Integer currentStudents = getCurrentStudentCount(campus.getId());
        Double enrollmentPercentage = currentStudents != null && campus.getMaxStudents() > 0
                ? (currentStudents.doubleValue() / campus.getMaxStudents()) * 100
                : 0.0;

        String status = determineStatus(campus, enrollmentPercentage);

        // Load international programs for this campus
        List<com.nexuscore.academic.dto.international.InternationalProgramPublicDto> internationalPrograms = 
                loadInternationalPrograms(campus.getId(), campus.getTenantId());

        return CampusResponseDto.builder()
                .id(campus.getId())
                .tenantId(campus.getTenantId())
                .code(campus.getCode())
                .name(campus.getName())
                .legalName(campus.getLegalName())
                .address(campus.getAddress())
                .maxStudents(campus.getMaxStudents())
                .branchCount(campus.getBranchCount())
                .description(campus.getDescription())
                .foundationYear(campus.getFoundationYear())
                .gender(campus.getGender())
                .languages(campus.getLanguages())
                .religion(campus.getReligion())
                .mission(campus.getMission())
                .vision(campus.getVision())
                .logoUrl(campus.getLogoUrl())
                .customFields(campus.getCustomFields())
                .territoryId(campus.getTerritoryId())
                .territoryCode(campus.getTerritoryEntity() != null ? campus.getTerritoryEntity().getTerritoryCode() : null)
                .territoryName(campus.getTerritoryEntity() != null ? campus.getTerritoryEntity().getTerritoryName() : null)
                .statusId(campus.getStatusId())
                .statusCode(campus.getStatus() != null ? campus.getStatus().getCode() : null)
                .isActive(campus.isActive())
                .createdAt(campus.getCreatedAt())
                .updatedAt(campus.getUpdatedAt())
                .currentStudents(currentStudents)
                .enrollmentPercentage(enrollmentPercentage)
                .status(status)
                .branchNames(branchNames)
                .internationalPrograms(internationalPrograms)
                .build();
    }

    private List<Map<String, Object>> createBasicFieldsSchema() {
        List<Map<String, Object>> fields = new ArrayList<>();

        fields.add(Map.of(
                "name", "code",
                "type", "text",
                "label", "Campus Code",
                "required", true,
                "pattern", "^[A-Z0-9_-]+$",
                "maxLength", 50));

        fields.add(Map.of(
                "name", "name",
                "type", "text",
                "label", "Campus Name",
                "required", true,
                "maxLength", 255));


        return fields;
    }

    private Map<String, Object> createOptionsSchema() {
        Map<String, Object> options = new HashMap<>();

        options.put("genders", List.of("mixed", "male", "female"));
        options.put("calendarTypes", List.of("SEMESTER", "TRIMESTER", "BIMESTER"));
        options.put("languages", List.of("Spanish", "English", "French", "German", "Portuguese"));
        options.put("religions", List.of("Catholic", "Christian", "Secular", "Jewish", "Muslim", "Other"));

        return options;
    }

    // Métodos para estadísticas
    private Map<String, Long> getCampusStatsByGender(UUID tenantId) {
        return campusRepository.findByTenantIdAndIsActive(tenantId, true).stream()
                .collect(Collectors.groupingBy(
                        campus -> campus.getGender() != null ? campus.getGender() : "Not specified",
                        Collectors.counting()));
    }

    private Map<String, Long> getCampusStatsByFoundationDecade(UUID tenantId) {
        return campusRepository.findByTenantIdAndIsActive(tenantId, true).stream()
                .filter(campus -> campus.getFoundationYear() != null)
                .collect(Collectors.groupingBy(
                        campus -> (campus.getFoundationYear() / 10) * 10 + "s",
                        Collectors.counting()));
    }

    private Map<String, Long> getCampusStatsByLanguages(UUID tenantId) {
        return campusRepository.findByTenantIdAndIsActive(tenantId, true).stream()
                .filter(campus -> campus.getLanguages() != null)
                .flatMap(campus -> campus.getLanguages().stream())
                .collect(Collectors.groupingBy(
                        language -> language,
                        Collectors.counting()));
    }

    private List<Map<String, Object>> getTopCampusByCapacity(UUID tenantId) {
        return campusRepository
                .findTop5ByTenantIdAndIsActiveTrueOrderByMaxStudentsDesc(tenantId)
                .stream()
                .map(c -> Map.<String, Object>of(
                        "name", c.getName(),
                        "code", c.getCode(),
                        "maxStudents", c.getMaxStudents(),
                        "branchCount", c.getBranchCount()))
                .collect(Collectors.toList());
    }

    private Integer getCurrentStudentCount(UUID campusId) {
        // Este método debería integrarse con el módulo de estudiantes
        // Por ahora retorna null, se implementará cuando esté el módulo de personas
        return null;
    }

    private String determineStatus(Campus campus, Double enrollmentPercentage) {
        if (!campus.isActive()) {
            return "INACTIVE";
        }
        if (enrollmentPercentage >= 90) {
            return "FULL";
        }
        if (enrollmentPercentage >= 70) {
            return "HIGH_ENROLLMENT";
        }
        if (enrollmentPercentage >= 30) {
            return "ACTIVE";
        }
        return "LOW_ENROLLMENT";
    }

    /**
     * Loads international programs for a campus
     */
    private List<com.nexuscore.academic.dto.international.InternationalProgramPublicDto> loadInternationalPrograms(
            UUID campusId, UUID tenantId) {
        try {
            return internationalProgramService.findPublicProgramsByCampus(campusId, tenantId);
        } catch (Exception e) {
            log.warn("Error loading international programs for campus {}: {}", campusId, e.getMessage());
            return new ArrayList<>();
        }
    }
}