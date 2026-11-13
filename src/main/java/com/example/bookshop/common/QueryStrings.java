package com.example.bookshop.common;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.util.StringUtils;

/**
 * 拼接分页基础 URL：把筛选条件拼进 query，页码由模板追加。
 *
 * <p>Thymeleaf 的 {@code @{${base}(...)} } 无法把动态路径与参数组合，
 * 所以这里先在服务端拼好，模板只负责追加 {@code page=N}。</p>
 */
public final class QueryStrings {

    private QueryStrings() {
    }

    /**
     * @param path    站内路径，如 {@code /admin/books}
     * @param keyword 关键字，可为空
     * @param status  状态筛选，可为 null
     * @return 例如 {@code /admin/books?keyword=Java&status=1}
     */
    public static String pagerBase(String path, String keyword, Integer status) {
        StringBuilder sb = new StringBuilder(path);
        char sep = '?';
        if (StringUtils.hasText(keyword)) {
            sb.append(sep).append("keyword=")
              .append(URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8));
            sep = '&';
        }
        if (status != null) {
            sb.append(sep).append("status=").append(status);
        }
        return sb.toString();
    }
}
