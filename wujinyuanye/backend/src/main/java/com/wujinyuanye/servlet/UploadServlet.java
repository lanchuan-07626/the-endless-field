package com.wujinyuanye.servlet;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.util.Json;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 手账配图上传接口（要求登录，见 AuthFilter）：
 *   POST /api/upload   multipart/form-data，字段名 file
 * 图片保存在 webapp/uploads/ 下，返回 { "path": "uploads/xxx.jpg" }。
 * 前端拿到相对路径后随手账一起提交，库里只存这个相对路径。
 */
@WebServlet("/api/upload")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class UploadServlet extends HttpServlet {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            Json.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }
        try {
            Part part = req.getPart("file");
            if (part == null || part.getSize() == 0) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "请选择要上传的图片");
                return;
            }
            String ext = resolveExtension(part.getSubmittedFileName(), part.getContentType());
            if (!ALLOWED_EXT.contains(ext)) {
                Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "只支持 jpg / png / gif / webp 图片");
                return;
            }
            String dir = getServletContext().getRealPath("/uploads");
            if (dir == null) {
                Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "上传目录不可用");
                return;
            }
            Path targetDir = Paths.get(dir);
            Files.createDirectories(targetDir);

            String fileName = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, targetDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("path", "uploads/" + fileName);
            Json.ok(resp, body);
        } catch (IllegalStateException e) {
            /* Part 超过 @MultipartConfig 限制时抛 IllegalStateException */
            Json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "图片不能超过 5MB");
        } catch (ServletException | IOException e) {
            Json.error(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "上传失败：" + e.getMessage());
        }
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    /** 优先用文件名后缀，没有后缀时按 Content-Type 推断。 */
    private String resolveExtension(String submittedName, String contentType) {
        if (submittedName != null) {
            int dot = submittedName.lastIndexOf('.');
            if (dot >= 0 && dot < submittedName.length() - 1) {
                return submittedName.substring(dot + 1).toLowerCase(Locale.ROOT);
            }
        }
        if (contentType == null) {
            return "";
        }
        switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/webp":
                return "webp";
            default:
                return "";
        }
    }
}
