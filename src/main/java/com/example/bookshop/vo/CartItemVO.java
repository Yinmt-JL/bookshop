package com.example.bookshop.vo;

import java.math.BigDecimal;

import lombok.Data;

/**
 * 购物车行视图：购物车条目 + 关联图书信息 + 小计。
 */
@Data
public class CartItemVO {

    private Long itemId;
    private Long bookId;
    private Integer quantity;

    private String title;
    private String author;
    private BigDecimal price;
    private Integer stock;
    /** 图书上架状态：1 上架 0 下架 */
    private Integer bookStatus;
    private String coverUrl;

    /** 小计 = 单价 × 数量 */
    public BigDecimal getSubtotal() {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    /** 该行是否可结算：上架且库存足够 */
    public boolean isPurchasable() {
        return bookStatus != null && bookStatus == 1
                && stock != null && quantity != null && stock >= quantity;
    }

    /** 数量是否超过库存 */
    public boolean isOverStock() {
        return stock != null && quantity != null && quantity > stock;
    }

    /** 图书是否已下架 */
    public boolean isOffShelf() {
        return bookStatus == null || bookStatus != 1;
    }
}
