package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.PageNav;
import com.example.bookshop.common.QueryStrings;
import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.OrderService;
import com.example.bookshop.vo.OrderVO;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 结算支付与读者订单。
 */
@Controller
@RequiredArgsConstructor
public class OrderController {

    private static final int PAGE_SIZE = 10;

    private final OrderService orderService;

    /** 结算支付：成功跳订单详情，失败回购物车并提示 */
    @PostMapping("/checkout")
    public String checkout(HttpSession session, RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        try {
            OrderVO order = orderService.checkout(readerId);
            ra.addFlashAttribute("successTip",
                    "支付成功，订单号 " + order.getOrderNo() + "，共 "
                            + order.getItemCount() + " 件商品");
            return "redirect:/orders/" + order.getOrderNo();
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
            return "redirect:/cart";
        }
    }

    /** 我的订单 */
    @GetMapping("/orders")
    public String list(HttpSession session,
                       @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") long page,
                       Model model) {
        Long readerId = currentReaderId(session);
        IPage<OrderVO> result = orderService.pageForReader(readerId, page, PAGE_SIZE);
        model.addAttribute("page", result);
        model.addAttribute("nav", PageNav.of(result.getCurrent(), result.getPages()));
        model.addAttribute("pagerBase", QueryStrings.pagerBase("/orders", null, null));
        return "order/list";
    }

    /** 订单详情，校验归属 */
    @GetMapping("/orders/{orderNo}")
    public String detail(@PathVariable String orderNo,
                         HttpSession session,
                         Model model,
                         RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        try {
            model.addAttribute("order", orderService.getByOrderNo(readerId, orderNo));
            return "order/detail";
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
            return "redirect:/orders";
        }
    }

    private Long currentReaderId(HttpSession session) {
        return ((Reader) session.getAttribute(SessionKeys.READER)).getId();
    }
}
