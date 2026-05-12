package com.example.mamol.pj.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // null 字段不序列化（admin 无 department/position）
public class UserInfo {
    private Long id;           // 用户 ID
    private String name;       // 姓名
    private String department; // 部门
    private String position;   // 职位
    private String role;       // 角色
    private String company;    // 所属公司
}
