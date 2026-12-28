package com.wujinyuanye.filter;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.util.Json;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * 登录校验：/api/* 与 /admin/* 默认需要登录，白名单接口放行。
 * 未登录访问 API 返回 401 JSON，访问后台页面跳回入口页。
 */
public class AuthFilter implements Filter {

    private static final Set<String> WHITELIST = Set.of(
            "/api/login", "/api/register", "/api/logout", "/api/me", "/api/spots");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (WHITELIST.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user != null) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/api/")) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
        } else {
            resp.sendRedirect(req.getContextPath() + "/");
        }
    }
}
