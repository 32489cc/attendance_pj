package com.example.mamol.pj.service.impl;

import com.example.mamol.pj.dto.response.EmployeeDto;
import com.example.mamol.pj.mapper.UserMapper;
import com.example.mamol.pj.service.AdminEmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminEmployeeServiceImpl implements AdminEmployeeService {

    private final UserMapper userMapper; // 用户数据查询

    public AdminEmployeeServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    // 查询指定公司的所有员工列表
    @Override
    public List<EmployeeDto> getEmployeesByCompany(String company) {
        return userMapper.findAllByCompany(company).stream()
                .map(u -> new EmployeeDto(u.getId(), u.getName(), u.getDepartment(), u.getPosition(), u.getEmail()))
                .toList();
    }
}
