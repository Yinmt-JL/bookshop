package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.dto.RegisterDTO;
import com.example.bookshop.dto.LoginDTO;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.ReaderMapper;
import com.example.bookshop.service.AuthService;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * UT-01 ~ UT-03：注册与登录。
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private ReaderMapper readerMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private RegisterDTO newRegister(String username) {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername(username);
        dto.setPassword("pass1234");
        dto.setConfirmPassword("pass1234");
        dto.setNickname("测试读者");
        return dto;
    }

    @Test
    @DisplayName("UT-01 注册后余额为 1000.00，密码以 BCrypt 存储")
    void registerGrantsBalanceAndHashesPassword() {
        authService.registerReader(newRegister("ut01user"));

        Reader saved = readerMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Reader>()
                        .eq(Reader::getUsername, "ut01user"));

        assertThat(saved).isNotNull();
        assertThat(saved.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(saved.getStatus()).isEqualTo(1);
        // 不存明文，且能被 BCrypt 校验通过
        assertThat(saved.getPassword()).isNotEqualTo("pass1234");
        assertThat(saved.getPassword()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("pass1234", saved.getPassword())).isTrue();
    }

    @Test
    @DisplayName("UT-02 用户名重复时抛出 USERNAME_EXISTS")
    void duplicateUsernameRejected() {
        authService.registerReader(newRegister("ut02user"));

        assertThatThrownBy(() -> authService.registerReader(newRegister("ut02user")))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getCode())
                        .isEqualTo(ResultCode.USERNAME_EXISTS.getCode()));
    }

    @Test
    @DisplayName("UT-03 密码错误与账号不存在返回同一提示，避免账号枚举")
    void wrongPasswordAndUnknownUserShareMessage() {
        authService.registerReader(newRegister("ut03user"));

        LoginDTO wrongPwd = new LoginDTO();
        wrongPwd.setUsername("ut03user");
        wrongPwd.setPassword("wrongpass");

        LoginDTO noUser = new LoginDTO();
        noUser.setUsername("ghost-user");
        noUser.setPassword("whatever");

        assertThatThrownBy(() -> authService.loginReader(wrongPwd))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");

        assertThatThrownBy(() -> authService.loginReader(noUser))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("UT-03b 两次密码不一致时注册被拒")
    void passwordMismatchRejected() {
        RegisterDTO dto = newRegister("ut03buser");
        dto.setConfirmPassword("different");

        assertThatThrownBy(() -> authService.registerReader(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("两次输入的密码不一致");

        List<Reader> all = readerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Reader>()
                        .eq(Reader::getUsername, "ut03buser"));
        assertThat(all).isEmpty();
    }
}
