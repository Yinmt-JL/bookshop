package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.BookService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 首页。展示最新上架的图书，并根据登录态给出不同的入口。
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private static final int FEATURED_SIZE = 4;

    private final BookService bookService;

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("appName", "网上书店");
        model.addAttribute("reader", (Reader) session.getAttribute(SessionKeys.READER));
        model.addAttribute("admin", (Admin) session.getAttribute(SessionKeys.ADMIN));
        model.addAttribute("featured",
                bookService.pageOnShelf(null, 1, FEATURED_SIZE).getRecords());
        return "index";
    }
}
