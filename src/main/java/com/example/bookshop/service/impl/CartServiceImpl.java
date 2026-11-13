package com.example.bookshop.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.CartItem;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.CartMapper;
import com.example.bookshop.service.CartService;
import com.example.bookshop.vo.CartItemVO;
import com.example.bookshop.vo.CartSummaryVO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final int MAX_QUANTITY = 99;

    private final CartMapper cartMapper;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public CartSummaryVO addItem(Long readerId, Long bookId, int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "数量需在 1-99 之间");
        }
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图书不存在");
        }
        if (!book.isOnShelf()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "《" + book.getTitle() + "》已下架，无法购买");
        }

        CartItem exist = findItem(readerId, bookId);
        int current = exist == null ? 0 : exist.getQuantity();
        int target = current + quantity;

        if (target > MAX_QUANTITY) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    "《" + book.getTitle() + "》单本最多购买 " + MAX_QUANTITY + " 件");
        }
        if (target > book.getStock()) {
            throw new BusinessException(ResultCode.STOCK_SHORT,
                    "《" + book.getTitle() + "》库存不足，当前仅剩 " + book.getStock() + " 件");
        }

        if (exist == null) {
            CartItem item = new CartItem();
            item.setReaderId(readerId);
            item.setBookId(bookId);
            item.setQuantity(quantity);
            cartMapper.insert(item);
        } else {
            exist.setQuantity(target);
            cartMapper.updateById(exist);
        }
        return summary(readerId);
    }

    @Override
    @Transactional
    public CartSummaryVO updateQuantity(Long readerId, Long itemId, int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "数量需在 1-99 之间");
        }
        CartItem item = requireOwnedItem(readerId, itemId);
        Book book = bookMapper.selectById(item.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图书不存在");
        }
        if (quantity > book.getStock()) {
            throw new BusinessException(ResultCode.STOCK_SHORT,
                    "《" + book.getTitle() + "》库存不足，当前仅剩 " + book.getStock() + " 件");
        }
        item.setQuantity(quantity);
        cartMapper.updateById(item);
        return summary(readerId);
    }

    @Override
    @Transactional
    public CartSummaryVO removeItem(Long readerId, Long itemId) {
        CartItem item = requireOwnedItem(readerId, itemId);
        cartMapper.deleteById(item.getId());
        return summary(readerId);
    }

    @Override
    @Transactional
    public void clear(Long readerId) {
        cartMapper.deleteByReader(readerId);
    }

    @Override
    public List<CartItemVO> listDetail(Long readerId) {
        return cartMapper.selectDetailByReader(readerId);
    }

    @Override
    public CartSummaryVO summary(Long readerId) {
        List<CartItemVO> items = listDetail(readerId);
        int count = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemVO item : items) {
            count += item.getQuantity() == null ? 0 : item.getQuantity();
            total = total.add(item.getSubtotal());
        }
        CartSummaryVO vo = new CartSummaryVO();
        vo.setItemCount(count);
        vo.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    @Override
    public int countForBadge(Long readerId) {
        return cartMapper.sumQuantityByReader(readerId);
    }

    private CartItem findItem(Long readerId, Long bookId) {
        return cartMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, readerId)
                .eq(CartItem::getBookId, bookId));
    }

    /** 校验条目归属，防止操作他人购物车（水平越权） */
    private CartItem requireOwnedItem(Long readerId, Long itemId) {
        CartItem item = itemId == null ? null : cartMapper.selectById(itemId);
        if (item == null || !readerId.equals(item.getReaderId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该购物车条目");
        }
        return item;
    }
}
