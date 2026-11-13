package com.example.bookshop.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.CartService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 给所有页面注入购物车角标数量，避免每个 Controller 重复查询。
 * 未登录时不查询，直接给 0。
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final CartService cartService;

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        Object value = session.getAttribute(SessionKeys.READER);
        if (value instanceof Reader reader) {
            return cartService.countForBadge(reader.getId());
        }
        return 0;
    }
}
