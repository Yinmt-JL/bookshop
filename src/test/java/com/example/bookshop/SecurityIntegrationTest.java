package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.AdminMapper;
import com.example.bookshop.mapper.ReaderMapper;

/**
 * IT-01 ~ IT-04：登录拦截与角色隔离。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ReaderMapper readerMapper;
    @Autowired
    private AdminMapper adminMapper;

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

    private MockHttpSession readerSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.READER, newReader("it_reader"));
        return session;
    }

    private MockHttpSession adminSession() {
        // AdminInitializer 在上下文启动时创建了默认管理员
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>().last("limit 1"));
        assertThat(admin).as("默认管理员应已由 AdminInitializer 创建").isNotNull();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.ADMIN, admin);
        return session;
    }

    /** 断言重定向到某前缀（避免 Ant 通配符把 ? 当单字符通配） */
    private String redirectOf(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder)
            throws Exception {
        var result = mockMvc.perform(builder).andExpect(status().is3xxRedirection()).andReturn();
        String url = result.getResponse().getRedirectedUrl();
        assertThat(url).isNotNull();
        return url;
    }

    @Test
    @DisplayName("IT-01 未登录访问 /books 重定向到登录页并带回跳参数")
    void anonymousBooksRedirectsToLogin() throws Exception {
        String url = redirectOf(get("/books"));
        assertThat(url).startsWith("/login?redirect=");
        assertThat(url).contains("%2Fbooks");
    }

    @Test
    @DisplayName("IT-02 未登录访问 /cart 与 /orders 同样被拦截")
    void anonymousCartAndOrdersRedirect() throws Exception {
        assertThat(redirectOf(get("/cart"))).startsWith("/login?redirect=");
        assertThat(redirectOf(get("/orders"))).startsWith("/login?redirect=");
    }

    @Test
    @DisplayName("IT-03 读者登录态访问 /admin/books 被挡回后台登录页")
    void readerCannotReachAdmin() throws Exception {
        String url = redirectOf(get("/admin/books").session(readerSession()));
        assertThat(url).startsWith("/admin/login?redirect=");
    }

    @Test
    @DisplayName("IT-04 管理员登录态可访问后台图书与订单页")
    void adminCanReachAdminPages() throws Exception {
        mockMvc.perform(get("/admin/books").session(adminSession()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("图书管理")));

        mockMvc.perform(get("/admin/orders").session(adminSession()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("IT-04b 未登录访问后台重定向到 /admin/login")
    void anonymousAdminRedirects() throws Exception {
        assertThat(redirectOf(get("/admin"))).startsWith("/admin/login");
    }

    @Test
    @DisplayName("IT-04c 读者登录页、注册页与首页可匿名访问")
    void publicPagesAreAccessible() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/login")).andExpect(status().isOk());
        mockMvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("IT-04d 登录失败不创建登录态")
    void failedLoginDoesNotCreateSession() throws Exception {
        var result = mockMvc.perform(post("/login")
                        .param("username", "no-such-user")
                        .param("password", "whatever"))
                .andExpect(status().isOk())
                .andReturn();

        var session = result.getRequest().getSession(false);
        assertThat(session == null || session.getAttribute(SessionKeys.READER) == null).isTrue();
    }
}
