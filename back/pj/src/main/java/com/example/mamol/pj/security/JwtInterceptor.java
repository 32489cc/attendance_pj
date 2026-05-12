package com.example.mamol.pj.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil; // JWT 工具

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            sendUnauthorized(response);
            return false;
        }

        Claims claims = jwtUtil.validate(header.substring(7)); // 去掉 "Bearer "
        if (claims == null) {
            sendUnauthorized(response);
            return false;
        }

        // 将用户信息写入请求属性，供 Controller 取用
        request.setAttribute("userId", claims.get("id", Long.class));
        request.setAttribute("username", claims.getSubject());
        request.setAttribute("role", claims.get("role", String.class));
        request.setAttribute("company", claims.get("company", String.class));
        return true;
    }

    // 返回 401 JSON 响应
    private void sendUnauthorized(HttpServletResponse response) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"message\":\"未认证，请先登录\",\"code\":401}");
    }
}
