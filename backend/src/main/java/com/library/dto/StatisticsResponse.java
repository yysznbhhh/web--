package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 统计概览响应DTO
 */
@Data
@AllArgsConstructor
public class StatisticsResponse {
    private Long currentBorrowedCount;
    private Double returnRate;
    private Long totalBooks;
    private Long totalUsers;
}
