package com.example.mamol.pj.service;

import com.example.mamol.pj.dto.request.CertificationRequest;
import com.example.mamol.pj.dto.request.ProfileBasicRequest;
import com.example.mamol.pj.dto.request.ProjectRequest;
import com.example.mamol.pj.dto.request.SkillRequest;
import com.example.mamol.pj.dto.response.ProfileResponse;
import com.example.mamol.pj.entity.EmployeeCertification;
import com.example.mamol.pj.entity.EmployeeProject;
import com.example.mamol.pj.entity.EmployeeSkill;

public interface EmployeeProfileService {

    // 获取当前用户完整 profile
    ProfileResponse getProfile(Long userId);

    // 更新基本信息（birthday, joinDate, nationality, gender, bio）
    void updateBasic(Long userId, ProfileBasicRequest req);

    // 添加技能并返回含 id 的技能对象
    EmployeeSkill addSkill(Long userId, SkillRequest req);

    // 删除技能（不存在或不属于该用户时抛出 404）
    void deleteSkill(Long userId, Long skillId);

    // 添加项目经历并返回含 id 的项目对象
    EmployeeProject addProject(Long userId, ProjectRequest req);

    // 删除项目经历（不存在或不属于该用户时抛出 404）
    void deleteProject(Long userId, Long projectId);

    // 添加证书并返回含 id 的证书对象
    EmployeeCertification addCertification(Long userId, CertificationRequest req);

    // 删除证书（不存在或不属于该用户时抛出 404）
    void deleteCertification(Long userId, Long certId);
}
