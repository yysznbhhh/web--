package com.library.controller;

import com.library.dto.BookRankingResponse;
import com.library.dto.StatisticsResponse;
import com.library.dto.UserRankingResponse;
import com.library.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取统计概览
     */
    @GetMapping("/overview")
    public ResponseEntity<StatisticsResponse> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StatisticsResponse response = statisticsService.getStatistics(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取热门图书排行
     */
    @GetMapping("/popular-books")
    public ResponseEntity<List<BookRankingResponse>> getPopularBooks(
            @RequestParam(defaultValue = "10") int limit) {
        List<BookRankingResponse> response = statisticsService.getPopularBooks(limit);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户借阅排行
     */
    @GetMapping("/active-users")
    public ResponseEntity<List<UserRankingResponse>> getActiveUsers(
            @RequestParam(defaultValue = "10") int limit) {
        List<UserRankingResponse> response = statisticsService.getActiveUsers(limit);
        return ResponseEntity.ok(response);
    }
}
