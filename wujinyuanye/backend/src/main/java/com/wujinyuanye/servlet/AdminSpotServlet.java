package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.Spot;
import com.wujinyuanye.bean.User;
import com.wujinyuanye.dao.SpotDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * 站点管理（JSP 后台）：
 *   GET  /admin/spots               站点列表
 *   GET  /admin/spots?action=add    新增表单
 *   GET  /admin/spots?action=edit&id=1  编辑表单
 *   POST /admin/spots  action=save   保存（新增 / 更新）
 *   POST /admin/spots  action=delete 删除
 * 只有 role=admin 的用户可以使用，普通用户会被拦截到 denied.jsp。
 */
@WebServlet("/admin/spots")
public class AdminSpotServlet extends HttpServlet {

    private final SpotDao spotDao = new SpotDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAdmin(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("add".equals(action)) {
            forward(req, resp, "/admin/spot-form.jsp");
            return;
        }
        if ("edit".equals(action)) {
            Spot spot = find(req);
            if (spot == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/spots?msg=notfound");
                return;
            }
            req.setAttribute("spot", spot);
            forward(req, resp, "/admin/spot-form.jsp");
            return;
        }
        List<Spot> spots = spotDao.findAll();
        req.setAttribute("spots", spots);
        forward(req, resp, "/admin/spots.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAdmin(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            int id = parseInt(req.getParameter("id"));
            if (id > 0) {
                spotDao.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/spots?msg=deleted");
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin/spots?msg=error");
            }
            return;
        }

        String name = trim(req.getParameter("name"));
        if (name.isEmpty()) {
            req.setAttribute("error", "站点名称不能为空");
            forward(req, resp, "/admin/spot-form.jsp");
            return;
        }

        Spot spot = new Spot();
        spot.setId(parseInt(req.getParameter("id")));
        spot.setName(name);
        spot.setSubtitle(trim(req.getParameter("subtitle")));
        spot.setDescription(trim(req.getParameter("description")));
        spot.setTags(trim(req.getParameter("tags")));
        spot.setSketchPath(trim(req.getParameter("sketchPath")));
        spot.setBgPath(trim(req.getParameter("bgPath")));
        spot.setAudioPath(trim(req.getParameter("audioPath")));
        spot.setSortOrder(parseInt(req.getParameter("sortOrder")));

        if (spot.getId() > 0) {
            spotDao.update(spot);
            resp.sendRedirect(req.getContextPath() + "/admin/spots?msg=updated");
        } else {
            spotDao.insert(spot);
            resp.sendRedirect(req.getContextPath() + "/admin/spots?msg=created");
        }
    }

    /** 统一的前置校验：必须登录且角色为 admin，否则转发到拒绝页。 */
    private boolean ensureAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        if (!"admin".equals(user.getRole())) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("nickname", user.getNickname());
            forward(req, resp, "/admin/denied.jsp");
            return false;
        }
        return true;
    }

    private Spot find(HttpServletRequest req) {
        int id = parseInt(req.getParameter("id"));
        return id > 0 ? spotDao.findById(id) : null;
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher(path).forward(req, resp);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
