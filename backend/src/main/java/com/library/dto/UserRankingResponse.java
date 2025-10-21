package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 用户排行响应DTO
 */
@Data
@AllArgsConstructor
public class UserRankingResponse {
    private Long userId;
    private String username;
    private Long borrowCount;
}
