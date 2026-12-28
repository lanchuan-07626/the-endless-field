package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.Footprint;
import com.wujinyuanye.bean.User;
import com.wujinyuanye.dao.FootprintDao;
import com.wujinyuanye.dao.SpotDao;
import com.wujinyuanye.service.StatsService;
import com.wujinyuanye.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 足迹接口（要求登录）：
 *   GET  /api/footprints       我的足迹列表
 *   POST /api/footprints       标记已抵达，body {"spotId":1,"duration":30}
 * 标记成功后直接返回最新统计，前端一次请求即可刷新数字。
 */
@WebServlet("/api/footprints")
public class FootprintServlet extends HttpServlet {

    private final FootprintDao footprintDao = new FootprintDao();
    private final SpotDao spotDao = new SpotDao();
    private final StatsService statsService = new StatsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            List<Footprint> list = footprintDao.findByUser(user.getId());
            Json.ok(resp, list);
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            Map<String, Object> body = Json.readBody(req);
            int spotId = intOf(body.get("spotId"));
            if (spotId <= 0) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "缺少站点 spotId");
                return;
            }
            if (spotDao.findById(spotId) == null) {
                Json.error(resp, HttpServletResponse.SC_NOT_FOUND, "站点不存在");
                return;
            }
            int duration = Math.max(0, intOf(body.get("duration")));
            footprintDao.mark(user.getId(), spotId, duration);
            Json.ok(resp, statsService.build(user.getId()));
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        String origin = req.getHeader("Origin");
        if (origin != null) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.setHeader("Access-Control-Allow-Credentials", "true");
            resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    private int intOf(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
