package com.example.bookshop.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.CartService;
import com.example.bookshop.vo.CartItemVO;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 购物车。全部走服务端表单 POST，操作后重定向，避免刷新重复提交。
 */
@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        Long readerId = currentReaderId(session);
        List<CartItemVO> items = cartService.listDetail(readerId);

        BigDecimal total = BigDecimal.ZERO;
        boolean hasBlocked = false;
        for (CartItemVO item : items) {
            total = total.add(item.getSubtotal());
            if (!item.isPurchasable()) {
                hasBlocked = true;
            }
        }

        Reader reader = (Reader) session.getAttribute(SessionKeys.READER);
        model.addAttribute("items", items);
        model.addAttribute("totalAmount", total.setScale(2, RoundingMode.HALF_UP));
        model.addAttribute("hasBlocked", hasBlocked);
        model.addAttribute("balance", reader.getBalance());
        model.addAttribute("balanceEnough",
                reader.getBalance() != null && reader.getBalance().compareTo(total) >= 0);
        return "cart/list";
    }

    /** 从图书列表加入购物车 */
    @PostMapping("/cart/add")
    public String add(@RequestParam Long bookId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @RequestParam(defaultValue = "/books") String from,
                      HttpSession session,
                      RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        try {
            cartService.addItem(readerId, bookId, quantity);
            ra.addFlashAttribute("successTip", "已加入购物车");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
        }
        return "redirect:" + safePath(from, "/books");
    }

    /** 修改某一行的数量 */
    @PostMapping("/cart/items/{itemId}/quantity")
    public String updateQuantity(@PathVariable Long itemId,
                                 @RequestParam int quantity,
                                 HttpSession session,
                                 RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        try {
            cartService.updateQuantity(readerId, itemId, quantity);
            ra.addFlashAttribute("successTip", "数量已更新");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
        }
        return "redirect:/cart";
    }

    /** 删除某一行 */
    @PostMapping("/cart/items/{itemId}/delete")
    public String removeItem(@PathVariable Long itemId,
                             HttpSession session,
                             RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        try {
            cartService.removeItem(readerId, itemId);
            ra.addFlashAttribute("successTip", "已从购物车移除");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
        }
        return "redirect:/cart";
    }

    /** 清空购物车 */
    @PostMapping("/cart/clear")
    public String clear(HttpSession session, RedirectAttributes ra) {
        Long readerId = currentReaderId(session);
        cartService.clear(readerId);
        ra.addFlashAttribute("successTip", "购物车已清空");
        return "redirect:/cart";
    }

    private Long currentReaderId(HttpSession session) {
        Reader reader = (Reader) session.getAttribute(SessionKeys.READER);
        return reader.getId();
    }

    /** 只允许站内相对路径，防止开放重定向 */
    private String safePath(String path, String fallback) {
        if (path == null || path.isBlank()) {
            return fallback;
        }
        String target = path.trim();
        if (target.startsWith("/") && !target.startsWith("//") && !target.contains("\\")) {
            return target;
        }
        return fallback;
    }
}
