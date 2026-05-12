package com.example.mamol.pj.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Attendance {

    private Long id;
    private Long userId;
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private BigDecimal workHours;   // 实际工作时长（小时），对应 DECIMAL(4,1)
    private String status;          // normal/late/early/late-early/absent/leave/holiday/weekend
    private String remark;
    private LocalDateTime createdAt;
}
