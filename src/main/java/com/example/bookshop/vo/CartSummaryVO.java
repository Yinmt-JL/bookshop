package com.example.bookshop.vo;

import java.math.BigDecimal;

import lombok.Data;

/**
 * 购物车汇总：用于导航角标与结算栏。
 */
@Data
public class CartSummaryVO {

    /** 商品总件数 */
    private int itemCount;

    /** 商品总额 */
    private BigDecimal totalAmount;
}
