package com.example.mamol.pj.controller;

import com.example.mamol.pj.dto.response.EmployeeDto;
import com.example.mamol.pj.service.AdminEmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/employees")
public class AdminEmployeeController {

    private final AdminEmployeeService adminEmployeeService; // 管理员员工查询业务逻辑

    public AdminEmployeeController(AdminEmployeeService adminEmployeeService) {
        this.adminEmployeeService = adminEmployeeService;
    }

    // GET /api/admin/employees — 返回本公司所有员工（姓名/部门/职务/邮箱）
    @GetMapping
    public List<EmployeeDto> getEmployees(HttpServletRequest request) {
        String company = (String) request.getAttribute("company"); // 从 JWT 获取公司
        return adminEmployeeService.getEmployeesByCompany(company);
    }
}
