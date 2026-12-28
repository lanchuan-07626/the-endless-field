<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    Object nickname = request.getAttribute("nickname");
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>无权访问 · 无尽原野</title>
    <style>
        body { margin: 0; min-height: 100vh; display: grid; place-items: center; font-family: "Noto Sans SC", "Microsoft YaHei", sans-serif; color: #294634; background: linear-gradient(180deg, #f7f9f1, #e9efe0); }
        .card { max-width: 460px; padding: 44px 40px; border: 1px solid rgba(255, 255, 255, .75); border-radius: 20px; background: rgba(255, 255, 255, .7); box-shadow: 0 18px 60px rgba(30, 52, 36, .1); text-align: center; }
        h1 { margin: 0 0 14px; font: 400 24px "Noto Serif SC", serif; letter-spacing: .12em; }
        p { margin: 0 0 26px; font-size: 13px; line-height: 2; letter-spacing: .08em; color: #697d6b; }
        a { display: inline-flex; align-items: center; justify-content: center; height: 42px; padding: 0 24px; border: 1px solid #294634; border-radius: 2px; background: #294634; color: #f3f7e8; font-size: 12px; letter-spacing: .1em; text-decoration: none; }
    </style>
</head>
<body>
<div class="card">
    <h1>这里只有管理员能进</h1>
    <p>
        <%= nickname == null ? "当前账号" : nickname %> 是普通漫游者，站点管理页需要管理员角色。<br/>
        回原野继续走吧，风还在等你。
    </p>
    <a href="<%= ctx %>/">返回原野</a>
</div>
</body>
</html>
