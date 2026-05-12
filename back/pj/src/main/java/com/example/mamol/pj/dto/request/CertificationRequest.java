package com.example.mamol.pj.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CertificationRequest {
    private String name;           // 证书名称
    private String issuer;         // 颁发机构
    private LocalDate issueDate;   // 颁发日期
    private LocalDate expireDate;  // 到期日期（null 表示永久有效）
}
