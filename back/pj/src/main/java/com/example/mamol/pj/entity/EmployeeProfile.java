package com.example.mamol.pj.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeProfile {
    private Long userId;       // 关联 user.id（主键）
    private LocalDate birthday;   // 生日
    private LocalDate joinDate;   // 入职日期
    private String nationality;   // 国籍
    private String gender;        // 性别：male / female / other
    private String bio;           // 个人简介
}
