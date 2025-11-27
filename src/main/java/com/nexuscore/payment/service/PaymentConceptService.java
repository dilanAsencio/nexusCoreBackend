package com.nexuscore.payment.service;

import com.nexuscore.academic.model.AcademicGrade;
import com.nexuscore.academic.model.Campus;
import com.nexuscore.academic.model.CampusBranch;
import com.nexuscore.academic.repository.AcademicGradeRepository;
import com.nexuscore.academic.repository.CampusBranchRepository;
import com.nexuscore.academic.repository.CampusRepository;
import com.nexuscore.admission.dto.PaymentConceptAmountRequestDTO;
import com.nexuscore.admission.dto.PaymentConceptRequestDTO;
import com.nexuscore.common.dto.SimplePageResponse;
import com.nexuscore.common.model.StatusEntity;
import com.nexuscore.common.repository.StatusRepository;
import com.nexuscore.common.util.constants.StatusConstants;
import com.nexuscore.payment.dto.PaymentConceptListResponseDto;
import com.nexuscore.payment.model.PaymentConcept;
import com.nexuscore.payment.model.PaymentConceptAmount;
import com.nexuscore.payment.repository.PaymentConceptAmountRepository;
import com.nexuscore.payment.repository.PaymentConceptRepository;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.common.model.PaymentPurposeDict;
import com.nexuscore.common.repository.PaymentPurposeDictRepository;
import com.nexuscore.common.util.SecurityUtils;
import com.nexuscore.common.util.TenantContext;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentConceptService {

    private final PaymentConceptRepository paymentConceptRepository;
    private final PaymentConceptAmountRepository paymentConceptAmountRepository;
    private final AcademicGradeRepository academicGradeRepository;
    private final PaymentPurposeDictRepository paymentPurposeDictRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final CampusRepository campusRepository;
    private final CampusBranchRepository campusBranchRepository;


    @Transactional
    public PaymentConcept createConcept(PaymentConceptRequestDTO dto) {

        UUID tenantId = TenantContext.getTenantId();
        UUID userId = SecurityUtils.getCurrentUserId();

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));

