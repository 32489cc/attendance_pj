-- 考勤记录表
CREATE TABLE IF NOT EXISTS attendance (
    id             BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '主键',
    user_id        BIGINT       NOT NULL                 COMMENT '员工 ID（关联 user.id）',
    date           DATE         NOT NULL                 COMMENT '考勤日期',
    check_in_time  TIME                                  COMMENT '上班打卡时间',
    check_out_time TIME                                  COMMENT '下班打卡时间',
    work_hours     DECIMAL(4,1)                          COMMENT '实际工作时长（小时）',
    status         ENUM('normal','late','early','late-early','absent','leave','holiday','weekend')
                                NOT NULL DEFAULT 'absent' COMMENT '考勤状态',
    remark         VARCHAR(255) NOT NULL DEFAULT ''      COMMENT '备注',
    created_at     DATETIME     NOT NULL DEFAULT NOW()   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date (user_id, date),             -- 每人每天只有一条记录
    CONSTRAINT fk_attendance_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';
