package com.example.bookshop.interceptor;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.bookshop.common.Result;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.common.SessionKeys;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * 读者登录校验：未登录访问受保护资源时，
 * 页面请求 302 跳转登录页并带上回跳地址，JSON 接口返回 401。
 */
@Component
@RequiredArgsConstructor
public class ReaderLoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.READER) != null) {
            return true;
        }
        if (isApiRequest(request)) {
            writeUnauthorized(response);
            return false;
        }
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            target = target + "?" + query;
        }
        response.sendRedirect("/login?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
        return false;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        return uri.startsWith("/api/")
                || "XMLHttpRequest".equals(request.getHeader("X-Requested-With"))
                || (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE));
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(ResultCode.UNAUTHORIZED.getHttpStatus());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.fail(ResultCode.UNAUTHORIZED));
    }
}
