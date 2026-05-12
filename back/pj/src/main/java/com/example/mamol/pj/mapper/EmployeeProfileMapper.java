package com.example.mamol.pj.mapper;

import com.example.mamol.pj.entity.EmployeeCertification;
import com.example.mamol.pj.entity.EmployeeProfile;
import com.example.mamol.pj.entity.EmployeeProject;
import com.example.mamol.pj.entity.EmployeeSkill;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EmployeeProfileMapper {

    // 根据用户 ID 查询扩展档案
    @Select("SELECT * FROM employee_profile WHERE user_id = #{userId}")
    EmployeeProfile findByUserId(Long userId);

    // 新增扩展档案
    @Insert("INSERT INTO employee_profile (user_id, birthday, join_date, nationality, gender, bio) " +
            "VALUES (#{userId}, #{birthday}, #{joinDate}, #{nationality}, #{gender}, #{bio})")
    void insert(EmployeeProfile profile);

    // 更新扩展档案基本信息
    @Update("UPDATE employee_profile SET birthday=#{birthday}, join_date=#{joinDate}, " +
            "nationality=#{nationality}, gender=#{gender}, bio=#{bio} WHERE user_id=#{userId}")
    void update(EmployeeProfile profile);

    // 根据用户 ID 查询技能列表
    @Select("SELECT * FROM employee_skill WHERE user_id = #{userId}")
    List<EmployeeSkill> findSkillsByUserId(Long userId);

    // 新增技能并回填生成的主键
    @Insert("INSERT INTO employee_skill (user_id, skill_name, level) VALUES (#{userId}, #{skillName}, #{level})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertSkill(EmployeeSkill skill);

    // 删除指定技能（同时验证归属用户），返回影响行数
    @Delete("DELETE FROM employee_skill WHERE id = #{id} AND user_id = #{userId}")
    int deleteSkill(@Param("id") Long id, @Param("userId") Long userId);

    // 根据用户 ID 查询项目经历列表（按开始日期倒序）
    @Select("SELECT * FROM employee_project WHERE user_id = #{userId} ORDER BY start_date DESC")
    List<EmployeeProject> findProjectsByUserId(Long userId);

    // 新增项目经历并回填生成的主键
    @Insert("INSERT INTO employee_project (user_id, name, role, start_date, end_date, description) " +
            "VALUES (#{userId}, #{name}, #{role}, #{startDate}, #{endDate}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertProject(EmployeeProject project);

    // 删除指定项目经历（同时验证归属用户），返回影响行数
    @Delete("DELETE FROM employee_project WHERE id = #{id} AND user_id = #{userId}")
    int deleteProject(@Param("id") Long id, @Param("userId") Long userId);

    // 根据用户 ID 查询证书列表（按颁发日期倒序）
    @Select("SELECT * FROM employee_certification WHERE user_id = #{userId} ORDER BY issue_date DESC")
    List<EmployeeCertification> findCertificationsByUserId(Long userId);

    // 新增证书并回填生成的主键
    @Insert("INSERT INTO employee_certification (user_id, name, issuer, issue_date, expire_date) " +
            "VALUES (#{userId}, #{name}, #{issuer}, #{issueDate}, #{expireDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCertification(EmployeeCertification cert);

    // 删除指定证书（同时验证归属用户），返回影响行数
    @Delete("DELETE FROM employee_certification WHERE id = #{id} AND user_id = #{userId}")
    int deleteCertification(@Param("id") Long id, @Param("userId") Long userId);
}
