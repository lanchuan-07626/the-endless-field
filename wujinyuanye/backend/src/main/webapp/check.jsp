<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>无尽原野 · 后端自检页</title>
  <style>
    body { margin: 0; padding: 48px 24px; font-family: "PingFang SC", "Microsoft YaHei", system-ui, sans-serif; background: #0f1512; color: #e8f0ea; }
    main { max-width: 760px; margin: 0 auto; }
    h1 { font-size: 24px; font-weight: 500; letter-spacing: .08em; }
    p { color: #9fb3a7; font-size: 14px; line-height: 1.9; }
    a { color: #9ad6b8; }
    code { background: rgba(255,255,255,.07); padding: 2px 6px; border-radius: 4px; }
  </style>
</head>
<body>
<main>
  <h1>无尽原野 · 后端已启动</h1>
  <p>当前为最小链路自检页，前端构建产物接入后会替换本页。</p>
  <p>站点接口：<a href="${pageContext.request.contextPath}/api/spots">/wujinyuanye/api/spots</a></p>
  <p>单项接口：<code>/wujinyuanye/api/spots?id=1</code></p>
</main>
</body>
</html>
