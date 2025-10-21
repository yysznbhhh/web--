package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 分页响应DTO
 */
@Data
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private long total;
    private int page;
    private int size;
    private long totalPages;
}
