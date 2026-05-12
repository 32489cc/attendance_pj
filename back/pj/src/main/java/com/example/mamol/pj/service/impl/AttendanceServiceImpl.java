package com.example.mamol.pj.service.impl;

import com.example.mamol.pj.common.response.ApiError;
import com.example.mamol.pj.dto.response.AttendanceResponse;
import com.example.mamol.pj.entity.Attendance;
import com.example.mamol.pj.mapper.AttendanceMapper;
import com.example.mamol.pj.service.AttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private static final LocalTime CHECK_IN_DEADLINE = LocalTime.of(9, 0); // 09:00 为准时上班截止

    private final AttendanceMapper attendanceMapper; // 考勤数据访问

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper) {
        this.attendanceMapper = attendanceMapper;
    }

    // 查询今日打卡状态：无记录则返回未打卡的默认响应
    @Override
    public ResponseEntity<?> getToday(Long userId) {
        Attendance record = attendanceMapper.findByUserIdAndDate(userId, LocalDate.now());
        if (record == null) {
            AttendanceResponse res = new AttendanceResponse();
            res.setCheckedIn(false);
            return ResponseEntity.ok(res);
        }
        return ResponseEntity.ok(toResponse(record));
    }

    // 上班打卡：若今天已打卡则返回当前状态，否则插入新记录
    @Override
    public ResponseEntity<?> checkIn(Long userId) {
        LocalDate today = LocalDate.now();
        Attendance existing = attendanceMapper.findByUserIdAndDate(userId, today);

        if (existing != null && existing.getCheckInTime() != null) {
            return ResponseEntity.ok(toResponse(existing));
        }

        LocalTime now = LocalTime.now();
        String status = now.isAfter(CHECK_IN_DEADLINE) ? "late" : "normal"; // 09:00 后打卡为迟到

        Attendance record = new Attendance();
        record.setUserId(userId);
        record.setDate(today);
        record.setCheckInTime(now);
        record.setStatus(status);
        record.setRemark("");

        attendanceMapper.insert(record);
        return ResponseEntity.ok(toResponse(record));
    }

    // 下班打卡：未上班打卡则返回 400，否则计算工时和状态后更新记录
    @Override
    public ResponseEntity<?> checkOut(Long userId) {
        LocalDate today = LocalDate.now();
        Attendance record = attendanceMapper.findByUserIdAndDate(userId, today);

        if (record == null || record.getCheckInTime() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiError("尚未上班打卡", 400));
        }

        LocalTime now = LocalTime.now();
        long minutes = Duration.between(record.getCheckInTime(), now).toMinutes();
        BigDecimal workHours = BigDecimal.valueOf(minutes / 60.0)
                                        .setScale(1, RoundingMode.HALF_UP);

        LocalTime checkOutDeadline = LocalTime.of(18, 0);
        boolean isLate  = "late".equals(record.getStatus()) || "late-early".equals(record.getStatus());
        boolean isEarly = now.isBefore(checkOutDeadline);
        String status;
        if (isLate && isEarly)   status = "late-early";
        else if (isEarly)        status = "early";
        else if (isLate)         status = "late";
        else                     status = "normal";

        record.setCheckOutTime(now);
        record.setWorkHours(workHours);
        record.setStatus(status);
        attendanceMapper.updateCheckOut(record);

        return ResponseEntity.ok(toResponse(record));
    }

    // 将 Attendance 实体转换为前端响应格式
    private AttendanceResponse toResponse(Attendance a) {
        AttendanceResponse res = new AttendanceResponse();
        res.setCheckedIn(a.getCheckInTime() != null);
        res.setCheckInTime(a.getCheckInTime() != null ? a.getCheckInTime().toString() : null);
        res.setCheckOutTime(a.getCheckOutTime() != null ? a.getCheckOutTime().toString() : null);
        res.setWorkHours(a.getWorkHours() != null ? a.getWorkHours().doubleValue() : null);
        res.setStatus(a.getStatus());
        return res;
    }
}
