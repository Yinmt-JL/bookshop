package com.example.bookshop.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.bookshop.entity.OrderItem;

import lombok.Data;

/**
 * 订单视图：主表信息 + 明细列表。
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime payTime;
    private LocalDateTime createdAt;

    private List<OrderItem> items;

    /** 商品总件数 */
    public int getItemCount() {
        return items == null ? 0 : items.stream()
                .mapToInt(i -> i.getQuantity() == null ? 0 : i.getQuantity())
                .sum();
    }
}