//        paymentConceptRepository.findByTenantAndAcademicYearAndIsActiveTrue(tenantId, dto.getAcademicYear())
//                .ifPresent(prev -> {
//                    throw new IllegalStateException("Ya existe un concepto de pago activo para el año académico " + dto.getAcademicYear());
//                });

        PaymentPurposeDict paymentPurpose = paymentPurposeDictRepository.findById(dto.getPaymentPurposeId())
                .orElseThrow(() -> new EntityNotFoundException("Propósito de pago no encontrado."));

        PaymentConcept concept = PaymentConcept.builder()
                .tenant(tenantId)
                .name(dto.getName())
                .paymentPurpose(paymentPurpose)
                .academicYear(dto.getAcademicYear())
                .paymentFrom(dto.getPaymentFrom())
                .paymentUntil(dto.getPaymentUntil())
                .isActive(dto.isActive())
                .createdBy(user)
                .createdAt(OffsetDateTime.now())
                .build();

        concept = paymentConceptRepository.save(concept);

        PaymentConcept finalConcept = concept;

        Campus campus = campusRepository.findByIdAndTenantId(dto.getCampusId(), tenantId)
                .orElseThrow(() -> new EntityNotFoundException("Colegio no encontrado o no pertenece al tenant."));

        CampusBranch campusBranch = campusBranchRepository.findById(dto.getCampusBranchId())
                .orElseThrow(() -> new EntityNotFoundException("Sede no encontrada o no pertenece al tenant."));

        StatusEntity statusActive = statusRepository.findByCode(StatusConstants.ACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Estado no encontradp o no pertenece al tenant."));

        List<PaymentConceptAmount> amounts = dto.getAmounts().stream()
                .map(a -> {
                    AcademicGrade grade = academicGradeRepository.findByIdAndTenantId(a.getGradeId(), tenantId)
                            .orElseThrow(() -> new EntityNotFoundException("Grado no encontrado o no pertenece al tenant."));
                    return PaymentConceptAmount.builder()
                            .paymentConcept(finalConcept)
                            .grade(grade)
                            .campus(campus)
                            .campusBranch(campusBranch)
                            .status(statusActive)
                            .isActive(dto.isActive())
                            .amount(a.getAmount())
                            .currency(a.getCurrency())
                            .build();
                })
                .collect(Collectors.toList());

        paymentConceptAmountRepository.saveAll(amounts);
        concept.setAmounts(amounts);

        return concept;
    }

    @Transactional(readOnly = true)
    public SimplePageResponse<PaymentConceptListResponseDto> findAllForAdmin(
            Integer academicYear,
            Boolean isActive,
            Boolean isVigente,
            Pageable pageable
    ) {
        UUID tenantId = TenantContext.getTenantId();

        // La especificación DEBE ser sobre la entidad que estás paginando: PaymentConceptAmount
        Specification<PaymentConceptAmount> spec = (root, query, cb) -> {

            // Para filtrar por año, estado, etc., nos unimos al padre (PaymentConcept)
            Join<PaymentConceptAmount, PaymentConcept> conceptJoin = root.join("paymentConcept");

            // El predicado base filtra por tenantId (que está en el padre)
            Predicate predicate = cb.equal(conceptJoin.get("tenant"), tenantId);

            // Aplicar filtros (todos contra la entidad 'conceptJoin')
            if (academicYear != null) {
                predicate = cb.and(predicate, cb.equal(conceptJoin.get("academicYear"), academicYear));
            }

            if (isActive != null) {
                predicate = cb.and(predicate, cb.equal(conceptJoin.get("isActive"), isActive));
            }

            if (Boolean.TRUE.equals(isVigente)) {
                LocalDate today = LocalDate.now();
                predicate = cb.and(predicate,
                        cb.lessThanOrEqualTo(conceptJoin.get("paymentFrom"), today),
                        cb.greaterThanOrEqualTo(conceptJoin.get("paymentUntil"), today)
                );
            }

            // --- Optimización Anti-N+1 ---
            // Para evitar que el mapeo 'toResponseDto' haga N consultas
            // adicionales, le decimos a JPA que traiga las relaciones en la consulta principal.
            // Esto solo se aplica a la consulta de datos, no a la consulta de conteo.
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                // Fetch del padre (Amount -> Concept)
                Fetch<PaymentConceptAmount, PaymentConcept> conceptFetch = root.fetch("paymentConcept", JoinType.INNER);

                // Fetch del "abuelo" (Concept -> PaymentPurpose)
                conceptFetch.fetch("paymentPurpose", JoinType.LEFT);

                // Fetch de las otras relaciones directas del Amount
                root.fetch("grade", JoinType.LEFT);
            }

            return predicate;
        };

        Pageable remappedPageable = remapSortProperty(pageable, "createdAt", "paymentConcept.createdAt");

        // Consultamos el repositorio de "hijos" (Amount)
        Page<PaymentConceptAmount> page = paymentConceptAmountRepository.findAll(spec, remappedPageable);

        // Ahora 'this::toResponseDto' recibe correctamente un PaymentConceptAmount
        List<PaymentConceptListResponseDto> content = page.map(this::toResponseDto).getContent();

        return SimplePageResponse.<PaymentConceptListResponseDto>builder()
                .content(content)
                .currentPage(page.getNumber())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    /**
     * Busca un único Payment Concept Amount (hijo) por su ID.
     * Valida que el registro pertenezca al Tenant actual.
     *
     * @param paymentConceptAmountId El UUID del PaymentConceptAmount (hijo).
     * @return El DTO de respuesta combinado (PaymentConceptListResponseDto).
     */
    @Transactional(readOnly = true)
    public PaymentConceptListResponseDto findByIdForAdmin(UUID paymentConceptAmountId) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        PaymentConceptAmount amount = paymentConceptAmountRepository.findByIdWithDetails(paymentConceptAmountId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró el monto con ID: " + paymentConceptAmountId));

        if (!amount.getPaymentConcept().getTenant().equals(tenantId)) {
            log.warn("Intento de acceso denegado. El monto {} no pertenece al tenant {}",
                    paymentConceptAmountId, tenantId);
            throw new EntityNotFoundException(
                    "No se encontró el monto con ID: " + paymentConceptAmountId);
        }

        return this.toResponseDto(amount);
    }

    /**
     * Actualiza el estado de un PaymentConceptAmount (hijo) específico.
     *
     * @param paymentConceptAmountId El UUID del monto/grado a actualizar.
     * @param statusCode El CÓDIGO del nuevo estado (ej. "INACTIVO").
     * @return El DTO actualizado.
     */
    @Transactional
    public PaymentConceptListResponseDto patchAmountStatus(UUID paymentConceptAmountId, String statusCode) {

        log.debug("Iniciando cambio de estado para PaymentConceptAmount ID: {} al estado: {}",
                paymentConceptAmountId, statusCode);

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("El contexto del tenant (tenantId) es nulo.");
        }

        StatusEntity newStatus = statusRepository.findByCode(statusCode)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Estado no encontrado con el código: " + statusCode));

        PaymentConceptAmount amount = paymentConceptAmountRepository.findByIdWithDetails(paymentConceptAmountId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró el monto con ID: " + paymentConceptAmountId));

        if (!amount.getPaymentConcept().getTenant().equals(tenantId)) {
            log.warn("Intento de acceso denegado. El monto {} no pertenece al tenant {}",
                    paymentConceptAmountId, tenantId);
            throw new EntityNotFoundException(
                    "No se encontró el monto con ID: " + paymentConceptAmountId);
        }

        if (newStatus.getCode().equals(StatusConstants.INACTIVE)) {
            amount.setActive(false);
        }

        amount.setStatus(newStatus);

        PaymentConceptAmount savedAmount = paymentConceptAmountRepository.save(amount);

        log.info("Estado del monto {} actualizado a {}", savedAmount.getId(), newStatus.getCode());

        return this.toResponseDto(savedAmount);
    }

    private PaymentConceptListResponseDto toResponseDto(PaymentConceptAmount amount) {

        // 1. Obtener la entidad "padre" (el concepto)
        PaymentConcept concept = amount.getPaymentConcept();

        // 2. Calcular la vigencia
        boolean vigente = false;
        LocalDate today = LocalDate.now();
        if (concept.getPaymentFrom() != null && concept.getPaymentUntil() != null) {
            vigente = !today.isBefore(concept.getPaymentFrom()) && !today.isAfter(concept.getPaymentUntil());
        }

        return PaymentConceptListResponseDto.builder()
                .name(concept.getName())
                .academicYear(concept.getAcademicYear())
                .paymentFrom(concept.getPaymentFrom())
                .paymentUntil(concept.getPaymentUntil())
                .isActive(amount.isActive())
                .isVigente(vigente)
                .paymentPurposeId(concept.getPaymentPurpose() != null ? concept.getPaymentPurpose().getId() : null)
                .paymentPurposeName(concept.getPaymentPurpose() != null ? concept.getPaymentPurpose().getName() : null)
                .createdAt(concept.getCreatedAt())
                .id(amount.getId())
                .amount(amount.getAmount() != null ? amount.getAmount().toString() : null)
                .currency(amount.getCurrency())
                .gradeId(amount.getGrade() != null ? amount.getGrade().getId() : null)
                .gradeName(amount.getGrade() != null ? amount.getGrade().getName() : null)
                .statusId(amount.getStatus() != null ? amount.getStatus().getId() : null)
                .statusName(amount.getStatus() != null ? amount.getStatus().getName() : null)
                .campusId(amount.getCampus() != null ? amount.getCampus().getId() : null)
                .campusName(amount.getCampus() != null ? amount.getCampus().getName() : null)
                .campusBranchId(amount.getCampusBranch() != null ? amount.getCampusBranch().getId() : null)
                .campusBranchName(amount.getCampusBranch() != null ? amount.getCampusBranch().getName() : null)

                .build();
    }

    /**
     * Revisa el objeto Pageable y reemplaza un nombre de propiedad de ordenamiento
     * (ej. "createdAt") por la ruta JPA correcta (ej. "paymentConcept.createdAt").
     *
     * @param pageable  El Pageable original que viene del controlador.
     * @param from      El nombre de la propiedad en el DTO (ej. "createdAt").
     * @param to        La ruta JPA correcta en la entidad (ej. "paymentConcept.createdAt").
     * @return Un nuevo Pageable con la ruta de ordenamiento corregida.
     */
    private Pageable remapSortProperty(Pageable pageable, String from, String to) {
        Sort oldSort = pageable.getSort();
        if (oldSort.isUnsorted()) {
            return pageable;
        }

        // Itera sobre todas las órdenes de clasificación (puede haber múltiples)
        List<Sort.Order> newOrders = oldSort.stream()
                .map(order -> {
                    // Si la propiedad coincide con la que queremos cambiar...
                    if (order.getProperty().equals(from)) {
                        // ...retorna una nueva Orden con la ruta corregida.
                        return new Sort.Order(order.getDirection(), to);
                    }
                    // Si no, déjala como estaba.
                    return order;
                })
                .collect(Collectors.toList());

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(newOrders));
    }

    @Transactional
    public PaymentConcept updateConcept(UUID conceptId, PaymentConceptRequestDTO dto) {

        UUID tenantId = TenantContext.getTenantId();
        UUID userId = SecurityUtils.getCurrentUserId();

        // --- 1. Cargar Entidades Requeridas ---
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado."));

        StatusEntity statusActive = statusRepository.findByCode(StatusConstants.ACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Estado 'ACTIVO' no encontrado."));

        // (Importante) Asumo que tienes un estado INACTIVO para el "soft-delete"
        StatusEntity statusInactive = statusRepository.findByCode(StatusConstants.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Estado 'INACTIVO' no encontrado."));

        // --- 2. Buscar y Validar el Concepto (Padre) ---
        // Usamos el query con FETCH para traer los hijos (amounts)
        PaymentConcept concept = paymentConceptRepository.findByIdAndTenantWithAmounts(conceptId, tenantId)
                .orElseThrow(() -> new EntityNotFoundException("Concepto de pago no encontrado o no pertenece al tenant. ID: " + conceptId));

        // Validar regla de negocio (¿Existe OTRO concepto activo para este año?)
        paymentConceptRepository.findByTenantAndAcademicYearAndIsActiveTrueAndIdNot(tenantId, dto.getAcademicYear(), conceptId)
                .ifPresent(prev -> {
                    throw new IllegalStateException("Ya existe OTRO concepto de pago activo para el año académico " + dto.getAcademicYear());
                });

        PaymentPurposeDict paymentPurpose = paymentPurposeDictRepository.findById(dto.getPaymentPurposeId())
                .orElseThrow(() -> new EntityNotFoundException("Propósito de pago no encontrado."));

        // --- 3. Actualizar Campos del Concepto (Padre) ---
        concept.setName(dto.getName());
        concept.setPaymentPurpose(paymentPurpose);
        concept.setAcademicYear(dto.getAcademicYear());
        concept.setPaymentFrom(dto.getPaymentFrom());
        concept.setPaymentUntil(dto.getPaymentUntil());
        concept.setActive(dto.isActive());
        concept.setUpdatedBy(user);
        concept.setUpdatedAt(OffsetDateTime.now());

        // (Guardamos el padre, aunque JPA lo haría al final del @Transactional)
        paymentConceptRepository.save(concept);

        Campus campus = campusRepository.findByIdAndTenantId(dto.getCampusId(), tenantId)
                .orElseThrow(() -> new EntityNotFoundException("Colegio no encontrado o no pertenece al tenant."));

        CampusBranch campusBranch = campusBranchRepository.findById(dto.getCampusBranchId())
                .orElseThrow(() -> new EntityNotFoundException("Sede no encontrada o no pertenece al tenant."));


        // Convertimos el DTO de entrada a un Mapa para búsqueda rápida por GradeId
        Map<UUID, PaymentConceptAmountRequestDTO> dtoAmountsMap = dto.getAmounts().stream()
                .collect(Collectors.toMap(PaymentConceptAmountRequestDTO::getGradeId, Function.identity()));

        List<PaymentConceptAmount> amountsToSave = new ArrayList<>();
        List<PaymentConceptAmount> finalActiveAmounts = new ArrayList<>();

        // Loop 1: Iterar sobre los montos EXISTENTES en la BD
        for (PaymentConceptAmount existingAmount : concept.getAmounts()) {
            UUID existingGradeId = existingAmount.getGrade().getId();

            // Verificamos si el monto existente (por GradeId) está en el DTO
            if (dtoAmountsMap.containsKey(existingGradeId)) {
                // SÍ ESTÁ: Actualizamos (UPSERT)
                PaymentConceptAmountRequestDTO dtoAmount = dtoAmountsMap.get(existingGradeId);

                existingAmount.setAmount(dtoAmount.getAmount());
                existingAmount.setCurrency(dtoAmount.getCurrency());
                existingAmount.setCampus(campus); // Actualiza al campus del DTO
                existingAmount.setCampusBranch(campusBranch); // Actualiza a la sede del DTO
                existingAmount.setStatus(statusActive); // Lo (re)activamos
                existingAmount.setActive(dto.isActive()); // Sincroniza con el padre

                amountsToSave.add(existingAmount);
                finalActiveAmounts.add(existingAmount);

                // Removemos del mapa para saber cuáles son nuevos
                dtoAmountsMap.remove(existingGradeId);

            } else {
                // NO ESTÁ: Desactivamos (SOFT-DELETE)
                existingAmount.setStatus(statusInactive);
                existingAmount.setActive(false);
                amountsToSave.add(existingAmount);
            }
        }

        // Loop 2: Iterar sobre los montos restantes en el DTO (los que son NUEVOS)
        for (PaymentConceptAmountRequestDTO dtoAmount : dtoAmountsMap.values()) {
            // CREAR
            AcademicGrade grade = academicGradeRepository.findByIdAndTenantId(dtoAmount.getGradeId(), tenantId)
                    .orElseThrow(() -> new EntityNotFoundException("Grado no encontrado o no pertenece al tenant."));

            PaymentConceptAmount newAmount = PaymentConceptAmount.builder()
                    .paymentConcept(concept)
                    .grade(grade)
                    .campus(campus)
                    .campusBranch(campusBranch)
                    .status(statusActive)
                    .isActive(dto.isActive())
                    .amount(dtoAmount.getAmount())
                    .currency(dtoAmount.getCurrency())
                    .build();

            amountsToSave.add(newAmount);
            finalActiveAmounts.add(newAmount);
        }

        // 6. Guardar todos los cambios en los hijos
        paymentConceptAmountRepository.saveAll(amountsToSave);

        // 7. Seteamos la lista de montos *activos* en el padre para la respuesta
        concept.setAmounts(finalActiveAmounts);

        return concept;
    }
}