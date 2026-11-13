package com.example.bookshop.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.PageNav;
import com.example.bookshop.common.QueryStrings;
import com.example.bookshop.dto.BookFormDTO;
import com.example.bookshop.entity.Book;
import com.example.bookshop.service.BookService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 后台图书管理。整个 /admin/** 由 AdminLoginInterceptor 保护。
 */
@Controller
@RequiredArgsConstructor
public class AdminBookController {

    private static final int PAGE_SIZE = 10;
    private static final List<String> CATEGORIES =
            List.of("计算机", "文学", "历史", "软件工程", "艺术", "经济管理");

    private final BookService bookService;

    /** 图书列表：支持关键字与上下架筛选、分页 */
    @GetMapping("/admin/books")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") long page,
                       Model model) {
        IPage<Book> result = bookService.pageForAdmin(keyword, status, page, PAGE_SIZE);
        long[] summary = bookService.countSummary();

        model.addAttribute("page", result);
        model.addAttribute("nav", PageNav.of(result.getCurrent(), result.getPages()));
        model.addAttribute("pagerBase", QueryStrings.pagerBase("/admin/books", keyword, status));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("status", status);
        model.addAttribute("totalCount", summary[0]);
        model.addAttribute("onShelfCount", summary[1]);
        model.addAttribute("soldOutCount", summary[2]);
        return "admin/book-list";
    }

    /** 新增表单 */
    @GetMapping("/admin/books/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("bookForm")) {
            BookFormDTO form = new BookFormDTO();
            form.setStatus(Book.STATUS_ON);
            form.setStock(1);
            model.addAttribute("bookForm", form);
        }
        model.addAttribute("editMode", false);
        model.addAttribute("categories", CATEGORIES);
        return "admin/book-form";
    }

    /** 保存新增 */
    @PostMapping("/admin/books")
    public String create(@Valid @ModelAttribute("bookForm") BookFormDTO form,
                         BindingResult binding,
                         Model model,
                         RedirectAttributes ra) {
        if (binding.hasErrors()) {
            model.addAttribute("editMode", false);
            model.addAttribute("categories", CATEGORIES);
            return "admin/book-form";
        }
        Long id = bookService.create(form);
        ra.addFlashAttribute("successTip", "已新增《" + form.getTitle().trim() + "》");
        return "redirect:/admin/books/" + id + "/edit";
    }

    /** 编辑表单 */
    @GetMapping("/admin/books/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Book book;
        try {
            book = bookService.getRequired(id);
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
            return "redirect:/admin/books";
        }
        if (!model.containsAttribute("bookForm")) {
            model.addAttribute("bookForm", BookFormDTO.from(book));
        }
        model.addAttribute("book", book);
        model.addAttribute("editMode", true);
        model.addAttribute("categories", CATEGORIES);
        return "admin/book-form";
    }

    /** 保存编辑 */
    @PostMapping("/admin/books/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("bookForm") BookFormDTO form,
                         BindingResult binding,
                         Model model,
                         RedirectAttributes ra) {
        if (binding.hasErrors()) {
            model.addAttribute("editMode", true);
            model.addAttribute("book", bookService.getRequired(id));
            model.addAttribute("categories", CATEGORIES);
            return "admin/book-form";
        }
        try {
            bookService.update(id, form);
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
            return "redirect:/admin/books";
        }
        ra.addFlashAttribute("successTip", "已保存《" + form.getTitle().trim() + "》的修改");
        return "redirect:/admin/books/" + id + "/edit";
    }

    /** 删除 */
    @PostMapping("/admin/books/{id}/delete")
    public String delete(@PathVariable Long id,
                         @RequestParam(required = false) String keyword,
                         @RequestParam(required = false) Integer status,
                         @RequestParam(defaultValue = "1") long page,
                         RedirectAttributes ra) {
        try {
            Book book = bookService.getRequired(id);
            bookService.delete(id);
            ra.addFlashAttribute("successTip", "已删除《" + book.getTitle() + "》");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
        }
        return "redirect:/admin/books" + queryString(keyword, status, page);
    }

    /** 上架 / 下架切换 */
    @PostMapping("/admin/books/{id}/status")
    public String toggleStatus(@PathVariable Long id,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Integer status,
                               @RequestParam(defaultValue = "1") long page,
                               RedirectAttributes ra) {
        try {
            Book book = bookService.getRequired(id);
            int next = bookService.toggleStatus(id);
            ra.addFlashAttribute("successTip", "《" + book.getTitle() + "》已"
                    + (next == Book.STATUS_ON ? "上架" : "下架"));
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorTip", e.getMessage());
        }
        return "redirect:/admin/books" + queryString(keyword, status, page);
    }

    /** 保留筛选条件与页码，回到列表时视图不跳变 */
    private String queryString(String keyword, Integer status, long page) {
        StringBuilder sb = new StringBuilder();
        char sep = '?';
        if (StringUtils.hasText(keyword)) {
            sb.append(sep).append("keyword=")
              .append(URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8));
            sep = '&';
        }
        if (status != null) {
            sb.append(sep).append("status=").append(status);
            sep = '&';
        }
        if (page > 1) {
            sb.append(sep).append("page=").append(page);
        }
        return sb.toString();
    }
}
