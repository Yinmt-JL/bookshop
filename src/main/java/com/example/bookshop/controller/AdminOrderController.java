package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.common.PageNav;
import com.example.bookshop.common.QueryStrings;
import com.example.bookshop.service.OrderService;
import com.example.bookshop.vo.OrderVO;

import lombok.RequiredArgsConstructor;

/**
 * 后台订单查询。
 */
@Controller
@RequiredArgsConstructor
public class AdminOrderController {

    private static final int PAGE_SIZE = 15;

    private final OrderService orderService;

    @GetMapping("/admin/orders")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") long page,
                       Model model) {
        IPage<OrderVO> result = orderService.pageForAdmin(keyword, page, PAGE_SIZE);
        model.addAttribute("page", result);
        model.addAttribute("nav", PageNav.of(result.getCurrent(), result.getPages()));
        model.addAttribute("pagerBase", QueryStrings.pagerBase("/admin/orders", keyword, null));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "admin/order-list";
    }
}
