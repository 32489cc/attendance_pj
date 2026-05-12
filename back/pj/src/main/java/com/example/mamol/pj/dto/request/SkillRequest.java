package com.example.mamol.pj.dto.request;

import lombok.Data;

@Data
public class SkillRequest {
    private String skillName; // 技能名称
    private String level;     // 熟练度：beginner / intermediate / advanced / expert
}
