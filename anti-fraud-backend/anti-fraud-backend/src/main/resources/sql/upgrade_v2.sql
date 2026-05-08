-- ==============================================
-- 反欺诈平台数据库补充脚本
-- 主题活动奖励、讲座提醒、作品审核相关表
-- ==============================================

-- 1. 作品审核记录表
CREATE TABLE IF NOT EXISTS `work_review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `work_id` BIGINT NOT NULL COMMENT '作品ID',
    `reviewer_id` BIGINT NOT NULL COMMENT '审核人ID',
    `reviewer_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人姓名',
    `status` TINYINT NOT NULL DEFAULT '0' COMMENT '审核状态：0-待审核，1-通过，2-不通过，3-需要修改',
    `comment` TEXT COMMENT '审核意见',
    `score` INT DEFAULT NULL COMMENT '评分（1-100）',
    `is_excellent` TINYINT DEFAULT '0' COMMENT '是否优秀作品：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_work_id` (`work_id`),
    KEY `idx_reviewer_id` (`reviewer_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品审核记录表';

-- 2. 奖励记录表
CREATE TABLE IF NOT EXISTS `reward_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户姓名',
    `reward_type` TINYINT NOT NULL COMMENT '奖励类型：1-积分，2-勋章，3-证书，4-实物奖励',
    `reward_name` VARCHAR(100) NOT NULL COMMENT '奖励名称',
    `description` TEXT COMMENT '奖励描述',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（如作品ID、活动ID等）',
    `related_type` VARCHAR(50) DEFAULT NULL COMMENT '关联类型（如work、activity等）',
    `points` INT DEFAULT NULL COMMENT '积分数量',
    `badge_url` VARCHAR(255) DEFAULT NULL COMMENT '勋章图标URL',
    `certificate_url` VARCHAR(255) DEFAULT NULL COMMENT '证书URL',
    `status` TINYINT DEFAULT '0' COMMENT '发放状态：0-待发放，1-已发放，2-已领取',
    `grant_time` DATETIME DEFAULT NULL COMMENT '发放时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_reward_type` (`reward_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖励记录表';

-- 3. 讲座提醒记录表
CREATE TABLE IF NOT EXISTS `lecture_reminder_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reminder_type` VARCHAR(20) NOT NULL COMMENT '提醒类型：24h_reminder、2h_reminder',
    `reminder_time` DATETIME NOT NULL COMMENT '提醒时间',
    `channel` VARCHAR(20) NOT NULL COMMENT '提醒渠道：notification、email、sms',
    `status` TINYINT DEFAULT '1' COMMENT '发送状态：0-失败，1-成功',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_lecture_id` (`lecture_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_reminder_time` (`reminder_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲座提醒记录表';

-- 4. 宣传建议记录表
CREATE TABLE IF NOT EXISTS `promotion_suggestion_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `suggestion_type` VARCHAR(50) NOT NULL COMMENT '建议类型：fraud_type、department、timing',
    `target` VARCHAR(100) NOT NULL COMMENT '目标对象',
    `suggestion` TEXT NOT NULL COMMENT '建议内容',
    `priority` VARCHAR(10) DEFAULT '中' COMMENT '优先级：高、中、低',
    `channel` VARCHAR(50) DEFAULT NULL COMMENT '推荐渠道',
    `data_range` INT DEFAULT NULL COMMENT '数据范围（天数）',
    `ai_model` VARCHAR(50) DEFAULT NULL COMMENT '使用的AI模型',
    `created_by` BIGINT DEFAULT NULL COMMENT '生成人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_suggestion_type` (`suggestion_type`),
    KEY `idx_priority` (`priority`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宣传建议记录表';

-- 5. 讲座报名表（如果还没有的话）
CREATE TABLE IF NOT EXISTS `lecture_registration` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户姓名',
    `status` TINYINT DEFAULT '1' COMMENT '报名状态：0-已取消，1-已报名',
    `is_notified_24h` TINYINT DEFAULT '0' COMMENT '是否已发送24小时提醒',
    `is_notified_2h` TINYINT DEFAULT '0' COMMENT '是否已发送2小时提醒',
    `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lecture_user` (`lecture_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讲座报名表';

-- 6. 初始化测试数据（可选）

-- 插入示例奖励记录
INSERT INTO `reward_record` (`user_id`, `user_name`, `reward_type`, `reward_name`, `description`, `points`, `status`, `grant_time`) VALUES
(1, '测试用户1', 1, '积分奖励', '完成反诈知识学习任务', 100, 1, NOW()),
(1, '测试用户1', 2, '反诈达人勋章', '被评为反诈宣传优秀作品作者', NULL, 2, NOW()),
(2, '测试用户2', 1, '积分奖励', '提交有效举报', 50, 1, NOW()),
(3, '测试用户3', 3, '反诈知识竞赛证书', '在反诈知识竞赛中获得第一名', NULL, 1, NOW());

-- 插入示例宣传建议
INSERT INTO `promotion_suggestion_log` (`suggestion_type`, `target`, `suggestion`, `priority`, `channel`, `data_range`) VALUES
('fraud_type', '刷单诈骗', '计算机学院刷单诈骗举报较多，建议重点宣传刷单防骗知识', '高', '线上+线下', 30),
('fraud_type', '冒充公检法', '整体冒充公检法诈骗知识学习率偏低，建议增加相关宣传', '高', '线上课程', 30),
('department', '软件学院', '软件学院学生学习参与率较低，建议开展针对性的宣传活动', '中', '线下讲座', 30),
('timing', '开学季', '建议在9月开学季开展新生防骗教育活动', '高', '多渠道', 90);

-- 插入示例讲座提醒记录
INSERT INTO `lecture_reminder_log` (`lecture_id`, `user_id`, `reminder_type`, `reminder_time`, `channel`, `status`) VALUES
(1, 1, '24h_reminder', DATE_ADD(NOW(), INTERVAL 1 DAY), 'notification', 1),
(1, 2, '24h_reminder', DATE_ADD(NOW(), INTERVAL 1 DAY), 'email', 1),
(2, 1, '2h_reminder', DATE_ADD(NOW(), INTERVAL 2 HOUR), 'notification', 1);

-- ==============================================
-- 完成度验证查询
-- ==============================================

-- 验证表创建成功
SELECT '验证表创建:' AS info;
SELECT COUNT(*) AS work_review_count FROM work_review;
SELECT COUNT(*) AS reward_record_count FROM reward_record;
SELECT COUNT(*) AS lecture_reminder_log_count FROM lecture_reminder_log;
SELECT COUNT(*) AS promotion_suggestion_log_count FROM promotion_suggestion_log;

-- 统计各表记录数
SELECT '统计记录数:' AS info;
SELECT '作品审核表记录数' AS table_name, COUNT(*) AS count FROM work_review
UNION ALL
SELECT '奖励记录表记录数', COUNT(*) FROM reward_record
UNION ALL
SELECT '讲座提醒记录表记录数', COUNT(*) FROM lecture_reminder_log
UNION ALL
SELECT '宣传建议记录表记录数', COUNT(*) FROM promotion_suggestion_log;
