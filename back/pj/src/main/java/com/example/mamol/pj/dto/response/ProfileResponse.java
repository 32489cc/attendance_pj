package com.example.mamol.pj.dto.response;

import com.example.mamol.pj.entity.EmployeeCertification;
import com.example.mamol.pj.entity.EmployeeProject;
import com.example.mamol.pj.entity.EmployeeSkill;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ProfileResponse {
    // 来自 user 表
    private Long id;           // 用户主键
    private String name;       // 姓名
    private String department; // 部门
    private String position;   // 职位
    private String email;      // 邮箱
    private String company;    // 所属公司

    // 来自 employee_profile 表（未填写时为 null）
    private LocalDate birthday;   // 生日
    private LocalDate joinDate;   // 入职日期
    private String nationality;   // 国籍
    private String gender;        // 性别
    private String bio;           // 个人简介

    // 关联列表
    private List<EmployeeSkill> skills;                    // 技能列表
    private List<EmployeeProject> projects;                // 项目经历列表
    private List<EmployeeCertification> certifications;   // 证书列表
}
