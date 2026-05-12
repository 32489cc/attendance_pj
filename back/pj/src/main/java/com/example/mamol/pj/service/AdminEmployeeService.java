package com.example.mamol.pj.service;

import com.example.mamol.pj.dto.response.EmployeeDto;

import java.util.List;

public interface AdminEmployeeService {

    // 查询指定公司的所有员工列表
    List<EmployeeDto> getEmployeesByCompany(String company);
}
