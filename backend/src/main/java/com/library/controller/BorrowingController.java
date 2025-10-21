package com.library.controller;

import com.library.dto.BorrowRequest;
import com.library.dto.PageResponse;
import com.library.entity.Borrowing;
import com.library.security.UserPrincipal;
import com.library.service.BorrowingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 借阅控制器
 */
@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;

    /**
     * 借阅图书
     */
    @PostMapping
    public ResponseEntity<Borrowing> borrowBook(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody BorrowRequest request) {
        Borrowing borrowing = borrowingService.borrowBook(userPrincipal.getId(), request.getBookId());
        return ResponseEntity.ok(borrowing);
    }

    /**
     * 归还图书
     */
    @PutMapping("/{id}/return")
    public ResponseEntity<Borrowing> returnBook(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Borrowing borrowing = borrowingService.returnBook(userPrincipal.getId(), id);
        return ResponseEntity.ok(borrowing);
    }

    /**
     * 查询当前用户借阅记录
     */
    @GetMapping("/my")
    public ResponseEntity<PageResponse<Borrowing>> getMyBorrowings(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        PageResponse<Borrowing> response = borrowingService.getUserBorrowings(
                userPrincipal.getId(), page, size, status);
        return ResponseEntity.ok(response);
    }

    /**
     * 查询所有借阅记录（管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<Borrowing>> getAllBorrowings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) String status) {
        PageResponse<Borrowing> response = borrowingService.getAllBorrowings(
                page, size, userId, bookId, status);
        return ResponseEntity.ok(response);
    }

    /**
     * 更新借阅状态（管理员）
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Borrowing> updateBorrowingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String status = request.get("status");
        Borrowing borrowing = borrowingService.updateBorrowingStatus(id, status);
        return ResponseEntity.ok(borrowing);
    }

    /**
     * 导出借阅记录为CSV（管理员）
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> exportBorrowings(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) String status) {
        String csv = borrowingService.exportBorrowingsToCSV(userId, bookId, status);
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=utf-8")
                .header("Content-Disposition", "attachment; filename=borrowings.csv")
                .body(csv);
    }
}
