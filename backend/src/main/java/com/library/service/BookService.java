package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.BookRequest;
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

/**
 * 图书服务
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final BorrowingMapper borrowingMapper;

    /**
     * 分页查询图书列表
     */
    public PageResponse<Book> getBooks(int page, int size, String keyword, String category) {
        Page<Book> pageRequest = new Page<>(page, size);
        QueryWrapper<Book> queryWrapper = new QueryWrapper<>();

        // 关键字搜索（书名或作者）
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("title", keyword)
                    .or()
                    .like("author", keyword)
            );
        }

        // 分类筛选
        if (StringUtils.hasText(category)) {
            queryWrapper.eq("category", category);
        }

        // 按创建时间倒序
        queryWrapper.orderByDesc("created_at");

        IPage<Book> result = bookMapper.selectPage(pageRequest, queryWrapper);

        return new PageResponse<>(
                result.getRecords(),
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getPages()
        );
    }

    /**
     * 根据ID查询图书详情
     */
    public Book getBookById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new ResourceNotFoundException("图书不存在");
        }
        return book;
    }

    /**
     * 新增图书
     */
    @Transactional
    public Book createBook(BookRequest request) {
        // 检查ISBN是否已存在
        if (StringUtils.hasText(request.getIsbn())) {
            QueryWrapper<Book> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("isbn", request.getIsbn());
            if (bookMapper.selectCount(queryWrapper) > 0) {
                throw new BadRequestException("ISBN已存在");
            }
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setCategory(request.getCategory());
        book.setIsbn(request.getIsbn());
        book.setStock(request.getStock());
        book.setTotalStock(request.getTotalStock());

        bookMapper.insert(book);
        return book;
    }

    /**
     * 更新图书
     */
    @Transactional
    public Book updateBook(Long id, BookRequest request) {
        Book book = getBookById(id);

        // 检查ISBN是否与其他图书重复
        if (StringUtils.hasText(request.getIsbn()) && !request.getIsbn().equals(book.getIsbn())) {
            QueryWrapper<Book> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("isbn", request.getIsbn());
            queryWrapper.ne("id", id);
            if (bookMapper.selectCount(queryWrapper) > 0) {
                throw new BadRequestException("ISBN已存在");
            }
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setCategory(request.getCategory());
        book.setIsbn(request.getIsbn());
        book.setStock(request.getStock());
        book.setTotalStock(request.getTotalStock());

        bookMapper.updateById(book);
        return book;
    }

    /**
     * 删除图书
     */
    @Transactional
    public void deleteBook(Long id) {
        Book book = getBookById(id);

        // 检查是否有未归还的借阅记录
        QueryWrapper<Borrowing> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("book_id", id);
        queryWrapper.eq("status", "BORROWED");
        long borrowedCount = borrowingMapper.selectCount(queryWrapper);

        if (borrowedCount > 0) {
            throw new BadRequestException("该图书有未归还的借阅记录，无法删除");
        }

        bookMapper.deleteById(id);
    }
}
