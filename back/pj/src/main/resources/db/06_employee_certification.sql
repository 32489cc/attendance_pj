-- 员工资格证书表
CREATE TABLE IF NOT EXISTS employee_certification (
    id          BIGINT       NOT NULL AUTO_INCREMENT     COMMENT '主键',
    user_id     BIGINT       NOT NULL                    COMMENT '员工 ID（关联 user.id）',
    name        VARCHAR(200) NOT NULL                    COMMENT '证书名称',
    issuer      VARCHAR(100) NOT NULL DEFAULT ''         COMMENT '颁发机构',
    issue_date  DATE                                     COMMENT '获取日期',
    expire_date DATE                                     COMMENT '有效期至（NULL 表示长期有效）',
    PRIMARY KEY (id),
    CONSTRAINT fk_ec_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工资格证书';
