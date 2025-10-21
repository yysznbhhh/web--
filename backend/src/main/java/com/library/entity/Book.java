package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图书实体类
 */
@Data
@TableName("books")
public class Book {
    
    /**
     * 图书ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 书名
     */
    @TableField("title")
    private String title;
    
    /**
     * 作者
     */
    @TableField("author")
    private String author;
    
    /**
     * 简介
     */
    @TableField("description")
    private String description;
    
    /**
     * 分类
     */
    @TableField("category")
    private String category;
    
    /**
     * ISBN
     */
    @TableField("isbn")
    private String isbn;
    
    /**
     * 当前库存
     */
    @TableField("stock")
    private Integer stock;
    
    /**
     * 总库存
     */
    @TableField("total_stock")
    private Integer totalStock;
    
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
