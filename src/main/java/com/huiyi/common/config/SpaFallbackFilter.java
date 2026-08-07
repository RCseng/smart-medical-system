package com.huiyi.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * SPA fallback 过滤器
 * 当浏览器直接访问 SPA 路由（如 /patient、/doctor）时，
 * 若 Spring Controller 没有对应的 GET 方法会返回 405，
 * 本过滤器拦截浏览器 HTML 请求并转发到 index.html，由 Vue Router 接管。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SpaFallbackFilter extends OncePerRequestFilter {

    private static final String[] API_PREFIXES = {
            "/captcha", "/upload/", "/doc.html", "/v3/", "/swagger",
            "/webjars/", "/error", "/favicon.ico"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();
        String accept = request.getHeader("Accept");

        // 静态资源直接放行
        if (path.startsWith("/assets/") || path.equals("/index.html")) {
            filterChain.doFilter(request, response);
            return;
        }

        // API / Swagger / 验证码 路径放行
        for (String prefix : API_PREFIXES) {
            if (path.startsWith(prefix)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        // GET 请求 + 浏览器 Accept（text/html）→ SPA 路由，转发到 index.html
        if ("GET".equalsIgnoreCase(method)
                && accept != null && accept.contains("text/html")) {
            request.getRequestDispatcher("/index.html").forward(request, response);
            return;
        }

        // 其他所有请求（POST/PUT/DELETE 的 API 调用）正常放行
        filterChain.doFilter(request, response);
    }
}
