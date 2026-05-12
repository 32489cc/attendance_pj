package com.example.mamol.pj.dto.request;

import lombok.Data;

@Data
public class LoginRequest {
    private String username; // 登录账号
    private String password; // 登录密码
}
