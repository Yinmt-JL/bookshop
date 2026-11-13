package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Admin;

import jakarta.servlet.http.HttpSession;

/**
 * 后台首页（阶段二占位）：登录后的落地页，阶段三替换为数据看板。
 */
@Controller
public class AdminHomeController {

    @GetMapping("/admin")
    public String index(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute(SessionKeys.ADMIN);
        model.addAttribute("admin", admin);
        return "admin/index";
    }
}
