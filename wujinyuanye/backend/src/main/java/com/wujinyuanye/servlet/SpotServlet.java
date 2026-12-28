package com.wujinyuanye.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wujinyuanye.bean.Spot;
import com.wujinyuanye.dao.SpotDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 站点接口：GET /api/spots        返回全部站点
 *          GET /api/spots?id=1    返回单个站点
 */
@WebServlet("/api/spots")
public class SpotServlet extends HttpServlet {

    private final SpotDao spotDao = new SpotDao();
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        allowCrossOrigin(req, resp);

        try {
            String idParam = req.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                Spot spot = spotDao.findById(Integer.parseInt(idParam));
                if (spot == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    write(resp, 404, "站点不存在");
                    return;
                }
                resp.getWriter().write(gson.toJson(spot));
                return;
            }

            List<Spot> spots = spotDao.findAll();
            resp.getWriter().write(gson.toJson(spots));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            write(resp, 400, "id 参数必须是数字");
        } catch (RuntimeException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            write(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        allowCrossOrigin(req, resp);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    /** 开发阶段前端跑在 8443，需要跨域；生产同源部署时该响应头无副作用。 */
    private void allowCrossOrigin(HttpServletRequest req, HttpServletResponse resp) {
        String origin = req.getHeader("Origin");
        if (origin != null) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.setHeader("Access-Control-Allow-Credentials", "true");
            resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        }
    }

    private void write(HttpServletResponse resp, int code, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("message", message);
        resp.getWriter().write(gson.toJson(body));
    }
}
