package com.example.mamol.pj.entity;

import lombok.Data;

@Data
public class EmployeeSkill {
    private Long id;         // 主键
    private Long userId;     // 关联 user.id
    private String skillName; // 技能名称
    private String level;    // 熟练度：beginner / intermediate / advanced / expert
}
