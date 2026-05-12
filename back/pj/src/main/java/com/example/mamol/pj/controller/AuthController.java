package com.example.mamol.pj.controller;

import com.example.mamol.pj.dto.request.LoginRequest;
import com.example.mamol.pj.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService; // 认证业务逻辑

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 员工登录
    @PostMapping("/employee/login")
    public ResponseEntity<?> employeeLogin(@RequestBody LoginRequest req) {
        return authService.employeeLogin(req.getUsername(), req.getPassword());
    }

    // 管理员登录
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest req) {
        return authService.adminLogin(req.getUsername(), req.getPassword());
    }

    // 退出登录（无状态 JWT，客户端清除 token 即可）
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok().build();
    }

    // 获取当前登录用户信息
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        String username = (String) request.getAttribute("username"); // 由 JwtInterceptor 注入
        return authService.getMe(username);
    }
}
