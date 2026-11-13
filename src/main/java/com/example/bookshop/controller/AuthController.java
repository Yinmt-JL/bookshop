package com.example.bookshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.common.SessionKeys;
import com.example.bookshop.dto.AdminRegisterDTO;
import com.example.bookshop.dto.LoginDTO;
import com.example.bookshop.dto.RegisterDTO;
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 注册、登录、退出。读者与管理员入口分离，登录成功后重建 Session（防会话固定）。
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ==================== 读者注册 ====================

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionKeys.READER) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("registerDTO")) {
            model.addAttribute("registerDTO", new RegisterDTO());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO dto,
                           BindingResult binding,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.registerReader(dto);
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.USERNAME_EXISTS.getCode()) {
                binding.rejectValue("username", "duplicate", e.getMessage());
            } else if (e.getCode() == ResultCode.PARAM_ERROR.getCode()) {
                binding.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            } else {
                model.addAttribute("formError", e.getMessage());
            }
            return "auth/register";
        }
        redirectAttributes.addFlashAttribute("successTip",
                "注册成功！系统已赠送 ¥1000.00 购书款，请登录后使用。");
        return "redirect:/login";
    }

    // ==================== 读者登录 ====================

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionKeys.READER) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("loginDTO")) {
            model.addAttribute("loginDTO", new LoginDTO());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginDTO") LoginDTO dto,
                        BindingResult binding,
                        @RequestParam(value = "redirect", required = false) String redirect,
                        HttpServletRequest request,
                        Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("redirect", redirect);
            return "auth/login";
        }
        Reader reader;
        try {
            reader = authService.loginReader(dto);
        } catch (BusinessException e) {
            model.addAttribute("loginError", e.getMessage());
            model.addAttribute("redirect", redirect);
            return "auth/login";
        }
        // 会话固定防护：废弃旧 Session，换新 Session 再写入登录态
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionKeys.READER, reader);
        session.setMaxInactiveInterval(30 * 60);
        return "redirect:" + safeRedirect(redirect, "/");
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }

    // ==================== 管理员登录 ====================

    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionKeys.ADMIN) != null) {
            return "redirect:/admin";
        }
        if (!model.containsAttribute("loginDTO")) {
            model.addAttribute("loginDTO", new LoginDTO());
        }
        return "auth/admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@Valid @ModelAttribute("loginDTO") LoginDTO dto,
                             BindingResult binding,
                             @RequestParam(value = "redirect", required = false) String redirect,
                             HttpServletRequest request,
                             Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("redirect", redirect);
            return "auth/admin-login";
        }
        Admin admin;
        try {
            admin = authService.loginAdmin(dto);
        } catch (BusinessException e) {
            model.addAttribute("loginError", e.getMessage());
            model.addAttribute("redirect", redirect);
            return "auth/admin-login";
        }
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionKeys.ADMIN, admin);
        session.setMaxInactiveInterval(30 * 60);
        return "redirect:" + safeRedirect(redirect, "/admin");
    }

    // ==================== 管理员注册 ====================

    @GetMapping("/admin/register")
    public String adminRegisterPage(Model model) {
        if (!model.containsAttribute("adminRegisterDTO")) {
            model.addAttribute("adminRegisterDTO", new AdminRegisterDTO());
        }
        return "auth/admin-register";
    }

    @PostMapping("/admin/register")
    public String adminRegister(@Valid @ModelAttribute("adminRegisterDTO") AdminRegisterDTO dto,
                                BindingResult binding,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            return "auth/admin-register";
        }
        try {
            authService.registerAdmin(dto);
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.USERNAME_EXISTS.getCode()) {
                binding.rejectValue("username", "duplicate", e.getMessage());
            } else if (e.getCode() == ResultCode.PARAM_ERROR.getCode()) {
                binding.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            } else {
                model.addAttribute("formError", e.getMessage());
            }
            return "auth/admin-register";
        }
        redirectAttributes.addFlashAttribute("successTip", "管理员账号创建成功，请登录。");
        return "redirect:/admin/login";
    }

    @PostMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login?logout";
    }

    /**
     * 只允许站内相对路径，防止开放重定向。
     */
    private String safeRedirect(String redirect, String fallback) {
        if (redirect == null || redirect.isBlank()) {
            return fallback;
        }
        String target = redirect.trim();
        if (target.startsWith("/") && !target.startsWith("//") && !target.contains("\\")) {
            return target;
        }
        return fallback;
    }
}
