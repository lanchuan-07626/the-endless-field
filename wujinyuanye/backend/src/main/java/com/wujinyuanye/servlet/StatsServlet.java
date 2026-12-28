package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.service.StatsService;
import com.wujinyuanye.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 个人统计：GET /api/stats，返回已抵达站点数、手账数、停留时长与足迹明细。
 */
@WebServlet("/api/stats")
public class StatsServlet extends HttpServlet {

    private final StatsService statsService = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            Json.ok(resp, statsService.build(user.getId()));
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
