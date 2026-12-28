<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.wujinyuanye.bean.Spot" %>
<%@ page import="com.wujinyuanye.bean.User" %>
<%!
    /** 输出前做基础转义，避免站点文案里的特殊字符破坏页面结构。 */
    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    String ctx = request.getContextPath();
    List<Spot> spots = (List<Spot>) request.getAttribute("spots");
    User admin = (User) session.getAttribute("loginUser");
    String msg = request.getParameter("msg");
    String hint = "";
    if ("created".equals(msg)) {
        hint = "站点已新增";
    } else if ("updated".equals(msg)) {
        hint = "站点已保存";
    } else if ("deleted".equals(msg)) {
        hint = "站点已删除";
    } else if ("notfound".equals(msg)) {
        hint = "站点不存在或已被删除";
    } else if ("error".equals(msg)) {
        hint = "操作失败，请重试";
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>站点管理 · 无尽原野</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; min-height: 100vh; padding: 40px 6% 64px; font-family: "Noto Sans SC", "Microsoft YaHei", sans-serif; color: #294634; background: linear-gradient(180deg, #f7f9f1, #e9efe0); }
        a { color: #294634; }
        .admin-header { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; flex-wrap: wrap; margin-bottom: 26px; }
        .admin-eyebrow { font: 600 9px "Montserrat", sans-serif; letter-spacing: .22em; color: #738074; }
        h1 { margin: 12px 0 8px; font: 400 30px "Noto Serif SC", "Songti SC", serif; letter-spacing: .12em; }
        .admin-sub { margin: 0; font-size: 12px; letter-spacing: .1em; color: #697d6b; }
        .admin-actions { display: flex; align-items: center; gap: 14px; font-size: 12px; letter-spacing: .08em; }
        .btn { display: inline-flex; align-items: center; justify-content: center; height: 40px; padding: 0 20px; border: 1px solid rgba(41, 70, 52, .28); border-radius: 2px; background: transparent; color: #294634; font-size: 12px; letter-spacing: .1em; text-decoration: none; cursor: pointer; }
        .btn-main { border-color: #294634; background: #294634; color: #f3f7e8; }
        .btn-danger { border-color: rgba(155, 74, 51, .45); color: #9b4a33; }
        .hint { margin: 0 0 18px; padding: 12px 18px; border-radius: 10px; border: 1px solid rgba(255, 255, 255, .7); background: rgba(231, 237, 218, .8); font-size: 12px; letter-spacing: .08em; }
        .table-wrap { overflow-x: auto; border: 1px solid rgba(255, 255, 255, .7); border-radius: 16px; background: rgba(255, 255, 255, .62); box-shadow: 0 14px 40px rgba(30, 52, 36, .08); }
        table { width: 100%; border-collapse: collapse; font-size: 12px; }
        th, td { padding: 14px 16px; text-align: left; border-bottom: 1px solid rgba(41, 70, 52, .1); vertical-align: top; }
        th { font: 600 10px "Montserrat", sans-serif; letter-spacing: .14em; color: #738074; background: rgba(240, 245, 232, .8); white-space: nowrap; }
        tbody tr:last-child td { border-bottom: 0; }
        td.name { font-family: "Noto Serif SC", serif; letter-spacing: .08em; white-space: nowrap; }
        td.path { font-size: 11px; color: #697d6b; word-break: break-all; max-width: 160px; }
        .row-actions { display: flex; gap: 10px; white-space: nowrap; }
        .row-actions form { margin: 0; }
        .row-actions .btn { height: 32px; padding: 0 14px; font-size: 11px; }
        .empty { padding: 50px 20px; text-align: center; font-size: 12px; letter-spacing: .1em; color: #697d6b; }
    </style>
</head>
<body>
<header class="admin-header">
    <div>
        <span class="admin-eyebrow">SITE ADMINISTRATION</span>
        <h1>站点管理</h1>
        <p class="admin-sub">当前管理员：<%= esc(admin == null ? "" : admin.getNickname()) %>　·　共 <%= spots == null ? 0 : spots.size() %> 处站点</p>
    </div>
    <div class="admin-actions">
        <a class="btn" href="<%= ctx %>/">返回原野</a>
        <a class="btn btn-main" href="<%= ctx %>/admin/spots?action=add">新增站点</a>
    </div>
</header>

<% if (!hint.isEmpty()) { %>
<p class="hint"><%= hint %></p>
<% } %>

<div class="table-wrap">
    <% if (spots == null || spots.isEmpty()) { %>
    <p class="empty">还没有站点，先新增一处吧。</p>
    <% } else { %>
    <table>
        <thead>
        <tr>
            <th>排序</th>
            <th>站点名称</th>
            <th>副标题</th>
            <th>标签</th>
            <th>素描路径</th>
            <th>背景路径</th>
            <th>音频路径</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <% for (Spot spot : spots) { %>
        <tr>
            <td><%= spot.getSortOrder() %></td>
            <td class="name"><%= esc(spot.getName()) %></td>
            <td><%= esc(spot.getSubtitle()) %></td>
            <td><%= esc(spot.getTags()) %></td>
            <td class="path"><%= esc(spot.getSketchPath()) %></td>
            <td class="path"><%= esc(spot.getBgPath()) %></td>
            <td class="path"><%= esc(spot.getAudioPath()) %></td>
            <td>
                <div class="row-actions">
                    <a class="btn" href="<%= ctx %>/admin/spots?action=edit&amp;id=<%= spot.getId() %>">编辑</a>
                    <form method="post" action="<%= ctx %>/admin/spots" onsubmit="return confirm('删除后该站点的手账与足迹也会一并删除，确定吗？');">
                        <input type="hidden" name="action" value="delete"/>
                        <input type="hidden" name="id" value="<%= spot.getId() %>"/>
                        <button class="btn btn-danger" type="submit">删除</button>
                    </form>
                </div>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
</body>
</html>
