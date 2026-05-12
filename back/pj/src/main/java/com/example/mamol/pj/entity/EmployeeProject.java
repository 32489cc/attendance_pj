package com.example.mamol.pj.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeProject {
    private Long id;              // 主键
    private Long userId;          // 关联 user.id
    private String name;          // 项目名称
    private String role;          // 担任角色
    private LocalDate startDate;  // 开始日期
    private LocalDate endDate;    // 结束日期（null 表示进行中）
    private String description;   // 项目描述
}
