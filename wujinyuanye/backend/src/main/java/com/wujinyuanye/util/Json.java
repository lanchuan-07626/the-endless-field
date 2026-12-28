package com.wujinyuanye.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 极简 JSON 读写工具：Servlet 统一出参与入参格式。
 */
public final class Json {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {
    }.getType();

    private Json() {
    }

    /** 读取请求体中的 JSON 对象，空体返回空 Map。 */
    public static Map<String, Object> readBody(HttpServletRequest req) throws IOException {
        String body = req.getReader().lines().collect(Collectors.joining("\n")).trim();
        if (body.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Object> map = GSON.fromJson(body, MAP_TYPE);
        return map == null ? new HashMap<>() : map;
    }

    /** 取字符串字段，null 转为空串并去除首尾空格。 */
    public static String str(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : value.toString().trim();
    }

    public static void write(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(GSON.toJson(body));
    }

    public static void ok(HttpServletResponse resp, Object data) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 200);
        body.put("data", data);
        write(resp, HttpServletResponse.SC_OK, body);
    }

    public static void error(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", status);
        body.put("message", message);
        write(resp, status, body);
    }

    public static String toJson(Object data) {
        return GSON.toJson(data);
    }
}
