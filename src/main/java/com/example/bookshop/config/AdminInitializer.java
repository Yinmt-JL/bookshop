package com.example.bookshop.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.bookshop.entity.Admin;
import com.example.bookshop.mapper.AdminMapper;

import lombok.RequiredArgsConstructor;

/**
 * 首次启动时创建默认管理员 admin / admin123。
 * 不在 SQL 中硬编码 BCrypt 哈希，密码由 PasswordEncoder 生成。
 */
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (adminMapper.selectCount(null) > 0) {
            return;
        }
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
        log.warn("已创建默认管理员 admin / admin123，请尽快修改密码");
    }
}
