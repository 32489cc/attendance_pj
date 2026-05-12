package com.example.mamol.pj.service.impl;

import com.example.mamol.pj.dto.request.CertificationRequest;
import com.example.mamol.pj.dto.request.ProfileBasicRequest;
import com.example.mamol.pj.dto.request.ProjectRequest;
import com.example.mamol.pj.dto.request.SkillRequest;
import com.example.mamol.pj.dto.response.ProfileResponse;
import com.example.mamol.pj.entity.EmployeeCertification;
import com.example.mamol.pj.entity.EmployeeProfile;
import com.example.mamol.pj.entity.EmployeeProject;
import com.example.mamol.pj.entity.EmployeeSkill;
import com.example.mamol.pj.entity.User;
import com.example.mamol.pj.mapper.EmployeeProfileMapper;
import com.example.mamol.pj.mapper.UserMapper;
import com.example.mamol.pj.service.EmployeeProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeProfileServiceImpl implements EmployeeProfileService {

    private final UserMapper userMapper;                       // 用户 Mapper
    private final EmployeeProfileMapper employeeProfileMapper; // 档案 Mapper

    public EmployeeProfileServiceImpl(UserMapper userMapper,
                                      EmployeeProfileMapper employeeProfileMapper) {
        this.userMapper = userMapper;
        this.employeeProfileMapper = employeeProfileMapper;
    }

    // 获取当前用户完整 profile，整合 user / profile / skills / projects / certifications
    @Override
    public ProfileResponse getProfile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }

        EmployeeProfile profile = employeeProfileMapper.findByUserId(userId); // 可能为 null
        List<EmployeeSkill> skills = employeeProfileMapper.findSkillsByUserId(userId);
        List<EmployeeProject> projects = employeeProfileMapper.findProjectsByUserId(userId);
        List<EmployeeCertification> certifications = employeeProfileMapper.findCertificationsByUserId(userId);

        ProfileResponse resp = new ProfileResponse();
        // 填充来自 user 表的字段
        resp.setId(user.getId());
        resp.setName(user.getName());
        resp.setDepartment(user.getDepartment());
        resp.setPosition(user.getPosition());
        resp.setEmail(user.getEmail());
        resp.setCompany(user.getCompany());

        // 填充来自 employee_profile 表的字段（profile 为 null 时保持默认 null）
        if (profile != null) {
            resp.setBirthday(profile.getBirthday());
            resp.setJoinDate(profile.getJoinDate());
            resp.setNationality(profile.getNationality());
            resp.setGender(profile.getGender());
            resp.setBio(profile.getBio());
        }

        resp.setSkills(skills);
        resp.setProjects(projects);
        resp.setCertifications(certifications);
        return resp;
    }

    // 更新基本信息：profile 不存在则 insert，否则 update
    @Override
    public void updateBasic(Long userId, ProfileBasicRequest req) {
        EmployeeProfile existing = employeeProfileMapper.findByUserId(userId);

        EmployeeProfile profile = new EmployeeProfile();
        profile.setUserId(userId);
        profile.setBirthday(req.getBirthday());
        profile.setJoinDate(req.getJoinDate());
        profile.setNationality(req.getNationality());
        profile.setGender(req.getGender());
        profile.setBio(req.getBio() != null ? req.getBio() : "");

        if (existing == null) {
            employeeProfileMapper.insert(profile);
        } else {
            employeeProfileMapper.update(profile);
        }
    }

    // 添加技能，insert 后返回含数据库生成 id 的对象
    @Override
    public EmployeeSkill addSkill(Long userId, SkillRequest req) {
        EmployeeSkill skill = new EmployeeSkill();
        skill.setUserId(userId);
        skill.setSkillName(req.getSkillName());
        skill.setLevel(req.getLevel());
        employeeProfileMapper.insertSkill(skill); // @Options 回填 id
        return skill;
    }

    // 删除技能，影响行数为 0 时说明 id 不存在或不属于该用户
    @Override
    public void deleteSkill(Long userId, Long skillId) {
        int rows = employeeProfileMapper.deleteSkill(skillId, userId);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "技能不存在或无权限删除");
        }
    }

    // 添加项目经历，insert 后返回含数据库生成 id 的对象
    @Override
    public EmployeeProject addProject(Long userId, ProjectRequest req) {
        EmployeeProject project = new EmployeeProject();
        project.setUserId(userId);
        project.setName(req.getName());
        project.setRole(req.getRole() != null ? req.getRole() : "");
        project.setStartDate(req.getStartDate());
        project.setEndDate(req.getEndDate());
        project.setDescription(req.getDescription() != null ? req.getDescription() : "");
        employeeProfileMapper.insertProject(project); // @Options 回填 id
        return project;
    }

    // 删除项目经历，影响行数为 0 时说明 id 不存在或不属于该用户
    @Override
    public void deleteProject(Long userId, Long projectId) {
        int rows = employeeProfileMapper.deleteProject(projectId, userId);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "项目经历不存在或无权限删除");
        }
    }

    // 添加证书，insert 后返回含数据库生成 id 的对象
    @Override
    public EmployeeCertification addCertification(Long userId, CertificationRequest req) {
        EmployeeCertification cert = new EmployeeCertification();
        cert.setUserId(userId);
        cert.setName(req.getName());
        cert.setIssuer(req.getIssuer() != null ? req.getIssuer() : "");
        cert.setIssueDate(req.getIssueDate());
        cert.setExpireDate(req.getExpireDate());
        employeeProfileMapper.insertCertification(cert); // @Options 回填 id
        return cert;
    }

    // 删除证书，影响行数为 0 时说明 id 不存在或不属于该用户
    @Override
    public void deleteCertification(Long userId, Long certId) {
        int rows = employeeProfileMapper.deleteCertification(certId, userId);
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "证书不存在或无权限删除");
        }
    }
}
