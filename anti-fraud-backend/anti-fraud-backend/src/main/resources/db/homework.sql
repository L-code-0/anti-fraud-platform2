-- 作业表
CREATE TABLE IF NOT EXISTS `homework` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `homework_name` VARCHAR(200) NOT NULL COMMENT '作业名称',
    `homework_type` VARCHAR(20) NOT NULL DEFAULT 'ASSIGNMENT' COMMENT '作业类型：ASSIGNMENT-普通作业, ESSAY-论文, PRACTICE-实践',
    `class_id` BIGINT NOT NULL COMMENT '班级ID',
    `class_name` VARCHAR(100) COMMENT '班级名称',
    `creator_id` BIGINT NOT NULL COMMENT '创建者ID',
    `creator_name` VARCHAR(50) COMMENT '创建者姓名',
    `description` VARCHAR(500) COMMENT '作业描述',
    `requirements` TEXT COMMENT '作业要求',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '截止时间',
    `total_students` INT NOT NULL DEFAULT 0 COMMENT '总学生数',
    `submitted_students` INT NOT NULL DEFAULT 0 COMMENT '已提交人数',
    `graded_students` INT NOT NULL DEFAULT 0 COMMENT '已评分人数',
    `total_score` INT NOT NULL DEFAULT 100 COMMENT '总分',
    `pass_score` INT NOT NULL DEFAULT 60 COMMENT '及格分数',
    `attachment_url` VARCHAR(500) COMMENT '附件URL',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿, 1-已发布, 2-已截止, 3-已结束',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_class_id` (`class_id`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业表';

-- 作业提交表
CREATE TABLE IF NOT EXISTS `homework_submission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `student_name` VARCHAR(50) COMMENT '学生姓名',
    `student_no` VARCHAR(50) COMMENT '学号',
    `content` TEXT COMMENT '提交内容',
    `attachment_url` VARCHAR(500) COMMENT '附件URL',
    `score` INT COMMENT '得分',
    `comment` TEXT COMMENT '教师评语',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未提交, 1-已提交, 2-已批改',
    `submit_time` DATETIME COMMENT '提交时间',
    `graded_time` DATETIME COMMENT '批改时间',
    `grader_id` BIGINT COMMENT '批改人ID',
    `grader_name` VARCHAR(50) COMMENT '批改人姓名',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_homework_student` (`homework_id`, `student_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业提交表';

-- 班级通知表
CREATE TABLE IF NOT EXISTS `class_notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `class_id` BIGINT NOT NULL COMMENT '班级ID',
    `class_name` VARCHAR(100) COMMENT '班级名称',
    `notice_title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `notice_content` TEXT NOT NULL COMMENT '通知内容',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `sender_name` VARCHAR(50) COMMENT '发送者姓名',
    `notice_type` TINYINT NOT NULL DEFAULT 1 COMMENT '通知类型：1-反诈提醒 2-学习通知 3-班级公告',
    `priority` TINYINT NOT NULL DEFAULT 1 COMMENT '优先级：1-普通 2-重要 3-紧急',
    `target_type` TINYINT NOT NULL DEFAULT 1 COMMENT '目标类型：1-全班 2-指定学生',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已发布 2-已撤回',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_class_id` (`class_id`),
    INDEX `idx_sender_id` (`sender_id`),
    INDEX `idx_notice_type` (`notice_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级通知表';

-- 通知已读状态表
CREATE TABLE IF NOT EXISTS `class_notice_read` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `notice_id` BIGINT NOT NULL COMMENT '通知ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `student_name` VARCHAR(50) COMMENT '学生姓名',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    `read_time` DATETIME COMMENT '阅读时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notice_student` (`notice_id`, `student_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知已读状态表';

-- 插入测试作业数据
INSERT INTO `homework` (`homework_name`, `homework_type`, `class_id`, `class_name`, `creator_id`, `creator_name`, `description`, `requirements`, `start_time`, `end_time`, `total_students`, `submitted_students`, `graded_students`, `total_score`, `pass_score`, `status`) VALUES
('反诈知识学习心得', 'ESSAY', 1, '反诈安全 1 班', 4, '李老师', '撰写一篇关于反诈知识学习的心得体会', '字数要求：不少于800字，内容真实，观点明确', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 45, 32, 28, 100, 60, 1),
('校园贷危害分析报告', 'ASSIGNMENT', 1, '反诈安全 1 班', 4, '李老师', '分析校园贷的危害并提出防范建议', '分析角度：经济、心理、社会影响，不少于500字', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 45, 15, 10, 80, 50, 1);

-- 插入测试提交记录
INSERT INTO `homework_submission` (`homework_id`, `student_id`, `student_name`, `student_no`, `content`, `score`, `comment`, `status`, `submit_time`, `graded_time`) VALUES
(1, 101, '张三', 'STU001001', '通过这次反诈知识学习，我深刻认识到...', 92, '分析深入，观点明确', 2, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 102, '李四', 'STU001002', '在学习了反诈知识后，我意识到...', 85, '内容充实，有自己的思考', 2, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(1, 103, '王五', 'STU001003', '通过学习，我掌握了如何识别...', 78, '建议增加案例分析', 2, NOW(), NOW()),
(1, 104, '赵六', 'STU001004', NULL, NULL, NULL, 0, NULL, NULL);

-- 插入测试班级通知
INSERT INTO `class_notice` (`class_id`, `class_name`, `notice_title`, `notice_content`, `sender_id`, `sender_name`, `notice_type`, `priority`, `status`) VALUES
(1, '反诈安全 1 班', '警惕虚假购物诈骗', '近期发现有不法分子在二手平台发布虚假商品信息，请同学们提高警惕，不要轻信低价诱惑...', 4, '李老师', 1, 2, 1),
(1, '反诈安全 1 班', '本周学习任务提醒', '请同学们在本周内完成反诈知识视频学习和测验任务...', 4, '李老师', 2, 1, 1),
(1, '反诈安全 1 班', '班级活动通知', '本周五下午将举行反诈知识竞赛，请做好准备...', 4, '李老师', 3, 1, 1);
