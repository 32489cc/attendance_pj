package com.example.mamol.pj.mapper;

import com.example.mamol.pj.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    // 根据主键查询用户
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    // 根据登录账号查询用户
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    // 查询所有普通员工
    @Select("SELECT * FROM user WHERE role = 'employee'")
    List<User> findAllEmployees();

    // 查询指定公司的所有员工
    @Select("SELECT * FROM user WHERE role = 'employee' AND company = #{company} ORDER BY department, name")
    List<User> findAllByCompany(@Param("company") String company);
}
