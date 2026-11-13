package com.example.bookshop.controller;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Reader;

import jakarta.servlet.http.HttpSession;

/**
 * 读者个人中心（阶段二）：展示账号与余额，验证登录拦截器。
 */
@Controller
public class ProfileController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute(SessionKeys.READER);
        model.addAttribute("reader", reader);
        model.addAttribute("createdAtText",
                reader.getCreatedAt() == null ? "-" : reader.getCreatedAt().format(FMT));
        return "reader/profile";
    }
}
