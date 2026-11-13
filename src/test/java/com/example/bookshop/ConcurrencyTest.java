package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

/**
 * T5.4 并发扣减验证：库存为 N 的图书被 M 个读者同时结算，
 * 成功订单数不得超过 N，库存不得为负。
 *
 * <p>本用例不使用 @Transactional，因为它要真正提交事务并制造并发；
 * 测试结束后在 {@link #cleanup()} 中删除自己造的数据。</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class ConcurrencyTest {

    private static final int STOCK = 3;
    private static final int BUYERS = 8;

    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private ReaderMapper readerMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private CartService cartService;
    @Autowired
    private OrderService orderService;

    private final List<Long> createdReaderIds = new ArrayList<>();
    private Long createdBookId;

    @AfterEach
    void cleanup() {
        if (createdBookId != null) {
            cartMapper.delete(new LambdaQueryWrapper<CartItem>()
                    .eq(CartItem::getBookId, createdBookId));
        }
        for (Long readerId : createdReaderIds) {
            List<Orders> orders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                    .eq(Orders::getReaderId, readerId));
            for (Orders order : orders) {
                orderItemMapper.delete(new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));
                orderMapper.deleteById(order.getId());
            }
            cartMapper.deleteByReader(readerId);
            readerMapper.deleteById(readerId);
        }
        if (createdBookId != null) {
            orderItemMapper.delete(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getBookId, createdBookId));
            bookMapper.deleteById(createdBookId);
        }
        createdReaderIds.clear();
        createdBookId = null;
    }

    private Book createLimitedBook() {
        Book book = new Book();
        book.setTitle("并发测试专用图书");
        book.setAuthor("测试");
        book.setPrice(new BigDecimal("10.00"));
        book.setStock(STOCK);
        book.setStatus(1);
        bookMapper.insert(book);
        return book;
    }

    private Reader createReader(String username) {
        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        reader.setNickname(username);
        reader.setBalance(new BigDecimal("1000.00"));
        reader.setStatus(1);
        readerMapper.insert(reader);
        createdReaderIds.add(reader.getId());
        return reader;
    }

    @Test
    @DisplayName("并发结算不超卖：8 个读者抢 3 件库存，成功数 ≤ 3，库存 ≥ 0")
    void concurrentCheckoutDoesNotOversell() throws Exception {
        Book book = createLimitedBook();
        createdBookId = book.getId();

        List<Long> readerIds = new ArrayList<>();
        for (int i = 0; i < BUYERS; i++) {
            Reader reader = createReader("concurrent_user_" + i);
            readerIds.add(reader.getId());
            cartService.addItem(reader.getId(), book.getId(), 1);
        }

        ExecutorService pool = Executors.newFixedThreadPool(BUYERS);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (Long readerId : readerIds) {
            Callable<Void> task = () -> {
                start.await();
                try {
                    orderService.checkout(readerId);
                    success.incrementAndGet();
                } catch (RuntimeException expected) {
                    // 库存不足或余额不足都属预期失败
                }
                return null;
            };
            futures.add(pool.submit(task));
        }

        start.countDown();
        for (Future<?> f : futures) {
            f.get(60, TimeUnit.SECONDS);
        }
        pool.shutdown();
        assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

        Book after = bookMapper.selectById(book.getId());
        assertThat(after.getStock()).isGreaterThanOrEqualTo(0);
        assertThat(success.get()).isLessThanOrEqualTo(STOCK);
        assertThat(after.getStock()).isEqualTo(STOCK - success.get());

        // 成功下单的人数与库存消耗一致
        long orders = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .in(Orders::getReaderId, readerIds));
        assertThat(orders).isEqualTo(success.get());
    }

    @Test
    @DisplayName("条件扣减本身是安全的：库存为 1 时第二次扣减返回 0")
    void conditionalDeductStopsAtZero() {
        Book book = createLimitedBook();
        createdBookId = book.getId();

        Book patch = new Book();
        patch.setId(book.getId());
        patch.setStock(1);
        bookMapper.updateById(patch);

        assertThat(bookMapper.deductStock(book.getId(), 1)).isEqualTo(1);
        assertThat(bookMapper.deductStock(book.getId(), 1)).isZero();
        assertThat(bookMapper.selectById(book.getId()).getStock()).isZero();
    }

    @Test
    @DisplayName("余额条件扣减：余额不足时返回 0，不会扣成负数")
    void conditionalDeductBalanceStopsAtZero() {
        Reader reader = createReader("balance_guard_user");
        reader.setBalance(new BigDecimal("50.00"));
        readerMapper.updateById(reader);

        assertThat(readerMapper.deductBalance(reader.getId(), new BigDecimal("30.00"))).isEqualTo(1);
        assertThat(readerMapper.deductBalance(reader.getId(), new BigDecimal("30.00"))).isZero();
        assertThat(readerMapper.selectById(reader.getId()).getBalance())
                .isEqualByComparingTo(new BigDecimal("20.00"));
    }
}
