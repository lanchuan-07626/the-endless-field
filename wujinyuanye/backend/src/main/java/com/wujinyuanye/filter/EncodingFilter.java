package com.wujinyuanye.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;

/**
 * 统一 UTF-8 编码，避免中文请求参数与响应乱码。
 * 在 WEB-INF/web.xml 中映射到 /*。
 */
public class EncodingFilter implements Filter {

    private static final String UTF8 = "UTF-8";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(UTF8);
        response.setCharacterEncoding(UTF8);
        chain.doFilter(request, response);
    }
}
