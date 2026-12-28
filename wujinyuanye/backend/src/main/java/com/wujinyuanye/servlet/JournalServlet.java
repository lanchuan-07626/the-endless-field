package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.Journal;
import com.wujinyuanye.bean.User;
import com.wujinyuanye.dao.JournalDao;
import com.wujinyuanye.util.Json;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 原野手账接口（全部要求登录，见 AuthFilter）：
 *   GET    /api/journals?spotId=&mood=   当前用户的手账列表
 *   GET    /api/journals?id=1            单篇手账
 *   POST   /api/journals                 新增
 *   PUT    /api/journals                 更新（body 需带 id）
 *   DELETE /api/journals?id=1            删除
 * 所有写操作都以 Session 中的 userId 为准，只能操作自己的手账。
 */
@WebServlet("/api/journals")
public class JournalServlet extends HttpServlet {

    private static final Set<String> MOODS = Set.of("轻", "静", "亮", "野");

    private final JournalDao journalDao = new JournalDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            String idParam = req.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                Journal journal = journalDao.findById(Integer.parseInt(idParam));
                if (journal == null || journal.getUserId() != user.getId()) {
                    Json.error(resp, HttpServletResponse.SC_NOT_FOUND, "手账不存在");
                    return;
                }
                Json.ok(resp, journal);
                return;
            }
            Integer spotId = intOrNull(req.getParameter("spotId"));
            String mood = req.getParameter("mood");
            List<Journal> list = journalDao.search(user.getId(), spotId, mood);
            Json.ok(resp, list);
        } catch (NumberFormatException e) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "参数必须是数字");
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            Map<String, Object> body = Json.readBody(req);
            Journal journal = new Journal();
            journal.setUserId(user.getId());
            String error = fill(journal, body);
            if (error != null) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, error);
                return;
            }
            int id = journalDao.insert(journal);
            if (id <= 0) {
                Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "保存手账失败");
                return;
            }
            Json.ok(resp, journalDao.findById(id));
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            Map<String, Object> body = Json.readBody(req);
            int id = intOf(body.get("id"));
            if (id <= 0) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "缺少手账 id");
                return;
            }
            Journal existing = journalDao.findById(id);
            if (existing == null || existing.getUserId() != user.getId()) {
                Json.error(resp, HttpServletResponse.SC_NOT_FOUND, "手账不存在");
                return;
            }
            Journal journal = new Journal();
            journal.setId(id);
            journal.setUserId(user.getId());
            String error = fill(journal, body);
            if (error != null) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, error);
                return;
            }
            journalDao.update(journal, user.getId());
            Json.ok(resp, journalDao.findById(id));
        } catch (RuntimeException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int rows = journalDao.delete(id, user.getId());
            if (rows == 0) {
                Json.error(resp, HttpServletResponse.SC_NOT_FOUND, "手账不存在或不属于你");
                return;
            }
            Json.ok(resp, "已删除");
        } catch (NumberFormatException e) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "id 参数必须是数字");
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
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    /** 把请求体字段写进 Journal，返回校验错误信息；校验通过返回 null。 */
    private String fill(Journal journal, Map<String, Object> body) {
        String title = Json.str(body, "title");
        String content = Json.str(body, "content");
        String mood = Json.str(body, "mood");
        String imagePath = Json.str(body, "imagePath");
        int spotId = intOf(body.get("spotId"));

        if (title.isEmpty()) {
            return "请填写手账标题";
        }
        if (title.length() > 100) {
            return "标题不能超过 100 个字";
        }
        if (content.isEmpty()) {
            return "请写一点原野里的内容";
        }
        if (spotId <= 0) {
            return "请选择一处站点";
        }
        if (!imagePath.isEmpty() && !isSafeImagePath(imagePath)) {
            return "配图地址不合法";
        }

        journal.setTitle(title);
        journal.setContent(content);
        journal.setSpotId(spotId);
        journal.setMood(MOODS.contains(mood) ? mood : "静");
        journal.setDuration(Math.max(0, intOf(body.get("duration"))));
        journal.setImagePath(imagePath);
        return null;
    }

    /** 只接受上传接口返回的 uploads/xxx 形式，避免把任意地址写进库里 */
    private boolean isSafeImagePath(String path) {
        if (!path.startsWith("uploads/") || path.length() > 200 || path.contains("..")) {
            return false;
        }
        return path.substring(path.lastIndexOf('.') + 1).matches("(?i)jpe?g|png|gif|webp");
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

    private Integer intOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Integer.parseInt(value.trim());
    }
}
