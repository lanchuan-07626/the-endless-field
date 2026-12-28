package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.dao.UserDao;
import com.wujinyuanye.util.Json;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * 登录：POST /api/login  body {"username":"...","password":"..."}
 * 成功后把 User 放入 Session，key = loginUser。
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, Object> body = Json.readBody(req);
        String username = Json.str(body, "username");
        String password = Json.str(body, "password");

        if (username.isEmpty() || password.isEmpty()) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "账号和密码不能为空");
            return;
        }

        User user = userDao.findByUsername(username);
        if (user == null || !password.equals(user.getPassword())) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "账号或密码不正确");
            return;
        }

        req.getSession().setAttribute("loginUser", user);
        Json.ok(resp, user);
    }
}
