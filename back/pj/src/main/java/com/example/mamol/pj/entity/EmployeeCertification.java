package com.example.mamol.pj.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeCertification {
    private Long id;               // 主键
    private Long userId;           // 关联 user.id
    private String name;           // 证书名称
    private String issuer;         // 颁发机构
    private LocalDate issueDate;   // 颁发日期
    private LocalDate expireDate;  // 到期日期（null 表示永久有效）
}
