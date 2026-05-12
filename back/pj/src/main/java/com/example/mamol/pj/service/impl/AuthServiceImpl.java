package com.example.mamol.pj.service.impl;

import com.example.mamol.pj.common.response.ApiError;
import com.example.mamol.pj.dto.response.LoginResponse;
import com.example.mamol.pj.dto.response.UserInfo;
import com.example.mamol.pj.entity.User;
import com.example.mamol.pj.mapper.UserMapper;
import com.example.mamol.pj.security.JwtUtil;
import com.example.mamol.pj.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;         // 用户数据查询
    private final JwtUtil jwtUtil;               // Token 生成
    private final BCryptPasswordEncoder encoder; // 密码校验

    public AuthServiceImpl(UserMapper userMapper,
                           JwtUtil jwtUtil,
                           BCryptPasswordEncoder encoder) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    // 员工登录：验证账号密码和角色，返回 token 和用户信息
    @Override
    public ResponseEntity<?> employeeLogin(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(new ApiError("用户名或密码错误", 401));
        }
        if (!"employee".equals(user.getRole())) {
            return ResponseEntity.status(403).body(new ApiError("无员工权限", 403));
        }
        String token = jwtUtil.generate(user.getUsername(), user.getRole(), user.getId(), user.getCompany());
        UserInfo userInfo = new UserInfo(user.getId(), user.getName(),
                user.getDepartment(), user.getPosition(), user.getRole(), user.getCompany());
        return ResponseEntity.ok(new LoginResponse(token, userInfo));
    }

    // 管理员登录：验证账号密码和角色，返回 token 和用户信息
    @Override
    public ResponseEntity<?> adminLogin(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(new ApiError("用户名或密码错误", 401));
        }
        if (!"admin".equals(user.getRole())) {
            return ResponseEntity.status(403).body(new ApiError("无管理员权限", 403));
        }
        String token = jwtUtil.generate(user.getUsername(), user.getRole(), user.getId(), user.getCompany());
        UserInfo userInfo = new UserInfo(user.getId(), user.getName(), null, null, user.getRole(), user.getCompany());
        return ResponseEntity.ok(new LoginResponse(token, userInfo));
    }

    // 根据用户名查询当前用户信息
    @Override
    public ResponseEntity<?> getMe(String username) {
        User user = userMapper.findByUsername(username);
        UserInfo userInfo = new UserInfo(user.getId(), user.getName(),
                user.getDepartment(), user.getPosition(), user.getRole(), user.getCompany());
        return ResponseEntity.ok(userInfo);
    }
}
