package com.example.mamol.pj.service;

import org.springframework.http.ResponseEntity;

public interface AuthService {

    // 员工登录：验证账号密码和角色，返回 token 和用户信息
    ResponseEntity<?> employeeLogin(String username, String password);

    // 管理员登录：验证账号密码和角色，返回 token 和用户信息
    ResponseEntity<?> adminLogin(String username, String password);

    // 根据用户名查询当前用户信息
    ResponseEntity<?> getMe(String username);
}
