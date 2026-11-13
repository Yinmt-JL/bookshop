package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.CartItem;
import com.example.bookshop.entity.OrderItem;
import com.example.bookshop.entity.Orders;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.CartMapper;
import com.example.bookshop.mapper.OrderItemMapper;
import com.example.bookshop.mapper.OrderMapper;
import com.example.bookshop.mapper.ReaderMapper;
import com.example.bookshop.service.CartService;
import com.example.bookshop.service.OrderService;
import com.example.bookshop.vo.OrderVO;

/**
 * UT-08 ~ UT-10：结算事务。
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;
    @Autowired
    private CartService cartService;
    @Autowired
    private ReaderMapper readerMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;

    private Long newReader(String username, String balance) {
        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        reader.setNickname(username);
        reader.setBalance(new BigDecimal(balance));
        reader.setStatus(1);
        readerMapper.insert(reader);
        return reader.getId();
    }

    private int stockOf(Long bookId) {
        return bookMapper.selectById(bookId).getStock();
    }

    @Test
    @DisplayName("UT-08 余额不足时抛出 BALANCE_NOT_ENOUGH，余额/库存/订单均不变")
    void insufficientBalanceRollsBack() {
        Long readerId = newReader("ut08user", "10.00");
        cartService.addItem(readerId, 1L, 1); // 149.00
        int stockBefore = stockOf(1L);

        assertThatThrownBy(() -> orderService.checkout(readerId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.BALANCE_NOT_ENOUGH.getCode()));

        assertThat(readerMapper.selectById(readerId).getBalance())
                .isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(stockOf(1L)).isEqualTo(stockBefore);
        assertThat(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, readerId))).isZero();
        // 购物车保留
        assertThat(cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, readerId))).isEqualTo(1);
    }

    @Test
    @DisplayName("UT-09 库存不足时整单回滚，其他图书库存不受影响")
    void insufficientStockRollsBackWholeOrder() {
        Long readerId = newReader("ut09user", "1000.00");
        cartService.addItem(readerId, 1L, 1);   // 149.00，库存 12
        cartService.addItem(readerId, 4L, 1);   // 49.00，库存 20
        int stock1 = stockOf(1L);
        int stock4 = stockOf(4L);

        // 人为把图书 4 的库存改小，制造结算时库存不足
        Book patch = new Book();
        patch.setId(4L);
        patch.setStock(0);
        bookMapper.updateById(patch);

        assertThatThrownBy(() -> orderService.checkout(readerId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.STOCK_SHORT.getCode()));

        // 图书 1 的库存必须原样（说明前面的扣减被回滚）
        assertThat(stockOf(1L)).isEqualTo(stock1);
        assertThat(stockOf(4L)).isZero();
        assertThat(readerMapper.selectById(readerId).getBalance())
                .isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, readerId))).isZero();
    }

    @Test
    @DisplayName("UT-10 正常结算：扣余额、扣库存、生成订单与明细、清空购物车")
    void checkoutSucceeds() {
        Long readerId = newReader("ut10user", "1000.00");
        cartService.addItem(readerId, 1L, 2);   // 149 × 2 = 298
        cartService.addItem(readerId, 4L, 1);   // 49 × 1 = 49
        int stock1 = stockOf(1L);
        int stock4 = stockOf(4L);

        OrderVO order = orderService.checkout(readerId);

        assertThat(order.getOrderNo()).startsWith("BO").hasSize(20);
        assertThat(order.getTotalAmount()).isEqualByComparingTo(new BigDecimal("347.00"));
        assertThat(order.getItemCount()).isEqualTo(3);
        assertThat(order.getStatus()).isEqualTo(Orders.STATUS_PAID);

        // 余额 1000 - 347
        assertThat(readerMapper.selectById(readerId).getBalance())
                .isEqualByComparingTo(new BigDecimal("653.00"));
        // 库存分别减 2 与 1
        assertThat(stockOf(1L)).isEqualTo(stock1 - 2);
        assertThat(stockOf(4L)).isEqualTo(stock4 - 1);
        // 购物车已清空
        assertThat(cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, readerId))).isZero();

        // 明细快照
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        assertThat(items).hasSize(2);
        assertThat(items).allSatisfy(i -> {
            assertThat(i.getBookTitle()).isNotBlank();
            assertThat(i.getUnitPrice()).isNotNull();
            assertThat(i.getSubtotal()).isEqualByComparingTo(
                    i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
        });
    }

    @Test
    @DisplayName("UT-10b 空购物车结算抛出 CART_EMPTY")
    void emptyCartRejected() {
        Long readerId = newReader("ut10buser", "1000.00");

        assertThatThrownBy(() -> orderService.checkout(readerId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.CART_EMPTY.getCode()));
    }

    @Test
    @DisplayName("UT-10c 他人订单不可查看，抛出 FORBIDDEN")
    void cannotReadOthersOrder() {
        Long owner = newReader("ut10cowner", "1000.00");
        Long intruder = newReader("ut10cintruder", "1000.00");
        cartService.addItem(owner, 3L, 1);
        OrderVO order = orderService.checkout(owner);

        assertThatThrownBy(() -> orderService.getByOrderNo(intruder, order.getOrderNo()))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.FORBIDDEN.getCode()));
    }
}
