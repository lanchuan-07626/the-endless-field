<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.wujinyuanye.bean.Spot" %>
<%!
    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    String ctx = request.getContextPath();
    Spot spot = (Spot) request.getAttribute("spot");
    boolean editing = spot != null && spot.getId() > 0;
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title><%= editing ? "编辑站点" : "新增站点" %> · 无尽原野</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; min-height: 100vh; padding: 40px 6% 64px; font-family: "Noto Sans SC", "Microsoft YaHei", sans-serif; color: #294634; background: linear-gradient(180deg, #f7f9f1, #e9efe0); }
        a { color: #294634; }
        .admin-header { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; flex-wrap: wrap; margin-bottom: 26px; }
        .admin-eyebrow { font: 600 9px "Montserrat", sans-serif; letter-spacing: .22em; color: #738074; }
        h1 { margin: 12px 0 8px; font: 400 30px "Noto Serif SC", "Songti SC", serif; letter-spacing: .12em; }
        .admin-sub { margin: 0; font-size: 12px; letter-spacing: .1em; color: #697d6b; }
        .btn { display: inline-flex; align-items: center; justify-content: center; height: 40px; padding: 0 20px; border: 1px solid rgba(41, 70, 52, .28); border-radius: 2px; background: transparent; color: #294634; font-size: 12px; letter-spacing: .1em; text-decoration: none; cursor: pointer; }
        .btn-main { border-color: #294634; background: #294634; color: #f3f7e8; }
        form.card { display: grid; gap: 18px; max-width: 760px; padding: 30px 32px; border: 1px solid rgba(255, 255, 255, .7); border-radius: 18px; background: rgba(255, 255, 255, .66); box-shadow: 0 14px 40px rgba(30, 52, 36, .08); }
        .field { display: flex; flex-direction: column; gap: 8px; }
        .field label { font-size: 12px; letter-spacing: .1em; }
        .field label span { margin-left: 8px; font: 8px "Montserrat", sans-serif; letter-spacing: .16em; color: #738074; }
        .field input, .field textarea { width: 100%; padding: 12px 14px; border: 1px solid rgba(41, 70, 52, .22); border-radius: 4px; background: rgba(255, 255, 255, .8); color: #294634; font-family: inherit; font-size: 13px; }
        .field textarea { min-height: 110px; resize: vertical; line-height: 1.9; }
        .field input:focus, .field textarea:focus { outline: 1px solid rgba(41, 70, 52, .45); background: #fff; }
        .error { margin: 0 0 18px; padding: 12px 18px; border-radius: 10px; background: #f8e6df; border: 1px solid rgba(155, 74, 51, .3); color: #9b4a33; font-size: 12px; letter-spacing: .08em; }
        .actions { display: flex; gap: 14px; margin-top: 4px; }
    </style>
</head>
<body>
<header class="admin-header">
    <div>
        <span class="admin-eyebrow">SITE ADMINISTRATION</span>
        <h1><%= editing ? "编辑站点" : "新增站点" %></h1>
        <p class="admin-sub">站点文案与图片路径会直接用于前台详情页。</p>
    </div>
    <a class="btn" href="<%= ctx %>/admin/spots">返回列表</a>
</header>

<% if (error != null) { %>
<p class="error"><%= esc(error) %></p>
<% } %>

<form class="card" method="post" action="<%= ctx %>/admin/spots">
    <input type="hidden" name="action" value="save"/>
    <input type="hidden" name="id" value="<%= editing ? spot.getId() : 0 %>"/>

    <div class="field">
        <label for="name">站点名称 <span>NAME</span></label>
        <input id="name" name="name" type="text" maxlength="50" required value="<%= editing ? esc(spot.getName()) : "" %>" placeholder="房屋 / 柏树 / 草坪"/>
    </div>
    <div class="field">
        <label for="subtitle">副标题 <span>SUBTITLE</span></label>
        <input id="subtitle" name="subtitle" type="text" maxlength="80" value="<%= editing ? esc(spot.getSubtitle()) : "" %>" placeholder="THE CABIN"/>
    </div>
    <div class="field">
        <label for="description">描述 <span>DESCRIPTION</span></label>
        <textarea id="description" name="description" maxlength="500" placeholder="树影落在旧木门上……"><%= editing ? esc(spot.getDescription()) : "" %></textarea>
    </div>
    <div class="field">
        <label for="tags">标签 <span>TAGS</span></label>
        <input id="tags" name="tags" type="text" maxlength="200" value="<%= editing ? esc(spot.getTags()) : "" %>" placeholder="原野风光,建筑"/>
    </div>
    <div class="field">
        <label for="sketchPath">素描路径 <span>SKETCH</span></label>
        <input id="sketchPath" name="sketchPath" type="text" value="<%= editing ? esc(spot.getSketchPath()) : "images/sketch-house.png" %>"/>
    </div>
    <div class="field">
        <label for="bgPath">背景路径 <span>BACKGROUND</span></label>
        <input id="bgPath" name="bgPath" type="text" value="<%= editing ? esc(spot.getBgPath()) : "images/meadow.jpg" %>"/>
    </div>
    <div class="field">
        <label for="audioPath">音频路径 <span>AUDIO</span></label>
        <input id="audioPath" name="audioPath" type="text" value="<%= editing ? esc(spot.getAudioPath()) : "audio/field-ambient.mp3" %>"/>
    </div>
    <div class="field">
        <label for="sortOrder">排序 <span>SORT</span></label>
        <input id="sortOrder" name="sortOrder" type="number" min="0" value="<%= editing ? spot.getSortOrder() : 0 %>"/>
    </div>
    <div class="actions">
        <button class="btn btn-main" type="submit">保存站点</button>
        <a class="btn" href="<%= ctx %>/admin/spots">取消</a>
    </div>
</form>
</body>
</html>
