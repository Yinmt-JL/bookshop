package com.example.bookshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.bookshop.interceptor.AdminLoginInterceptor;
import com.example.bookshop.interceptor.ReaderLoginInterceptor;

import lombok.RequiredArgsConstructor;

/**
 * 注册两个登录拦截器。
 * 注意：/admin/login 与 /admin/register 必须排除，否则管理员无法登录。
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final ReaderLoginInterceptor readerLoginInterceptor;
    private final AdminLoginInterceptor adminLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(readerLoginInterceptor)
                .addPathPatterns("/profile", "/books/**", "/cart/**", "/orders/**",
                        "/checkout", "/api/cart/**");

        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login", "/admin/register");
    }
}
