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
 * 订单主表。当前只有「已支付」一种状态。
 */
@Data
@TableName("orders")
public class Orders {

    public static final String STATUS_PAID = "PAID";

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long readerId;

    private BigDecimal totalAmount;

    private String status;

    private LocalDateTime payTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
