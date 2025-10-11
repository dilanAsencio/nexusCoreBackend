package com.nexuscore.common.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.Serializable;
import java.util.List;

/**
 * DTO cacheable para representar páginas de resultados.
 * <p>
 * Esta clase resuelve el problema de serialización/deserialización
 * de PageImpl con Redis, proporcionando un wrapper simple que
 * Jackson puede manejar correctamente.
 * </p>
 *
 * @param <T> tipo de contenido de la página
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Schema(description = "Página de resultados cacheable")
public class CacheablePage<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "Lista de elementos en la página actual")
    private final List<T> content;
    
    @Schema(description = "Número de página actual (base 0)")
    private final int pageNumber;
    
    @Schema(description = "Tamaño de la página")
    private final int pageSize;
    
    @Schema(description = "Número total de elementos")
    private final long totalElements;
    
    @Schema(description = "Número total de páginas")
    private final int totalPages;
    
    @Schema(description = "Indica si es la primera página")
    private final boolean first;
    
    @Schema(description = "Indica si es la última página")
    private final boolean last;
    
    @Schema(description = "Indica si hay una página anterior")
    private final boolean hasPrevious;
    
    @Schema(description = "Indica si hay una página siguiente")
    private final boolean hasNext;

    /**
     * Constructor para deserialización de Jackson.
     */
    @JsonCreator
    public CacheablePage(
            @JsonProperty("content") List<T> content,
            @JsonProperty("pageNumber") int pageNumber,
            @JsonProperty("pageSize") int pageSize,
            @JsonProperty("totalElements") long totalElements) {
        
        this.content = content;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / (double) pageSize) : 0;
        this.first = pageNumber == 0;
        this.last = pageNumber >= totalPages - 1;
        this.hasPrevious = pageNumber > 0;
        this.hasNext = pageNumber < totalPages - 1;
    }

    /**
     * Crea un CacheablePage desde un Page de Spring Data.
     *
     * @param page la página de Spring Data
     * @param <T> tipo de contenido
     * @return CacheablePage equivalente
     */
    public static <T> CacheablePage<T> of(Page<T> page) {
        return new CacheablePage<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements()
        );
    }

    /**
     * Convierte este CacheablePage a un Page de Spring Data.
     *
     * @return Page de Spring Data equivalente
     */
    public Page<T> toPage() {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return new PageImpl<>(content, pageable, totalElements);
    }

    public List<T> getContent() {
        return content;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }

    public boolean isHasPrevious() {
        return hasPrevious;
    }

    public boolean isHasNext() {
        return hasNext;
    }
}
