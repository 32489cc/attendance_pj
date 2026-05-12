package com.example.mamol.pj.service;

import org.springframework.http.ResponseEntity;

public interface AttendanceService {

    // 查询今日打卡状态
    ResponseEntity<?> getToday(Long userId);

    // 上班打卡
    ResponseEntity<?> checkIn(Long userId);

    // 下班打卡
    ResponseEntity<?> checkOut(Long userId);
}
