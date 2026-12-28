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
 * 注册：POST /api/register  body {"username":"...","password":"...","nickname":"..."}
 * 注册成功直接写入 Session，等价于登录。
 */
@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, Object> body = Json.readBody(req);
        String username = Json.str(body, "username");
        String password = Json.str(body, "password");
        String nickname = Json.str(body, "nickname");

        if (username.length() < 3 || username.length() > 20) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "账号长度需在 3–20 个字符之间");
            return;
        }
        if (password.length() < 6) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "密码至少 6 位");
            return;
        }
        if (nickname.isEmpty()) {
            nickname = username;
        }
        if (nickname.length() > 20) {
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "昵称不能超过 20 个字符");
            return;
        }
        if (userDao.exists(username)) {
            Json.error(resp, HttpServletResponse.SC_CONFLICT, "该账号已被注册");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname(nickname);
        user.setRole("user");

        int id = userDao.insert(user);
        if (id <= 0) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "注册失败，请稍后再试");
            return;
        }
        user.setId(id);
        req.getSession().setAttribute("loginUser", user);

        java.util.Map<String, Object> created = new java.util.LinkedHashMap<>();
        created.put("code", HttpServletResponse.SC_CREATED);
        created.put("data", user);
        Json.write(resp, HttpServletResponse.SC_CREATED, created);
    }
}
