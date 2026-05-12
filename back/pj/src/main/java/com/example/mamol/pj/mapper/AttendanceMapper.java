package com.example.mamol.pj.mapper;

import com.example.mamol.pj.entity.Attendance;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AttendanceMapper {

    // 查询某员工某天的考勤记录
    @Select("SELECT * FROM attendance WHERE user_id = #{userId} AND date = #{date}")
    Attendance findByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    // 查询某员工某年某月的所有考勤记录
    @Select("SELECT * FROM attendance WHERE user_id = #{userId} AND YEAR(date) = #{year} AND MONTH(date) = #{month} ORDER BY date")
    List<Attendance> findByUserIdAndYearMonth(@Param("userId") Long userId, @Param("year") int year, @Param("month") int month);

    // 插入上班打卡记录
    @Insert("INSERT INTO attendance (user_id, date, check_in_time, status) " +
            "VALUES (#{userId}, #{date}, #{checkInTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Attendance attendance);

    // 更新下班打卡时间、工作时长、状态
    @Update("UPDATE attendance SET check_out_time = #{checkOutTime}, work_hours = #{workHours}, " +
            "status = #{status} WHERE id = #{id}")
    void updateCheckOut(Attendance attendance);
}
