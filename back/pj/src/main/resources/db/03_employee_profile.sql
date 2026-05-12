-- 员工扩展档案表
CREATE TABLE IF NOT EXISTS employee_profile (
    user_id     BIGINT       NOT NULL,
    birthday    DATE                                     COMMENT '生日',
    join_date   DATE                                     COMMENT '入社日',
    nationality VARCHAR(50)                              COMMENT '国籍',
    gender      ENUM('male','female','other')            COMMENT '性别',
    bio         VARCHAR(500) NOT NULL DEFAULT ''         COMMENT '个人简介',
    PRIMARY KEY (user_id),
    CONSTRAINT fk_ep_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工扩展档案';
