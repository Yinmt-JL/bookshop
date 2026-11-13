package com.example.bookshop.service;

import com.example.bookshop.dto.AdminRegisterDTO;
import com.example.bookshop.dto.LoginDTO;
import com.example.bookshop.dto.RegisterDTO;
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;

/**
 * 注册与登录业务。
 */
public interface AuthService {

    /** 读者注册：用户名查重、BCrypt、赠送购书款 */
    void registerReader(RegisterDTO dto);

    /** 管理员注册 */
    void registerAdmin(AdminRegisterDTO dto);

    /** 读者登录，失败抛 BusinessException */
    Reader loginReader(LoginDTO dto);

    /** 管理员登录，失败抛 BusinessException */
    Admin loginAdmin(LoginDTO dto);
}
