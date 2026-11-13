package com.example.bookshop.controller;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.ReaderMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 读者个人中心：展示账号与余额。
 *
 * <p>Session 中的 Reader 只是登录那一刻的快照，余额会随结算变化，
 * 因此每次进入个人中心都从数据库重新读取，并把最新对象回写 Session，
 * 保证页面头部余额与数据库一致。</p>
 */
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ReaderMapper readerMapper;

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Reader cached = (Reader) session.getAttribute(SessionKeys.READER);
        Reader reader = readerMapper.selectById(cached.getId());
        if (reader == null) {
            session.invalidate();
            return "redirect:/login";
        }
        session.setAttribute(SessionKeys.READER, reader);
        model.addAttribute("reader", reader);
        model.addAttribute("createdAtText",
                reader.getCreatedAt() == null ? "-" : reader.getCreatedAt().format(FMT));
        return "reader/profile";
    }
}
