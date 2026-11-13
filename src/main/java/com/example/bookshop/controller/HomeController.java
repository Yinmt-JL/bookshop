package com.example.bookshop.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringBootVersion;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;

import jakarta.servlet.http.HttpSession;

/**
 * 首页 / 系统自检页。同时用于验证 MVC、Thymeleaf、SQLite 初始化与登录态展示。
 */
@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final JdbcTemplate jdbcTemplate;

    public HomeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("appName", "网上书店系统");
        model.addAttribute("javaVersion", System.getProperty("java.version"));
        model.addAttribute("osName", System.getProperty("os.name"));
        model.addAttribute("springBootVersion", SpringBootVersion.getVersion());

        Reader reader = (Reader) session.getAttribute(SessionKeys.READER);
        Admin admin = (Admin) session.getAttribute(SessionKeys.ADMIN);
        model.addAttribute("reader", reader);
        model.addAttribute("admin", admin);

        try {
            Integer tableCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'",
                    Integer.class);
            Integer bookCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM book", Integer.class);
            model.addAttribute("dbOk", true);
            model.addAttribute("tableCount", tableCount == null ? 0 : tableCount);
            model.addAttribute("bookCount", bookCount == null ? 0 : bookCount);
        } catch (DataAccessException e) {
            log.error("数据库自检失败", e);
            model.addAttribute("dbOk", false);
            model.addAttribute("dbError", e.getMostSpecificCause().getMessage());
        }
        return "index";
    }
}
