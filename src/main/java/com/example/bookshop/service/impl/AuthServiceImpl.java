package com.example.bookshop.service.impl;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.dto.AdminRegisterDTO;
import com.example.bookshop.dto.LoginDTO;
import com.example.bookshop.dto.RegisterDTO;
import com.example.bookshop.entity.Admin;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.AdminMapper;
import com.example.bookshop.mapper.ReaderMapper;
import com.example.bookshop.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ReaderMapper readerMapper;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.business.initial-balance:1000.00}")
    private BigDecimal initialBalance;

    @Override
    @Transactional
    public void registerReader(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "两次输入的密码不一致");
        }
        if (existsReader(dto.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS, "用户名已存在，请换一个");
        }
        Reader reader = new Reader();
        reader.setUsername(dto.getUsername().trim());
        reader.setPassword(passwordEncoder.encode(dto.getPassword()));
        reader.setNickname(StringUtils.hasText(dto.getNickname())
                ? dto.getNickname().trim() : dto.getUsername().trim());
        reader.setPhone(StringUtils.hasText(dto.getPhone()) ? dto.getPhone().trim() : null);
        reader.setBalance(initialBalance);
        reader.setStatus(1);
        try {
            readerMapper.insert(reader);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS, "用户名已存在，请换一个");
        }
    }

    @Override
    @Transactional
    public void registerAdmin(AdminRegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "两次输入的密码不一致");
        }
        long count = adminMapper.selectCount(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, dto.getUsername().trim()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS, "管理员账号已存在");
        }
        Admin admin = new Admin();
        admin.setUsername(dto.getUsername().trim());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        admin.setRealName(StringUtils.hasText(dto.getRealName())
                ? dto.getRealName().trim() : "管理员");
        admin.setRole("ADMIN");
        try {
            adminMapper.insert(admin);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS, "管理员账号已存在");
        }
    }

    @Override
    public Reader loginReader(LoginDTO dto) {
        Reader reader = readerMapper.selectOne(new LambdaQueryWrapper<Reader>()
                .eq(Reader::getUsername, dto.getUsername().trim()));
        if (reader == null || !passwordEncoder.matches(dto.getPassword(), reader.getPassword())) {
            throw new BusinessException(ResultCode.BAD_CREDENTIALS, "用户名或密码错误");
        }
        if (reader.getStatus() != null && reader.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED, "该账号已被禁用，请联系管理员");
        }
        return reader;
    }

    @Override
    public Admin loginAdmin(LoginDTO dto) {
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, dto.getUsername().trim()));
        if (admin == null || !passwordEncoder.matches(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException(ResultCode.BAD_CREDENTIALS, "用户名或密码错误");
        }
        return admin;
    }

    private boolean existsReader(String username) {
        return Optional.ofNullable(readerMapper.selectCount(new LambdaQueryWrapper<Reader>()
                .eq(Reader::getUsername, username.trim()))).orElse(0L) > 0;
    }
}
