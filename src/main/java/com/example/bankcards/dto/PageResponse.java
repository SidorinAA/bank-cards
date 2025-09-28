package com.example.bankcards.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private Long totalElements;
    private Integer totalPages;
    private Set<T> data;
}
