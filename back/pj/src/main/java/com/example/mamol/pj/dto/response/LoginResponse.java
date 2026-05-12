package com.example.mamol.pj.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;   // JWT Token
    private UserInfo user;  // 用户信息
}
