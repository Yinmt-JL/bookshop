package com.example.bookshop.service;

import java.util.List;

import com.example.bookshop.vo.CartItemVO;
import com.example.bookshop.vo.CartSummaryVO;

/**
 * 购物车业务。
 */
public interface CartService {

    /** 加入购物车：同书累加，校验上架与库存 */
    CartSummaryVO addItem(Long readerId, Long bookId, int quantity);

    /** 修改某一行的数量 */
    CartSummaryVO updateQuantity(Long readerId, Long itemId, int quantity);

    /** 删除某一行 */
    CartSummaryVO removeItem(Long readerId, Long itemId);

    /** 清空购物车 */
    void clear(Long readerId);

    /** 购物车明细 */
    List<CartItemVO> listDetail(Long readerId);

    /** 汇总：件数与总额 */
    CartSummaryVO summary(Long readerId);

    /** 导航角标用的件数 */
    int countForBadge(Long readerId);
}
