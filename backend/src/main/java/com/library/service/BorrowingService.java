package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.PageResponse;
import com.library.entity.Book;
import com.library.entity.Borrowing;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 借阅服务
 */
@Service
@RequiredArgsConstructor
public class BorrowingService {

    private final BorrowingMapper borrowingMapper;
    private final BookMapper bookMapper;

    /**
     * 借阅图书
     */
    @Transactional
    public Borrowing borrowBook(Long userId, Long bookId) {
        // 检查图书是否存在
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new ResourceNotFoundException("图书不存在");
        }

        // 检查库存
        if (book.getStock() <= 0) {
            throw new BadRequestException("图书库存不足");
        }

        // 检查用户是否已借阅该图书且未归还
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("book_id", bookId);
        queryWrapper.eq("status", "BORROWED");
        long count = borrowingMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BadRequestException("您已借阅该图书，请先归还后再借阅");
        }

        // 创建借阅记录
        Borrowing borrowing = new Borrowing();
        borrowing.setUserId(userId);
        borrowing.setBookId(bookId);
        borrowing.setBorrowDate(LocalDate.now());
        borrowing.setStatus("BORROWED");

        borrowingMapper.insert(borrowing);

        // 减少库存
        book.setStock(book.getStock() - 1);
        bookMapper.updateById(book);

        return borrowing;
    }

    /**
     * 归还图书
     */
    @Transactional
    public Borrowing returnBook(Long userId, Long borrowingId) {
        // 查询借阅记录
        Borrowing borrowing = borrowingMapper.selectById(borrowingId);
        if (borrowing == null) {
            throw new ResourceNotFoundException("借阅记录不存在");
        }

        // 验证是否是当前用户的借阅记录
        if (!borrowing.getUserId().equals(userId)) {
            throw new BadRequestException("无权操作此借阅记录");
        }

        // 检查是否已归还
        if ("RETURNED".equals(borrowing.getStatus())) {
            throw new BadRequestException("该图书已归还");
        }

        // 更新借阅记录
        borrowing.setReturnDate(LocalDate.now());
        
        // 检查是否超期（超过30天）
        long daysBetween = ChronoUnit.DAYS.between(borrowing.getBorrowDate(), LocalDate.now());
        if (daysBetween > 30) {
            borrowing.setStatus("OVERDUE");
        } else {
            borrowing.setStatus("RETURNED");
        }

        borrowingMapper.updateById(borrowing);

        // 增加库存
        Book book = bookMapper.selectById(borrowing.getBookId());
        if (book != null) {
            book.setStock(book.getStock() + 1);
            bookMapper.updateById(book);
        }

        return borrowing;
    }

    /**
     * 查询用户借阅记录
     */
    public PageResponse<Borrowing> getUserBorrowings(Long userId, int page, int size, String status) {
        Page<Borrowing> pageRequest = new Page<>(page, size);
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        
        queryWrapper.eq("user_id", userId);
        
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");

        IPage<Borrowing> result = borrowingMapper.selectPage(pageRequest, queryWrapper);

        return new PageResponse<>(
                result.getRecords(),
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getPages()
        );
    }

    /**
     * 查询所有借阅记录（管理员）
     */
    public PageResponse<Borrowing> getAllBorrowings(int page, int size, Long userId, Long bookId, String status) {
        Page<Borrowing> pageRequest = new Page<>(page, size);
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        
        if (bookId != null) {
            queryWrapper.eq("book_id", bookId);
        }
        
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");

        IPage<Borrowing> result = borrowingMapper.selectPage(pageRequest, queryWrapper);

        return new PageResponse<>(
                result.getRecords(),
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getPages()
        );
    }

    /**
     * 更新借阅状态（管理员）
     */
    @Transactional
    public Borrowing updateBorrowingStatus(Long borrowingId, String status) {
        Borrowing borrowing = borrowingMapper.selectById(borrowingId);
        if (borrowing == null) {
            throw new ResourceNotFoundException("借阅记录不存在");
        }

        borrowing.setStatus(status);
        borrowingMapper.updateById(borrowing);

        return borrowing;
    }

    /**
     * 导出借阅记录为CSV
     */
    public String exportBorrowingsToCSV(Long userId, Long bookId, String status) {
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        
        if (bookId != null) {
            queryWrapper.eq("book_id", bookId);
        }
        
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");

        var borrowings = borrowingMapper.selectList(queryWrapper);

        StringBuilder csv = new StringBuilder();
        csv.append("ID,用户ID,图书ID,借阅日期,归还日期,状态,创建时间\n");

        for (Borrowing borrowing : borrowings) {
            csv.append(borrowing.getId()).append(",")
               .append(borrowing.getUserId()).append(",")
               .append(borrowing.getBookId()).append(",")
               .append(borrowing.getBorrowDate()).append(",")
               .append(borrowing.getReturnDate() != null ? borrowing.getReturnDate() : "").append(",")
               .append(borrowing.getStatus()).append(",")
               .append(borrowing.getCreatedAt()).append("\n");
        }

        return csv.toString();
    }
}
