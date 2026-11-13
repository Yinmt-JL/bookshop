package com.example.bookshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 图书。status=1 上架（前台可见、可加购），status=0 下架。
 */
@Data
@TableName("book")
public class Book {

    /** 上架 */
    public static final int STATUS_ON = 1;
    /** 下架 */
    public static final int STATUS_OFF = 0;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String author;

    private String publisher;

    private String isbn;

    private String category;

    private BigDecimal price;

    private Integer stock;

    private String coverUrl;

    private String description;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 是否上架 */
    public boolean isOnShelf() {
        return status != null && status == STATUS_ON;
    }

    /** 是否缺货 */
    public boolean isSoldOut() {
        return stock == null || stock <= 0;
    }
}
