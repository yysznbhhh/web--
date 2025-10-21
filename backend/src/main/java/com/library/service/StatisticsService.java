package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.dto.BookRankingResponse;
import com.library.dto.StatisticsResponse;
import com.library.dto.UserRankingResponse;
import com.library.entity.Book;
import com.library.entity.Borrowing;
import com.library.entity.User;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowingMapper;
import com.library.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计服务
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final BorrowingMapper borrowingMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    /**
     * 获取统计概览
     */
    public StatisticsResponse getStatistics(LocalDate startDate, LocalDate endDate) {
        // 当前借出数量
        QueryWrapper<Borrowing> borrowedQuery = new QueryWrapper<>();
        if (startDate != null) {
            borrowedQuery.ge("borrow_date", startDate);
        }
        if (endDate != null) {
            borrowedQuery.le("borrow_date", endDate);
        }
        borrowedQuery.eq("status", "BORROWED");
        long currentBorrowedCount = borrowingMapper.selectCount(borrowedQuery);

        // 计算归还率
        QueryWrapper<Borrowing> totalQuery = new QueryWrapper<>();
        if (startDate != null) {
            totalQuery.ge("borrow_date", startDate);
        }
        if (endDate != null) {
            totalQuery.le("borrow_date", endDate);
        }
        long totalBorrowings = borrowingMapper.selectCount(totalQuery);
        
        QueryWrapper<Borrowing> returnedQuery = new QueryWrapper<>();
        if (startDate != null) {
            returnedQuery.ge("borrow_date", startDate);
        }
        if (endDate != null) {
            returnedQuery.le("borrow_date", endDate);
        }
        returnedQuery.in("status", "RETURNED", "OVERDUE");
        long returnedCount = borrowingMapper.selectCount(returnedQuery);
        
        double returnRate = totalBorrowings > 0 ? (double) returnedCount / totalBorrowings * 100 : 0.0;

        // 总图书数
        long totalBooks = bookMapper.selectCount(null);

        // 总用户数
        long totalUsers = userMapper.selectCount(null);

        return new StatisticsResponse(currentBorrowedCount, returnRate, totalBooks, totalUsers);
    }

    /**
     * 获取热门图书排行
     */
    public List<BookRankingResponse> getPopularBooks(int limit) {
        List<Borrowing> allBorrowings = borrowingMapper.selectList(null);
        
        // 按图书ID分组统计借阅次数
        Map<Long, Long> bookBorrowCounts = allBorrowings.stream()
                .collect(Collectors.groupingBy(Borrowing::getBookId, Collectors.counting()));

        // 排序并获取前N个
        List<BookRankingResponse> rankings = new ArrayList<>();
        bookBorrowCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .forEach(entry -> {
                    Book book = bookMapper.selectById(entry.getKey());
                    if (book != null) {
                        rankings.add(new BookRankingResponse(
                                book.getId(),
                                book.getTitle(),
                                book.getAuthor(),
                                entry.getValue()
                        ));
                    }
                });

        return rankings;
    }

    /**
     * 获取用户借阅排行
     */
    public List<UserRankingResponse> getActiveUsers(int limit) {
        List<Borrowing> allBorrowings = borrowingMapper.selectList(null);
        
        // 按用户ID分组统计借阅次数
        Map<Long, Long> userBorrowCounts = allBorrowings.stream()
                .collect(Collectors.groupingBy(Borrowing::getUserId, Collectors.counting()));

        // 排序并获取前N个
        List<UserRankingResponse> rankings = new ArrayList<>();
        userBorrowCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .forEach(entry -> {
                    User user = userMapper.selectById(entry.getKey());
                    if (user != null) {
                        rankings.add(new UserRankingResponse(
                                user.getId(),
                                user.getUsername(),
                                entry.getValue()
                        ));
                    }
                });

        return rankings;
    }
}
