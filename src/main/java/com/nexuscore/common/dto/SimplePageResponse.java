package com.nexuscore.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimplePageResponse<T> {
    private List<T> content;
    private int currentPage;
    private long totalElements;
    private int totalPages;
}