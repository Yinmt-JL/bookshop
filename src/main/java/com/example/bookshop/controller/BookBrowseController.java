package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.common.PageNav;
import com.example.bookshop.common.QueryStrings;
import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.BookService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 前台图书浏览（仅上架图书）。路径受 ReaderLoginInterceptor 保护。
 */
@Controller
@RequiredArgsConstructor
public class BookBrowseController {

    private static final int PAGE_SIZE = 12;

    private final BookService bookService;

    @GetMapping("/books")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") long page,
                       HttpSession session,
                       Model model) {
        IPage<Book> result = bookService.pageOnShelf(keyword, page, PAGE_SIZE);

        model.addAttribute("page", result);
        model.addAttribute("nav", PageNav.of(result.getCurrent(), result.getPages()));
        model.addAttribute("pagerBase", QueryStrings.pagerBase("/books", keyword, null));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("reader", (Reader) session.getAttribute(SessionKeys.READER));
        return "book/list";
    }
}
