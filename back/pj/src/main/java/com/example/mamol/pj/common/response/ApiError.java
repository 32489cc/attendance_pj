package com.example.mamol.pj.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiError {
    private String message; // 错误描述
    private int code;       // HTTP 状态码
}
