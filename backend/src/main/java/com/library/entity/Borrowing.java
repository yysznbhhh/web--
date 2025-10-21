package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 借阅记录实体类
 */
@Data
@TableName("borrowings")
public class Borrowing {
    
    /**
     * 借阅记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 图书ID
     */
    @TableField("book_id")
    private Long bookId;
    
    /**
     * 借阅日期
     */
    @TableField("borrow_date")
    private LocalDate borrowDate;
    
    /**
     * 归还日期
     */
    @TableField("return_date")
    private LocalDate returnDate;
    
    /**
     * 借阅状态：BORROWED-借出中，RETURNED-已归还，OVERDUE-超期
     */
    @TableField("status")
    private String status;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
