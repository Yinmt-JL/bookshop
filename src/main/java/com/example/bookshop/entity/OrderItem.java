package com.example.bookshop.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 订单明细。书名与单价是下单时的快照，图书后续改价或删除都不影响历史订单。
 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long bookId;

    /** 书名快照 */
    private String bookTitle;

    /** 成交单价快照 */
    private BigDecimal unitPrice;

    private Integer quantity;

    /** 小计 = 单价 × 数量 */
    private BigDecimal subtotal;
}
