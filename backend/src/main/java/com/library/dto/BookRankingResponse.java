package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 图书排行响应DTO
 */
@Data
@AllArgsConstructor
public class BookRankingResponse {
    private Long bookId;
    private String title;
    private String author;
    private Long borrowCount;
}
