package com.example.mamol.pj.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // null 字段不序列化
public class AttendanceResponse {
    private Boolean checkedIn;    // 是否已打卡
    private String checkInTime;   // 上班时间（HH:mm:ss）
    private String checkOutTime;  // 下班时间（HH:mm:ss）
    private Double workHours;     // 工作时长
    private String status;        // 考勤状态
}
