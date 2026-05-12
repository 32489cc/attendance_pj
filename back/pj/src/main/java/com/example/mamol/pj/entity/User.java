package com.example.mamol.pj.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;                  // 主键
    private String username;          // 登录账号
    private String password;          // bcrypt 密码
    private String name;              // 姓名
    private String department;        // 部门（管理员为 null）
    private String position;          // 职位（管理员为 null）
    private String email;             // 邮箱
    private String role;              // 角色：employee / admin
    private String company;           // 所属公司
    private LocalDateTime createdAt;  // 创建时间
}
