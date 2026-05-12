-- 员工项目经历表
CREATE TABLE IF NOT EXISTS employee_project (
    id          BIGINT       NOT NULL AUTO_INCREMENT     COMMENT '主键',
    user_id     BIGINT       NOT NULL                    COMMENT '员工 ID（关联 user.id）',
    name        VARCHAR(200) NOT NULL                    COMMENT '项目名称',
    role        VARCHAR(100) NOT NULL DEFAULT ''         COMMENT '担任角色',
    start_date  DATE                                     COMMENT '开始日期',
    end_date    DATE                                     COMMENT '结束日期',
    description VARCHAR(500) NOT NULL DEFAULT ''         COMMENT '项目描述',
    PRIMARY KEY (id),
    CONSTRAINT fk_epr_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工项目经历';
