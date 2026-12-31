-- =============================================================
-- 计算机学科在线作业系统  数据库建表脚本
-- 数据库：MySQL 8.0
-- 字符集：utf8mb4
-- =============================================================

DROP DATABASE IF EXISTS online_homework;
CREATE DATABASE online_homework DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE online_homework;

-- -------------------------------------------------------------
-- 1. 用户表（管理员 / 教师 / 学生 三类角色共用）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    user_no     VARCHAR(30)  DEFAULT NULL COMMENT '学号或工号',
    gender      VARCHAR(4)   DEFAULT NULL COMMENT '性别',
    clazz_id    BIGINT       DEFAULT NULL COMMENT '学生所属班级，教师为空',
    email       VARCHAR(80)  DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role (role),
    KEY idx_user_clazz (clazz_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -------------------------------------------------------------
-- 2. 专业表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS major;
CREATE TABLE major (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    college     VARCHAR(60) NOT NULL COMMENT '所属学院',
    major_code  VARCHAR(20) NOT NULL COMMENT '专业代码',
    major_name  VARCHAR(60) NOT NULL COMMENT '专业名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '专业简介',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业表';

-- -------------------------------------------------------------
-- 3. 班级表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS clazz;
CREATE TABLE clazz (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_name      VARCHAR(60) NOT NULL COMMENT '班级名称',
    grade           VARCHAR(10) NOT NULL COMMENT '年级',
    major_id        BIGINT      NOT NULL COMMENT '所属专业',
    head_teacher_id BIGINT      DEFAULT NULL COMMENT '班主任',
    PRIMARY KEY (id),
    UNIQUE KEY uk_clazz_name (class_name),
    KEY idx_clazz_major (major_id),
    CONSTRAINT fk_clazz_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级表';

-- -------------------------------------------------------------
-- 4. 课程表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_code VARCHAR(30) NOT NULL COMMENT '课程编号',
    course_name VARCHAR(80) NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3, 1) NOT NULL DEFAULT 2.0 COMMENT '学分',
    hours       INT         NOT NULL DEFAULT 32 COMMENT '学时',
    term        VARCHAR(20) NOT NULL COMMENT '开课学期',
    teacher_id  BIGINT      NOT NULL COMMENT '授课教师',
    intro       VARCHAR(500) DEFAULT NULL COMMENT '课程简介',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1开课 0结课',
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_course_teacher (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程表';

-- -------------------------------------------------------------
-- 5. 课程-班级关联表（一个教学班可包含多个行政班）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS course_class;
CREATE TABLE course_class (
    id        BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id BIGINT NOT NULL COMMENT '课程',
    class_id  BIGINT NOT NULL COMMENT '班级',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_class (course_id, class_id),
    KEY idx_cc_class (class_id),
    CONSTRAINT fk_cc_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE,
    CONSTRAINT fk_cc_class FOREIGN KEY (class_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程班级关联表';

-- -------------------------------------------------------------
-- 6. 选课表（学生-课程）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS enrollment;
CREATE TABLE enrollment (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id   BIGINT   NOT NULL COMMENT '课程',
    student_id  BIGINT   NOT NULL COMMENT '学生',
    enrolled_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_enrollment (course_id, student_id),
    KEY idx_en_student (student_id),
    CONSTRAINT fk_en_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE,
    CONSTRAINT fk_en_student FOREIGN KEY (student_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课表';

-- -------------------------------------------------------------
-- 7. 作业表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS assignment;
CREATE TABLE assignment (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id       BIGINT       NOT NULL COMMENT '所属课程',
    assignment_type VARCHAR(20)  NOT NULL DEFAULT 'SHORT_ANSWER' COMMENT '作业类型：CHOICE选择/TRUE_FALSE判断/FILL填空/SHORT_ANSWER简答/PROGRAM程序题',
    title           VARCHAR(120) NOT NULL COMMENT '作业标题',
    content         TEXT         NOT NULL COMMENT '作业要求',
    attachment_name VARCHAR(120) DEFAULT NULL COMMENT '附件原始文件名',
    attachment_path VARCHAR(255) DEFAULT NULL COMMENT '附件存储路径',
    full_score      INT          NOT NULL DEFAULT 100 COMMENT '满分',
    publish_time    DATETIME     DEFAULT NULL COMMENT '发布时间',
    deadline        DATETIME     NOT NULL COMMENT '截止时间',
    status          VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/CLOSED',
    created_by      BIGINT       NOT NULL COMMENT '发布人',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_as_course (course_id),
    KEY idx_as_status (status),
    CONSTRAINT fk_as_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '作业表';

-- -------------------------------------------------------------
-- 8. 作业提交表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS submission;
CREATE TABLE submission (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    assignment_id BIGINT       NOT NULL COMMENT '作业',
    student_id    BIGINT       NOT NULL COMMENT '学生',
    content       TEXT         COMMENT '提交的文字内容',
    file_name     VARCHAR(120) DEFAULT NULL COMMENT '附件原始文件名',
    file_path     VARCHAR(255) DEFAULT NULL COMMENT '附件存储路径',
    submit_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    status        VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态：SUBMITTED/GRADED/RETURNED',
    score         DECIMAL(5, 1) DEFAULT NULL COMMENT '得分',
    comment       VARCHAR(500) DEFAULT NULL COMMENT '教师评语',
    grade_time    DATETIME     DEFAULT NULL COMMENT '批改时间',
    grader_id     BIGINT       DEFAULT NULL COMMENT '批改教师',
    PRIMARY KEY (id),
    UNIQUE KEY uk_submission (assignment_id, student_id),
    KEY idx_sub_student (student_id),
    CONSTRAINT fk_sub_assignment FOREIGN KEY (assignment_id) REFERENCES assignment (id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_student FOREIGN KEY (student_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '作业提交表';

-- -------------------------------------------------------------
-- 9. 公告表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title        VARCHAR(120) NOT NULL COMMENT '标题',
    content      TEXT         NOT NULL COMMENT '正文',
    course_id    BIGINT       DEFAULT NULL COMMENT '关联课程，为空表示全院公告',
    publisher_id BIGINT       NOT NULL COMMENT '发布人',
    top          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (id),
    KEY idx_notice_course (course_id),
    CONSTRAINT fk_notice_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '公告表';

-- -------------------------------------------------------------
-- 10. 题库表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS question;
CREATE TABLE question (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id     BIGINT       NOT NULL COMMENT '所属课程',
    question_type VARCHAR(20)  NOT NULL COMMENT '题目类型：CHOICE选择/TRUE_FALSE判断/FILL填空/SHORT_ANSWER简答/PROGRAM程序题',
    stem          TEXT         NOT NULL COMMENT '题干',
    options       TEXT         DEFAULT NULL COMMENT '选项（JSON 数组，仅选择题使用）',
    answer        TEXT         DEFAULT NULL COMMENT '参考答案',
    analysis      VARCHAR(500) DEFAULT NULL COMMENT '解析',
    score         INT          NOT NULL DEFAULT 5 COMMENT '本题分值',
    created_by    BIGINT       NOT NULL COMMENT '创建人',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_q_course (course_id),
    KEY idx_q_type (question_type),
    CONSTRAINT fk_q_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '题库表';
