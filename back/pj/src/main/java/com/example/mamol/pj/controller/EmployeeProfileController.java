package com.example.mamol.pj.controller;

import com.example.mamol.pj.dto.request.CertificationRequest;
import com.example.mamol.pj.dto.request.ProfileBasicRequest;
import com.example.mamol.pj.dto.request.ProjectRequest;
import com.example.mamol.pj.dto.request.SkillRequest;
import com.example.mamol.pj.dto.response.ProfileResponse;
import com.example.mamol.pj.entity.EmployeeCertification;
import com.example.mamol.pj.entity.EmployeeProject;
import com.example.mamol.pj.entity.EmployeeSkill;
import com.example.mamol.pj.service.EmployeeProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee/profile")
public class EmployeeProfileController {

    private final EmployeeProfileService employeeProfileService; // 个人主页业务逻辑

    public EmployeeProfileController(EmployeeProfileService employeeProfileService) {
        this.employeeProfileService = employeeProfileService;
    }

    // 获取当前用户完整 profile
    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        ProfileResponse profile = employeeProfileService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    // 更新基本信息（birthday, joinDate, nationality, gender, bio）
    @PutMapping("/basic")
    public ResponseEntity<Void> updateBasic(@RequestBody ProfileBasicRequest req,
                                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        employeeProfileService.updateBasic(userId, req);
        return ResponseEntity.ok().build();
    }

    // 添加技能，返回 201 及含 id 的技能对象
    @PostMapping("/skills")
    public ResponseEntity<EmployeeSkill> addSkill(@RequestBody SkillRequest req,
                                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        EmployeeSkill skill = employeeProfileService.addSkill(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(skill);
    }

    // 删除技能（ownership 在 Service 层验证，不存在或无权限时返回 404）
    @DeleteMapping("/skills/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long id,
                                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        employeeProfileService.deleteSkill(userId, id);
        return ResponseEntity.ok().build();
    }

    // 添加项目经历，返回 201 及含 id 的项目对象
    @PostMapping("/projects")
    public ResponseEntity<EmployeeProject> addProject(@RequestBody ProjectRequest req,
                                                      HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        EmployeeProject project = employeeProfileService.addProject(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    // 删除项目经历（ownership 在 Service 层验证，不存在或无权限时返回 404）
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id,
                                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        employeeProfileService.deleteProject(userId, id);
        return ResponseEntity.ok().build();
    }

    // 添加证书，返回 201 及含 id 的证书对象
    @PostMapping("/certifications")
    public ResponseEntity<EmployeeCertification> addCertification(@RequestBody CertificationRequest req,
                                                                   HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        EmployeeCertification cert = employeeProfileService.addCertification(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(cert);
    }

    // 删除证书（ownership 在 Service 层验证，不存在或无权限时返回 404）
    @DeleteMapping("/certifications/{id}")
    public ResponseEntity<Void> deleteCertification(@PathVariable Long id,
                                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        employeeProfileService.deleteCertification(userId, id);
        return ResponseEntity.ok().build();
    }
}
