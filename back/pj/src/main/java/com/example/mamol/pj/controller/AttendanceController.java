package com.example.mamol.pj.controller;

import com.example.mamol.pj.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService; // 考勤业务逻辑

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // 查询今日打卡状态
    @GetMapping("/today")
    public ResponseEntity<?> today(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        return attendanceService.getToday(userId);
    }

    // 上班打卡
    @PostMapping("/checkin")
    public ResponseEntity<?> checkIn(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        return attendanceService.checkIn(userId);
    }

    // 下班打卡
    @PostMapping("/checkout")
    public ResponseEntity<?> checkOut(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId"); // 由 JwtInterceptor 注入
        return attendanceService.checkOut(userId);
    }
}
