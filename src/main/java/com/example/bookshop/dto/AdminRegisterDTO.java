package com.example.bookshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

/**
 * 管理员注册表单。
 */
@Data
public class AdminRegisterDTO {

    @NotBlank(message = "请输入管理员账号")
    @Pattern(regexp = "^\\w{4,20}$", message = "账号需为 4-20 位字母、数字或下划线")
    private String username;

    @NotBlank(message = "请设置密码")
    @Size(min = 6, max = 20, message = "密码长度需为 6-20 位")
    private String password;

    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    @Size(max = 50, message = "姓名最多 50 个字符")
    private String realName;
}
