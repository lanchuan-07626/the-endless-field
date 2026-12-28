package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 当前登录用户：GET /api/me，前端刷新页面后据此恢复登录状态。
 */
@WebServlet("/api/me")
public class MeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        Json.ok(resp, user);
    }
}
