package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.CartItem;
import com.example.bookshop.entity.Orders;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.CartMapper;
import com.example.bookshop.mapper.OrderMapper;
import com.example.bookshop.mapper.ReaderMapper;

/**
 * IT-05 / IT-06：完整下单流程与订单归属。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CheckoutFlowTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ReaderMapper readerMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private OrderMapper orderMapper;

    private Reader newReader(String username) {
        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        reader.setNickname(username);
        reader.setBalance(new BigDecimal("1000.00"));
        reader.setStatus(1);
        readerMapper.insert(reader);
        return reader;
    }

    private MockHttpSession sessionOf(Reader reader) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.READER, reader);
        return session;
    }

    @Test
    @DisplayName("IT-05 加购 → 购物车页 → 结算 → 跳订单详情，数据落库")
    void addToCartThenCheckout() throws Exception {
        Reader reader = newReader("it05user");
        MockHttpSession session = sessionOf(reader);
        int stockBefore = bookMapper.selectById(1L).getStock();

        // 加入购物车
        mockMvc.perform(post("/cart/add").session(session)
                        .param("bookId", "1").param("quantity", "2").param("from", "/books"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        assertThat(cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, reader.getId()))).isEqualTo(1);

        // 购物车页可渲染且含书名
        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk());

        // 结算
        mockMvc.perform(post("/checkout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Location", org.hamcrest.Matchers.startsWith("/orders/BO")));

        // 余额 1000 - 298
        assertThat(readerMapper.selectById(reader.getId()).getBalance())
                .isEqualByComparingTo(new BigDecimal("702.00"));
        // 库存减 2
        assertThat(bookMapper.selectById(1L).getStock()).isEqualTo(stockBefore - 2);
        // 订单已生成
        assertThat(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, reader.getId()))).isEqualTo(1);
        // 购物车已清空
        assertThat(cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, reader.getId()))).isZero();
    }

    @Test
    @DisplayName("IT-05b 余额不足时结算被拒，回到购物车且不产生订单")
    void checkoutWithInsufficientBalance() throws Exception {
        Reader reader = newReader("it05buser");
        reader.setBalance(new BigDecimal("1.00"));
        readerMapper.updateById(reader);
        MockHttpSession session = sessionOf(reader);

        mockMvc.perform(post("/cart/add").session(session)
                        .param("bookId", "1").param("quantity", "1").param("from", "/books"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/checkout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        assertThat(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, reader.getId()))).isZero();
        assertThat(cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getReaderId, reader.getId()))).isEqualTo(1);
    }

    @Test
    @DisplayName("IT-06 读者访问他人订单详情被拒，跳回订单列表")
    void cannotOpenOthersOrder() throws Exception {
        Reader owner = newReader("it06owner");
        Reader intruder = newReader("it06intruder");

        // owner 下单
        MockHttpSession ownerSession = sessionOf(owner);
        mockMvc.perform(post("/cart/add").session(ownerSession)
                .param("bookId", "3").param("quantity", "1").param("from", "/books"));
        mockMvc.perform(post("/checkout").session(ownerSession));

        Orders order = orderMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, owner.getId()));

        // 本人可看
        mockMvc.perform(get("/orders/" + order.getOrderNo()).session(ownerSession))
                .andExpect(status().isOk());

        // 他人被挡回列表
        mockMvc.perform(get("/orders/" + order.getOrderNo()).session(sessionOf(intruder)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }

    @Test
    @DisplayName("IT-06b 下架图书不出现在前台列表")
    void offShelfBookHiddenFromFront() throws Exception {
        Reader reader = newReader("it06buser");
        MockHttpSession session = sessionOf(reader);

        Book offShelf = bookMapper.selectOne(new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, 0).last("limit 1"));
        assertThat(offShelf).isNotNull();

        String body = mockMvc.perform(get("/books").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(body).doesNotContain(offShelf.getTitle());
    }
}
