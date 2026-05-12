-- 员工技术栈表
CREATE TABLE IF NOT EXISTS employee_skill (
    id         BIGINT       NOT NULL AUTO_INCREMENT      COMMENT '主键',
    user_id    BIGINT       NOT NULL                     COMMENT '员工 ID（关联 user.id）',
    skill_name VARCHAR(100) NOT NULL                     COMMENT '技术名称',
    level      ENUM('beginner','intermediate','advanced','expert')
                            NOT NULL DEFAULT 'intermediate' COMMENT '熟练度',
    PRIMARY KEY (id),
    CONSTRAINT fk_es_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工技术栈';
