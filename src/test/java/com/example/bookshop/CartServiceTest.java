package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.entity.CartItem;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.CartMapper;
import com.example.bookshop.mapper.ReaderMapper;
import com.example.bookshop.service.CartService;
import com.example.bookshop.vo.CartSummaryVO;

/**
 * UT-04 ~ UT-07：购物车。
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartServiceTest {

    @Autowired
    private CartService cartService;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ReaderMapper readerMapper;

    private Long newReader(String username) {
        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        reader.setNickname(username);
        reader.setBalance(new BigDecimal("1000.00"));
        reader.setStatus(1);
        readerMapper.insert(reader);
        return reader.getId();
    }

    private CartItem itemOf(Long readerId, Long bookId) {
        return cartMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, readerId)
                .eq(CartItem::getBookId, bookId));
    }

    @Test
    @DisplayName("UT-04 首次加购插入一行，数量正确")
    void firstAddInsertsOneRow() {
        Long readerId = newReader("ut04user");

        CartSummaryVO summary = cartService.addItem(readerId, 1L, 2);

        CartItem item = itemOf(readerId, 1L);
        assertThat(item).isNotNull();
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(summary.getItemCount()).isEqualTo(2);
        // 149.00 × 2
        assertThat(summary.getTotalAmount()).isEqualByComparingTo(new BigDecimal("298.00"));
    }

    @Test
    @DisplayName("UT-05 重复加购累加到同一行，不新增记录")
    void repeatedAddAccumulates() {
        Long readerId = newReader("ut05user");

        cartService.addItem(readerId, 2L, 1);
        cartService.addItem(readerId, 2L, 2);

        long rows = cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, readerId));
        assertThat(rows).isEqualTo(1);
        assertThat(itemOf(readerId, 2L).getQuantity()).isEqualTo(3);
    }

    @Test
    @DisplayName("UT-06 加购数量超过库存时抛出 STOCK_SHORT")
    void overStockRejected() {
        Long readerId = newReader("ut06user");

        // 图书 7（百年孤独）库存为 0
        assertThatThrownBy(() -> cartService.addItem(readerId, 7L, 1))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.STOCK_SHORT.getCode()));

        assertThat(itemOf(readerId, 7L)).isNull();
    }

    @Test
    @DisplayName("UT-07 操作他人购物车条目抛出 FORBIDDEN")
    void cannotTouchOthersCart() {
        Long owner = newReader("ut07owner");
        Long intruder = newReader("ut07intruder");
        cartService.addItem(owner, 3L, 1);
        Long itemId = itemOf(owner, 3L).getId();

        assertThatThrownBy(() -> cartService.updateQuantity(intruder, itemId, 5))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.FORBIDDEN.getCode()));

        assertThatThrownBy(() -> cartService.removeItem(intruder, itemId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.FORBIDDEN.getCode()));

        // 原条目未受影响
        assertThat(cartMapper.selectById(itemId).getQuantity()).isEqualTo(1);
    }

    @Test
    @DisplayName("UT-07b 下架图书不可加入购物车")
    void offShelfBookRejected() {
        Long readerId = newReader("ut07buser");

        // 图书 10（计算机网络）状态为下架
        assertThatThrownBy(() -> cartService.addItem(readerId, 10L, 1))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已下架");
    }
}
