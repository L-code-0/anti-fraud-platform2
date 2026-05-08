-- =====================================================
-- 高校反诈安全知识普及平台 - 精简版数据库初始化脚本
-- 包含核心业务表，约20-25个核心表
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS anti_fraud DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE anti_fraud;

-- =====================================================
-- 一、用户与权限相关表（先建被引用的表）
-- =====================================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    user_no VARCHAR(50) COMMENT '学号/工号',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    department_id BIGINT COMMENT '院系ID',
    class_id BIGINT COMMENT '班级ID',
    role_id TINYINT DEFAULT 1 COMMENT '角色ID：1-学生 2-教师 3-管理员 4-专家 5-系统管理员',
    points INT DEFAULT 0 COMMENT '积分',
    level INT DEFAULT 1 COMMENT '等级',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除 1-已删除',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 院系表
DROP TABLE IF EXISTS department_info;
CREATE TABLE department_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '院系ID',
    department_name VARCHAR(100) NOT NULL COMMENT '院系名称',
    description VARCHAR(500) COMMENT '院系描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- 班级表
DROP TABLE IF EXISTS class_info;
CREATE TABLE class_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    class_name VARCHAR(100) NOT NULL COMMENT '班级名称',
    class_code VARCHAR(50) UNIQUE COMMENT '班级码',
    teacher_id BIGINT COMMENT '班主任ID',
    teacher_name VARCHAR(50) COMMENT '班主任姓名',
    description VARCHAR(500) COMMENT '班级描述',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    learning_progress INT DEFAULT 0 COMMENT '学习进度',
    mastery_rate INT DEFAULT 0 COMMENT '知识掌握率',
    average_score INT DEFAULT 0 COMMENT '平均分',
    status TINYINT DEFAULT 1 COMMENT '状态：0-已关闭 1-正常',
    creator_id BIGINT COMMENT '创建者ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- =====================================================
-- 二、知识库相关表
-- =====================================================

-- 知识分类表
DROP TABLE IF EXISTS knowledge_category;
CREATE TABLE knowledge_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    level TINYINT DEFAULT 1 COMMENT '层级',
    icon VARCHAR(255) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识分类表';

-- 知识内容表
DROP TABLE IF EXISTS knowledge_content;
CREATE TABLE knowledge_content (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '内容ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category_id BIGINT COMMENT '分类ID',
    content_type TINYINT DEFAULT 1 COMMENT '内容类型：1-文章 2-视频 3-案例',
    summary VARCHAR(500) COMMENT '摘要',
    content LONGTEXT COMMENT '内容详情',
    cover_image VARCHAR(255) COMMENT '封面图',
    video_url VARCHAR(255) COMMENT '视频URL',
    video_duration INT COMMENT '视频时长(秒)',
    tags VARCHAR(255) COMMENT '标签',
    author_id BIGINT COMMENT '作者ID',
    author_name VARCHAR(50) COMMENT '作者名称',
    source VARCHAR(100) COMMENT '来源',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞次数',
    collect_count INT DEFAULT 0 COMMENT '收藏次数',
    share_count INT DEFAULT 0 COMMENT '分享次数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    is_hot TINYINT DEFAULT 0 COMMENT '是否热门',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    audit_status TINYINT DEFAULT 1 COMMENT '审核状态：0-待审核 1-通过 2-拒绝',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识内容表';

-- 多媒体资源表
DROP TABLE IF EXISTS multimedia_resource;
CREATE TABLE multimedia_resource (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '资源ID',
    title VARCHAR(200) NOT NULL COMMENT '资源标题',
    type TINYINT NOT NULL COMMENT '资源类型：1-视频，2-音频，3-图片，4-文档',
    url VARCHAR(500) NOT NULL COMMENT '资源URL',
    cover VARCHAR(500) COMMENT '资源封面',
    description TEXT COMMENT '资源描述',
    duration INT COMMENT '资源时长（秒）',
    size BIGINT COMMENT '资源大小（字节）',
    format VARCHAR(50) COMMENT '资源格式',
    knowledge_point VARCHAR(100) COMMENT '知识点',
    tags VARCHAR(200) COMMENT '标签',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    share_count INT NOT NULL DEFAULT 0 COMMENT '分享数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，2-禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_type (type),
    KEY idx_knowledge_point (knowledge_point),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='多媒体资源表';

-- =====================================================
-- 三、题目与考试相关表
-- =====================================================

-- 题库表
DROP TABLE IF EXISTS test_question;
CREATE TABLE test_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    question_type TINYINT DEFAULT 1 COMMENT '题目类型：1-单选 2-多选 3-判断',
    category_id BIGINT COMMENT '分类ID',
    content TEXT NOT NULL COMMENT '题目内容',
    options JSON COMMENT '选项列表',
    answer VARCHAR(50) NOT NULL COMMENT '正确答案',
    analysis TEXT COMMENT '答案解析',
    difficulty TINYINT DEFAULT 1 COMMENT '难度等级：1-5',
    tags VARCHAR(255) COMMENT '标签',
    score INT DEFAULT 10 COMMENT '分值',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- 试卷表
DROP TABLE IF EXISTS test_paper;
CREATE TABLE test_paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '试卷ID',
    paper_name VARCHAR(200) NOT NULL COMMENT '试卷名称',
    paper_type TINYINT DEFAULT 1 COMMENT '试卷类型：1-随机组卷 2-固定试卷',
    total_score INT DEFAULT 100 COMMENT '总分',
    pass_score INT DEFAULT 60 COMMENT '及格分',
    duration INT DEFAULT 60 COMMENT '考试时长(分钟)',
    question_count INT COMMENT '题目数量',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

-- 测试记录表
DROP TABLE IF EXISTS test_record;
CREATE TABLE test_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '测试记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    paper_id BIGINT COMMENT '试卷ID',
    test_type TINYINT DEFAULT 1 COMMENT '测试类型：1-普通测试 2-自适应测试',
    score INT COMMENT '测试得分',
    pass TINYINT DEFAULT 0 COMMENT '是否通过：0-未通过 1-通过',
    duration INT COMMENT '测试时长(分钟)',
    start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    KEY idx_user_id (user_id),
    KEY idx_paper_id (paper_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试记录表';

-- =====================================================
-- 四、演练相关表
-- =====================================================

-- 演练场景表
DROP TABLE IF EXISTS drill_scenario;
CREATE TABLE drill_scenario (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '场景ID',
    scenario_name VARCHAR(200) NOT NULL COMMENT '场景名称',
    scenario_desc TEXT COMMENT '场景描述',
    difficulty TINYINT DEFAULT 1 COMMENT '难度等级：1-5',
    duration INT DEFAULT 15 COMMENT '演练时长(分钟)',
    scenario_type VARCHAR(50) COMMENT '场景类型：电信诈骗、网络诈骗等',
    scenario_content TEXT COMMENT '场景内容',
    options TEXT COMMENT '选项',
    correct_answer VARCHAR(255) COMMENT '正确答案',
    feedback TEXT COMMENT '反馈内容',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    KEY idx_status (status),
    KEY idx_scenario_type (scenario_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演练场景表';

-- 演练记录表
DROP TABLE IF EXISTS drill_record;
CREATE TABLE drill_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scenario_id BIGINT NOT NULL COMMENT '场景ID',
    scenario_name VARCHAR(200) COMMENT '场景名称',
    score INT COMMENT '得分',
    correct_rate INT COMMENT '正确率',
    duration INT COMMENT '演练时长(分钟)',
    answers TEXT COMMENT '答案',
    feedback TEXT COMMENT '反馈',
    status TINYINT DEFAULT 1 COMMENT '状态：1-完成 0-未完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    KEY idx_user_id (user_id),
    KEY idx_scenario_id (scenario_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演练记录表';

-- =====================================================
-- 五、举报相关表
-- =====================================================

-- 举报记录表
DROP TABLE IF EXISTS report_record;
CREATE TABLE report_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报ID',
    user_id BIGINT NOT NULL COMMENT '举报用户ID',
    username VARCHAR(50) NOT NULL COMMENT '举报用户名称',
    report_type TINYINT NOT NULL COMMENT '举报类型：1-虚假信息，2-诈骗行为，3-不良内容，4-其他',
    target_id BIGINT NOT NULL COMMENT '举报对象ID',
    target_type TINYINT NOT NULL COMMENT '举报对象类型：1-用户，2-案例，3-评论，4-其他',
    report_content TEXT NOT NULL COMMENT '举报内容',
    evidence TEXT COMMENT '举报证据（JSON格式）',
    handle_status TINYINT NOT NULL DEFAULT 1 COMMENT '处理状态：1-待处理，2-已处理，3-已驳回',
    handle_result TEXT COMMENT '处理结果',
    handler VARCHAR(50) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    reward_points INT NOT NULL DEFAULT 0 COMMENT '积分奖励',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-异常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_user_id (user_id),
    KEY idx_report_type (report_type),
    KEY idx_target_id (target_id),
    KEY idx_target_type (target_type),
    KEY idx_handle_status (handle_status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报记录表';

-- 预警警报表
DROP TABLE IF EXISTS warning_alert;
CREATE TABLE warning_alert (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    risk_level TINYINT NOT NULL DEFAULT 1 COMMENT '风险等级：1-高风险 2-中风险 3-低风险',
    warning_type TINYINT NOT NULL DEFAULT 1 COMMENT '预警类型：1-电信诈骗 2-网络诈骗 3-校园贷 4-兼职诈骗',
    content VARCHAR(500) NOT NULL COMMENT '预警内容',
    risk_score INT NOT NULL DEFAULT 0 COMMENT '风险分数 0-100',
    analysis TEXT COMMENT '风险分析',
    suggestion TEXT COMMENT '建议措施',
    related_user_id BIGINT COMMENT '相关用户ID',
    related_user_name VARCHAR(50) COMMENT '相关用户名',
    related_knowledge VARCHAR(500) COMMENT '相关知识标签（逗号分隔）',
    source TINYINT NOT NULL DEFAULT 1 COMMENT '预警来源：1-系统自动 2-人工上报',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0-待处理 1-已处理 2-误报',
    process_result VARCHAR(500) COMMENT '处理结果',
    processed_by BIGINT COMMENT '处理人ID',
    processed_at DATETIME COMMENT '处理时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    INDEX idx_risk_level (risk_level),
    INDEX idx_warning_type (warning_type),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    INDEX idx_related_user (related_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能预警警报表';

-- 外部反诈预警表
DROP TABLE IF EXISTS external_warning;
CREATE TABLE external_warning (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '预警ID',
    title VARCHAR(200) NOT NULL COMMENT '预警标题',
    content TEXT NOT NULL COMMENT '预警内容',
    source VARCHAR(50) NOT NULL COMMENT '预警来源：公安部刑侦局、国家反诈中心、12381预警系统等',
    source_type VARCHAR(20) DEFAULT 'official' COMMENT '来源类型：official-官方、school-校园、local-地方',
    external_id VARCHAR(100) COMMENT '外部API的原始ID，用于防重复同步',
    warning_type TINYINT NOT NULL DEFAULT 1 COMMENT '预警类型：1-电信诈骗，2-网络诈骗，3-金融诈骗，4-其他',
    level TINYINT DEFAULT 1 COMMENT '预警等级：1-低，2-中，3-高',
    publish_time DATETIME NOT NULL COMMENT '官方发布时间',
    sync_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '同步到本系统的时间',
    url VARCHAR(500) COMMENT '原始链接',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-有效，2-无效',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    share_count INT DEFAULT 0 COMMENT '分享次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    INDEX idx_source (source),
    INDEX idx_warning_type (warning_type),
    INDEX idx_level (level),
    INDEX idx_publish_time (publish_time),
    INDEX idx_sync_time (sync_time),
    INDEX idx_external_id (external_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外部反诈预警表';

-- 校园预警信息表
DROP TABLE IF EXISTS warning_info;
CREATE TABLE warning_info (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '预警ID',
    title VARCHAR(200) NOT NULL COMMENT '预警标题',
    warning_level TINYINT NOT NULL DEFAULT 2 COMMENT '预警等级：1-低，2-中，3-高',
    fraud_type VARCHAR(50) COMMENT '诈骗类型',
    content TEXT NOT NULL COMMENT '预警内容',
    prevention_tips TEXT COMMENT '防范提示',
    source_type TINYINT DEFAULT 1 COMMENT '来源类型：1-举报生成，2-官方同步，3-手动创建',
    source_id BIGINT COMMENT '来源ID（举报ID或外部预警ID）',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人名称',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已下架',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    INDEX idx_warning_level (warning_level),
    INDEX idx_fraud_type (fraud_type),
    INDEX idx_source_type (source_type),
    INDEX idx_publisher_id (publisher_id),
    INDEX idx_status (status),
    INDEX idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园预警信息表';

-- 同步任务记录表
DROP TABLE IF EXISTS sync_task_record;
CREATE TABLE sync_task_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    source VARCHAR(50) NOT NULL COMMENT '同步来源',
    task_type VARCHAR(20) NOT NULL COMMENT '任务类型：auto-自动，manual-手动',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    sync_count INT DEFAULT 0 COMMENT '同步数量',
    success_count INT DEFAULT 0 COMMENT '成功数量',
    fail_count INT DEFAULT 0 COMMENT '失败数量',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-执行中，1-成功，2-失败',
    error_message TEXT COMMENT '错误信息',
    operator_id BIGINT COMMENT '操作人ID（手动同步时）',
    operator_name VARCHAR(50) COMMENT '操作人名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_source (source),
    INDEX idx_task_type (task_type),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='同步任务记录表';

-- =====================================================
-- 六、社区相关表
-- =====================================================

-- 社区帖子表
DROP TABLE IF EXISTS community_post;
CREATE TABLE community_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    title VARCHAR(200) NOT NULL COMMENT '帖子标题',
    content TEXT COMMENT '帖子内容',
    post_type TINYINT NOT NULL COMMENT '帖子类型：1-反诈知识，2-可疑信息，3-求助问答，4-经验分享，5-其他',
    images VARCHAR(500) COMMENT '帖子图片',
    videos VARCHAR(500) COMMENT '帖子视频',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    comment_count INT NOT NULL DEFAULT 0 COMMENT '评论数',
    share_count INT NOT NULL DEFAULT 0 COMMENT '分享数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-审核中，3-已下架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_user_id (user_id),
    KEY idx_post_type (post_type),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区帖子表';

-- 社区评论表
DROP TABLE IF EXISTS community_comment;
CREATE TABLE community_comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    post_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    content TEXT COMMENT '评论内容',
    parent_id BIGINT COMMENT '父评论ID',
    like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-审核中，3-已下架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_post_id (post_id),
    KEY idx_user_id (user_id),
    KEY idx_parent_id (parent_id),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区评论表';

-- =====================================================
-- 七、通知相关表
-- =====================================================

-- 通知表
DROP TABLE IF EXISTS notification;
CREATE TABLE notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '通知类型：1-系统通知，2-学习通知，3-演练通知，4-举报通知，5-风险通知，6-其他',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    method TINYINT NOT NULL DEFAULT 1 COMMENT '通知方式：1-站内信，2-短信，3-邮件，4-微信',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '发送状态：1-待发送，2-已发送，3-发送失败',
    read_status TINYINT NOT NULL DEFAULT 1 COMMENT '阅读状态：1-未读，2-已读',
    send_time DATETIME COMMENT '发送时间',
    read_time DATETIME COMMENT '阅读时间',
    failure_reason VARCHAR(200) COMMENT '失败原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_method (method),
    KEY idx_status (status),
    KEY idx_read_status (read_status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- =====================================================
-- 八、积分相关表
-- =====================================================

-- 积分记录表
DROP TABLE IF EXISTS points_record;
CREATE TABLE points_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    points INT NOT NULL COMMENT '积分变动',
    type TINYINT COMMENT '类型：1-获取 2-消耗',
    source VARCHAR(50) COMMENT '来源',
    source_id BIGINT COMMENT '来源ID',
    description VARCHAR(200) COMMENT '描述',
    balance_after INT COMMENT '变动后余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- =====================================================
-- 九、打卡相关表
-- =====================================================

-- 打卡记录表
DROP TABLE IF EXISTS checkin_record;
CREATE TABLE checkin_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '打卡ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    checkin_type TINYINT NOT NULL COMMENT '打卡类型：1-每日打卡，2-学习打卡',
    checkin_date DATETIME NOT NULL COMMENT '打卡日期',
    checkin_time DATETIME NOT NULL COMMENT '打卡时间',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '打卡状态：1-成功，2-失败',
    location VARCHAR(200) COMMENT '打卡地点（可选）',
    ip_address VARCHAR(50) COMMENT '打卡IP',
    consecutive_days INT NOT NULL DEFAULT 0 COMMENT '连续打卡天数',
    points INT NOT NULL DEFAULT 0 COMMENT '获得积分',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_checkin_date (checkin_date),
    KEY idx_checkin_type (checkin_type),
    KEY idx_user_checkin_date (user_id, checkin_date),
    UNIQUE KEY uk_user_checkin_type_date (user_id, checkin_type, DATE(checkin_date))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- =====================================================
-- 十、日志相关表
-- =====================================================

-- 操作审计日志表
DROP TABLE IF EXISTS audit_log;
CREATE TABLE audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作人ID',
    username VARCHAR(50) COMMENT '操作人名称',
    operation_type TINYINT NOT NULL COMMENT '操作类型：1-登录，2-登出，3-新增，4-修改，5-删除，6-查询，7-其他',
    module VARCHAR(100) NOT NULL COMMENT '操作模块',
    operation_content TEXT NOT NULL COMMENT '操作内容',
    operation_result TINYINT NOT NULL COMMENT '操作结果：1-成功，2-失败',
    error_message TEXT COMMENT '错误信息',
    ip_address VARCHAR(50) COMMENT '操作IP',
    operation_time DATETIME NOT NULL COMMENT '操作时间',
    browser_info VARCHAR(200) COMMENT '浏览器信息',
    device_info VARCHAR(200) COMMENT '设备信息',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-异常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_user_id (user_id),
    KEY idx_operation_type (operation_type),
    KEY idx_module (module),
    KEY idx_operation_result (operation_result),
    KEY idx_operation_time (operation_time),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志表';

-- =====================================================
-- 十一、反馈相关表
-- =====================================================

-- 用户反馈表
DROP TABLE IF EXISTS feedback;
CREATE TABLE feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '反馈ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    type VARCHAR(50) COMMENT '反馈类型',
    title VARCHAR(200) COMMENT '反馈标题',
    content TEXT COMMENT '反馈内容',
    contact VARCHAR(100) COMMENT '联系方式',
    images VARCHAR(500) COMMENT '图片',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-待处理，2-处理中，3-已处理',
    handler VARCHAR(50) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    handle_result TEXT COMMENT '处理结果',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- =====================================================
-- 十二、活动相关表
-- =====================================================

-- 活动表
DROP TABLE IF EXISTS activity_info;
CREATE TABLE activity_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    activity_name VARCHAR(200) NOT NULL COMMENT '活动名称',
    activity_type TINYINT DEFAULT 1 COMMENT '活动类型：1-征文比赛 2-短视频 3-知识竞赛 4-讲座',
    cover_image VARCHAR(255) COMMENT '封面图',
    description TEXT COMMENT '活动描述',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    max_participants INT COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    points_reward INT COMMENT '参与积分奖励',
    status TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-报名中 2-进行中 3-已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 活动报名表
DROP TABLE IF EXISTS activity_registration;
CREATE TABLE activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-待审核 1-已通过',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- =====================================================
-- 十三、学习相关表
-- =====================================================

-- 学习记录表
DROP TABLE IF EXISTS study_record;
CREATE TABLE study_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    knowledge_id BIGINT NOT NULL COMMENT '知识ID',
    study_duration INT DEFAULT 0 COMMENT '学习时长(秒)',
    progress TINYINT DEFAULT 0 COMMENT '学习进度(%)',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成',
    last_study_time DATETIME COMMENT '最后学习时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_knowledge (user_id, knowledge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表';

-- 用户收藏表
DROP TABLE IF EXISTS user_collection;
CREATE TABLE user_collection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    target_id BIGINT NOT NULL COMMENT '目标ID',
    target_type TINYINT DEFAULT 1 COMMENT '目标类型：1-知识 2-视频 3-案例',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_target (user_id, target_id, target_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 用户能力水平表
DROP TABLE IF EXISTS user_ability;
CREATE TABLE user_ability (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    overall_ability INT DEFAULT 50 COMMENT '综合能力水平：0-100',
    knowledge_mastery INT DEFAULT 50 COMMENT '知识掌握程度：0-100',
    test_performance INT DEFAULT 50 COMMENT '测试表现：0-100',
    adaptive_level TINYINT DEFAULT 1 COMMENT '自适应等级：1-5',
    last_test_time DATETIME COMMENT '上次测试时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    UNIQUE KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户能力水平表';

-- =====================================================
-- 十四、案例相关表
-- =====================================================

-- 案例表
DROP TABLE IF EXISTS case_info;
CREATE TABLE case_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '案例ID',
    case_title VARCHAR(200) NOT NULL COMMENT '案例标题',
    case_type VARCHAR(50) COMMENT '案例类型',
    fraud_type VARCHAR(50) COMMENT '诈骗类型',
    case_level TINYINT DEFAULT 1 COMMENT '案例等级：1-简单，2-中等，3-复杂',
    case_summary TEXT COMMENT '案例摘要',
    case_content TEXT COMMENT '案例内容',
    case_result TEXT COMMENT '案例结果',
    prevention_tips TEXT COMMENT '防范提示',
    cover_image VARCHAR(255) COMMENT '封面图片',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    collect_count INT DEFAULT 0 COMMENT '收藏数',
    share_count INT DEFAULT 0 COMMENT '分享数',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    KEY idx_case_type (case_type),
    KEY idx_fraud_type (fraud_type),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案例表';

-- 诈骗话术模板表
DROP TABLE IF EXISTS fraud_script;
CREATE TABLE fraud_script (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '话术ID',
    script_title VARCHAR(200) NOT NULL COMMENT '话术标题',
    script_content TEXT COMMENT '话术内容（真实诈骗场景描述）',
    fraud_type VARCHAR(50) NOT NULL COMMENT '诈骗类型：TELEPHONE/NETWORK/SMS/INVESTMENT/RELATIONSHIP/FINANCE/OFFLINE',
    target_group VARCHAR(200) COMMENT '目标人群',
    common_responses TEXT COMMENT '常见回应话术',
    warning_signs TEXT COMMENT '预警特征',
    prevention_tips TEXT COMMENT '防范提示',
    source VARCHAR(100) COMMENT '信息来源',
    version VARCHAR(20) COMMENT '版本号',
    is_verified TINYINT DEFAULT 1 COMMENT '是否验证：0-未验证 1-已验证',
    usage_count INT DEFAULT 0 COMMENT '使用次数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    KEY idx_fraud_type (fraud_type),
    KEY idx_target_group (target_group),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诈骗话术模板表';

-- =====================================================
-- 初始化测试数据
-- =====================================================

-- 插入默认管理员账号 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, role_id, status, points, level, department_id) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '系统管理员', 5, 1, 0, 1, NULL),
('manager', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '平台管理员', 3, 1, 0, 1, NULL),
('student1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '张三', 1, 1, 100, 2, 1),
('student2', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '李小红', 1, 1, 150, 3, 2),
('student3', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '王大力', 1, 1, 80, 2, 3),
('teacher1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '李老师', 2, 1, 200, 3, 1),
('teacher2', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '张教授', 2, 1, 300, 4, 2),
('expert1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '王专家', 4, 1, 500, 4, NULL);

-- 插入知识分类
INSERT INTO knowledge_category (category_name, parent_id, level, sort_order) VALUES
('电信诈骗', 0, 1, 1),
('网络诈骗', 0, 1, 2),
('校园贷诈骗', 0, 1, 3),
('兼职诈骗', 0, 1, 4),
('冒充诈骗', 0, 1, 5),
('投资理财诈骗', 0, 1, 6),
('其他类型', 0, 1, 7);

-- 插入院系
INSERT INTO department_info (department_name, sort_order) VALUES
('计算机科学与技术学院', 1),
('经济管理学院', 2),
('人文学院', 3),
('外国语学院', 4),
('理学院', 5);

-- 插入班级
INSERT INTO class_info (class_name, class_code, teacher_id, teacher_name, status) VALUES
('计算机科学与技术1班', 'CS202301', 4, '李老师', 1),
('计算机科学与技术2班', 'CS202302', 4, '李老师', 1),
('软件工程1班', 'SE202301', 4, '李老师', 1),
('财务管理1班', 'FM202301', 4, '李老师', 1),
('市场营销1班', 'MM202301', 4, '李老师', 1);

-- 插入示例知识内容
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time) VALUES
('冒充公检法诈骗案例分析', 1, 1, '详细分析冒充公检法诈骗的常见手法和防范措施', '<h2>什么是冒充公检法诈骗</h2><p>冒充公检法诈骗是指骗子冒充公安、检察院、法院等机关工作人员...</p>', '王专家', 2356, 128, 56, 1, 1, 1, 1, NOW()),
('网络兼职刷单诈骗防范指南', 4, 1, '揭露网络兼职刷单诈骗的真实套路', '<h2>刷单诈骗的常见套路</h2><p>刷单诈骗是目前最常见的网络诈骗之一...</p>', '李老师', 1892, 98, 45, 1, 1, 1, 1, NOW()),
('校园贷陷阱识别指南', 3, 1, '教你识别校园贷的各种隐藏陷阱', '<h2>校园贷的危害</h2><p>校园贷往往以低门槛、快速放款为诱饵...</p>', '王专家', 3210, 156, 78, 1, 1, 1, 1, NOW()),
('杀猪盘诈骗防范指南', 5, 1, '深度剖析杀猪盘诈骗的完整套路与识别方法', '<h2>什么是杀猪盘</h2><p>杀猪盘是一种基于网络交友的诈骗方式，骗子通过建立情感信任后诱导投资或转账...</p>', '王专家', 2890, 178, 92, 1, 1, 1, 1, NOW()),
('虚假投资理财诈骗识别', 6, 1, '教你识别虚假投资理财平台的骗术', '<h2>虚假投资理财的特征</h2><p>虚假投资理财平台通常以高收益、低风险为诱饵...</p>', '李老师', 3456, 203, 115, 1, 1, 1, 1, NOW()),
('冒充客服退款诈骗防范', 2, 1, '揭秘冒充电商客服退款诈骗的全流程', '<h2>冒充客服退款诈骗</h2><p>骗子通过非法获取购物信息，冒充电商客服以退款为由实施诈骗...</p>', '王专家', 2567, 145, 78, 1, 1, 1, 1, NOW()),
('个人信息保护指南', 7, 1, '如何在网络时代保护好自己的个人信息', '<h2>个人信息保护</h2><p>个人信息泄露是各类诈骗的源头，学会保护个人信息至关重要...</p>', '张教授', 4123, 298, 167, 1, 1, 1, 1, NOW());

-- 插入示例题目
INSERT INTO test_question (question_type, content, options, answer, analysis, difficulty, score) VALUES
(1, '接到自称是公安机关的电话，说你涉嫌洗钱，需要将资金转入"安全账户"，你应该？', 
'["A. 立即挂断电话", "B. 按照对方指示转账", "C. 提供个人信息", "D. 询问对方警号"]', 
'A', '公安机关不会通过电话要求转账，这是典型的冒充公检法诈骗', 2, 10),
(1, '在网上看到兼职刷单广告，声称"日赚百元、无需押金"，你应该？', 
'["A. 立即联系对方开始刷单", "B. 不理会，这是诈骗", "C. 先试试看，投少量资金", "D. 分享给朋友一起做"]', 
'B', '刷单是违法行为，且绝大多数刷单广告都是诈骗', 1, 10),
(3, '校园贷只要按时还款就不会有问题。', 
'["A. 对", "B. 错"]', 
'B', '校园贷往往存在高利贷、暴力催收等风险，即使按时还款也可能陷入债务陷阱', 1, 5),
(1, '在网络交友中，对方声称有内部消息带你投资赚钱，你应该？',
'["A. 完全相信并立即转账", "B. 谨慎核实对方身份", "C. 先小额尝试", "D. 推荐给朋友一起赚钱"]',
'B', '网络交友中的投资诱导很可能是杀猪盘诈骗，应保持警惕', 3, 10),
(1, '收到自称银行客服的短信，说你的账户存在风险需要点击链接核实，你应该？',
'["A. 立即点击链接操作", "B. 拨打银行官方客服核实", "C. 回复短信询问", "D. 直接忽略"]',
'B', '钓鱼短信会模仿银行官方短信，应通过官方渠道核实', 2, 10),
(2, '以下哪些是杀猪盘诈骗的特征？',
'["A. 通过网络交友建立感情", "B. 诱导投资或转账", "C. 存在"养猪"和"杀猪"阶段", "D. 以上都是"]',
'D', '杀猪盘诈骗通常经历建立感情、诱导投资、最后诈骗三个阶段', 3, 15),
(1, '朋友突然在QQ上向你借钱，声称自己出了车祸急需手术费，你应该？',
'["A. 立即转账帮助朋友", "B. 通过电话或视频核实后再决定", "C. 转账一半表示心意", "D. 询问其他共同好友"]',
'B', '盗取QQ账号冒充好友诈骗很常见，务必核实身份', 1, 10),
(3, '正规投资理财平台的收益通常不会明显高于市场平均水平。',
'["A. 对", "B. 错"]',
'A', '高收益必然伴随高风险，明显过高的收益很可能是诈骗', 1, 5),
(1, '校园贷平台声称"无息贷款、低门槛"，你应该？',
'["A. 相信并立即申请", "B. 了解是否有隐藏费用", "C. 先借少量试试", "D. 邀请同学一起申请"]',
'B', '校园贷往往存在砍头息、高额违约金等陷阱', 2, 10),
(2, '以下哪些行为可以有效预防电信诈骗？',
'["A. 不轻信陌生来电", "B. 不随意点击不明链接", "C. 不向陌生人转账", "D. 以上都是"]',
'D', '预防电信诈骗需要多方面警惕，不能仅靠单一措施', 1, 10),
(1, '收到微信好友发来的二维码，说是扫码可以领取红包，你应该？',
'["A. 直接扫码领取", "B. 先电话确认好友身份", "C. 转发给更多人领取", "D. 不理会可疑二维码"]',
'B', '微信账号可能被盗，应先确认好友身份', 2, 10),
(3, '只要不贪小便宜，就不会上当受骗。',
'["A. 对", "B. 错"]',
'B', '诈骗手段不断翻新，即使不贪小便宜也可能被骗，如杀猪盘、冒充公检法等', 2, 5),
(1, '在网上看到"零抵押、秒放款"的贷款广告，你应该？',
'["A. 立即申请", "B. 警惕可能是诈骗", "C. 先试试能不能提现", "D. 分享给需要的朋友"]',
'B', '正规贷款需要审核，不存在"零抵押秒放款"的情况', 2, 10),
(1, '你收到一封邮件，说你中了大奖需要先交手续费才能领奖，你应该？',
'["A. 高兴地交手续费", "B. 直接删除邮件", "C. 回复询问更多信息", "D. 把好消息告诉朋友"]',
'B', '中奖诈骗是常见的网络诈骗形式，正规中奖不会要求先交费用', 1, 10);

-- 插入预警信息
INSERT INTO warning_alert (risk_level, warning_type, content, risk_score, analysis, suggestion, related_user_name, related_knowledge, status, create_time) VALUES
(1, 1, '检测到可疑电信诈骗电话，号码为138****5678', 85, '系统检测到该电话号码与已知诈骗号码特征匹配', '1. 立即联系相关用户，告知风险\n2. 建议用户不要接听该号码', '张三', '电信诈骗防范指南', 0, NOW()),
(1, 2, '检测到可疑钓鱼网站链接，域名类似于银行官网', 92, '该链接使用与正规银行高度相似的域名', '1. 立即通知相关用户\n2. 建议用户修改银行密码', '李四', '钓鱼网站识别', 0, NOW()),
(2, 3, '检测到可疑校园贷短信推广', 65, '检测到向用户发送校园贷推广短信', '1. 提醒用户警惕校园贷陷阱\n2. 推送正规金融知识', '王五', '校园贷危害', 0, NOW()),
(1, 2, '近期高发：虚假投资理财平台诈骗', 88, '监测到多个虚假投资理财平台正在活跃，声称"高收益、零风险"', '1. 加强反诈宣传\n2. 提醒用户选择正规投资渠道\n3. 推送投资理财防骗指南', '张小红', '虚假投资理财诈骗识别', 0, NOW()),
(2, 1, '近期高发：杀猪盘网络交友诈骗', 78, '监测到针对单身人士的网络交友诈骗活动增加', '1. 推送杀猪盘防范指南\n2. 提醒用户警惕网络交友中的投资诱导', '王大力', '杀猪盘诈骗防范指南', 0, NOW()),
(2, 4, '近期高发：刷单返利兼职诈骗', 82, '监测到针对学生群体的刷单诈骗活动频繁', '1. 提醒学生群体警惕刷单兼职\n2. 推送反诈宣传材料', '李小红', '网络兼职刷单诈骗防范指南', 0, NOW()),
(3, 2, '检测到可疑购物退款诈骗电话', 55, '骗子冒充电商客服，以退款为由实施诈骗', '1. 提醒用户正规电商不会主动电话退款\n2. 推送客服退款诈骗防范知识', '张教授', '冒充客服退款诈骗防范', 0, NOW());

-- 插入演练场景
INSERT INTO drill_scenario (scenario_name, scenario_desc, difficulty, duration, scenario_type, status) VALUES
('电信诈骗演练', '模拟接到冒充公检法的电话，学习如何识别和应对', 1, 15, '电信诈骗', 1),
('网络诈骗演练', '模拟网购诈骗场景，学习如何保护个人信息', 2, 20, '网络诈骗', 1),
('短信诈骗演练', '模拟收到钓鱼短信，学习如何辨别真伪', 3, 15, '短信诈骗', 1),
('综合反诈演练', '多种诈骗场景混合，全面提升应对能力', 4, 30, '综合诈骗', 1);

-- 插入活动
INSERT INTO activity_info (activity_name, activity_type, description, start_time, end_time, max_participants, points_reward, status) VALUES
('反诈知识竞赛', 3, '参与知识竞赛，测试你的反诈能力', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY), 500, 50, 1),
('反诈短视频大赛', 2, '拍摄反诈短视频，传播反诈知识', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY), 200, 100, 1),
('线下反诈讲座', 4, '专家现场讲解反诈知识', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), 100, 30, 1);

-- 插入诈骗话术模板数据
INSERT INTO fraud_script (script_title, script_content, fraud_type, target_group, common_responses, warning_signs, prevention_tips, source, version, is_verified, usage_count, status) VALUES
('冒充公检法话术模板', 
'场景描述：骗子通常会冒充公安局、检察院、法院等国家机关工作人员打电话给受害者，声称其涉嫌洗钱、非法出入境、信用卡透支、医保卡被盗用等，要求受害者配合调查。<br><br>典型话术流程：<br>1. 开头：您好，请问是XXX吗？我是XX市公安局刑警支队的民警XXX，警号XXXXXX。<br>2. 制造恐慌：您的身份证名下涉嫌一起非法洗钱案件，涉及金额达200万元，现在需要您配合调查。<br>3. 恐吓威胁：如果您不配合，您的所有银行账户将被冻结，而且您可能会被逮捕判刑。<br>4. 要求保密：为了案件保密，请不要告诉任何人，也不要接听其他电话。<br>5. 诱导转账：为了证明您的清白，请将您的资金转入我们的"安全账户"进行核查。<br>6. 持续施压：您的案件非常紧急，如果不立即处理，后果自负。',
'TELEPHONE', 
'普通市民、中老年人、在校大学生', 
'什么？我没有参与任何违法活动，你们是不是搞错了？\n请问有什么证据？\n好的，我配合调查，请说需要怎么做。\n请问我可以咨询一下律师吗？',
'1. 来电显示为+86、00开头的境外号码\n2. 对方使用严厉、命令式的语气\n3. 声称你涉嫌严重犯罪，要求立即处理\n4. 要求将钱转入"安全账户"\n5. 要求保密，不让告诉家人朋友\n6. 威胁冻结账户或逮捕判刑',
'1. 公检法机关不会通过电话办理案件\n2. 绝对不会要求转账到任何安全账户\n3. 不会使用电话录音进行"笔录"\n4. 不会通过微信、QQ等方式发送"通缉令"\n5. 如有疑问，拨打110或直接到当地派出所咨询',
'公安部反诈中心', '1.0', 1, 156, 1),

('刷单返利话术模板',
'场景描述：骗子在网络平台发布刷单兼职信息，以"动动手指、日赚百元"为诱饵，吸引受害者加入刷单返利群。先让受害者刷几单小额商品并及时返款赚取信任，随后以高额佣金为诱饵，引诱受害者投入更多资金。<br><br>典型话术流程：<br>1. 诱饵：您好，我们是XX电商平台官方合作刷单团队，一单一结，日赚200-500元，无需押金，轻松上手。<br>2. 入门：亲，第一单任务很简单，只需要购买100元的商品，佣金8元，马上返108元给您。<br>3. 建立信任：恭喜您完成任务！本金和佣金已返还，请查收。（受害者获得小额返利）<br>4. 引诱加大投入：您的信誉良好，现在有高佣金任务，500元返80元，1000元返150元，要做吗？<br>5. 套牢：您已做了连续任务，需要完成5单才能统一返款，现在不能退款。<br>6. 威胁：任务超时导致账户冻结，需要充值才能解冻，否则之前的钱都拿不回来。',
'NETWORK',
'学生、宝妈、待业人员、想兼职赚钱的人群',
'这个刷单是违法的吧？\n我不做了，请把我的本金退回来。\n为什么不能退款？我有急用。',
'1. 声称"日赚百元"、"动动手指"等轻松赚钱\n2. 第一单通常金额很小且会及时返款\n3. 后期任务金额越来越大\n4. 出现"连环单"、"任务超时"等借口\n5. 以"账户冻结"威胁继续充值',
'1. 刷单本身就是违法行为，兼职刷单也是诈骗\n2. 任何正规平台都不会通过刷单返利\n3. 不要轻信"无押金、轻松赚钱"的兼职\n4. 发现被骗后及时报警，不要继续转账',
'国家反诈中心', '1.0', 1, 234, 1),

('冒充客服退款话术模板',
'场景描述：骗子通过非法渠道获取受害者的购物信息，冒充电商平台或快递公司客服，声称受害者购买的商品存在质量问题、丢失或成为海关扣押物品，要给受害者办理退款、理赔，诱导受害者泄露银行卡信息或转账。<br><br>典型话术流程：<br>1. 报出信息：您好，请问您是XXX吗？您在X月X日购买的XX商品，快递单号XXXX，由于工作人员失误，您的订单被绑定为代理商，每月会自动扣款800元。<br>2. 制造恐慌：如果不取消，每月都会扣款，连续扣12个月，共9600元。<br>3. 诱导操作：为了帮您取消代理商绑定，需要您配合操作，把银行卡里的钱转到我们的"安全账户"，稍后会全部返还。<br>4. 屏幕共享：请您下载XX会议软件，开启屏幕共享，我来教您操作。<br>5. 验证码：请您把收到的验证码告诉我，我帮您输入。',
'SMS',
'网购消费者、经常网上购物的人群',
'什么？代理商？我没有申请过这个服务。\n请问我可以直接退货退款吗？\n为什么要转账？退款不应该直接打给我吗？',
'1. 能准确说出购物信息（商品、时间、快递单号）\n2. 声称商品有问题、丢失或被扣押\n3. 威胁会产生额外扣费\n4. 要求转账到"安全账户"或"指定账户"\n5. 要求下载屏幕共享软件\n6. 索要验证码',
'1. 正规客服不会主动打电话办理退款\n2. 不会要求转账或提供验证码\n3. 退款会直接原路返回，不会额外操作\n4. 如有疑问，登录电商平台官方APP核实',
'电商平台官方', '1.0', 1, 189, 1),

('校园贷话术模板',
'场景描述：针对在校大学生，骗子以"无抵押、秒放款、低利息"为诱饵，诱导学生贷款。一旦学生借了第一笔款，就会陷入高利贷、套路贷的陷阱，随后以"轰炸通讯录"、"威胁P图群发"等手段催债。<br><br>典型话术流程：<br>1. 诱骗入套：同学，我们是XX分期平台，额度高、利息低、无需抵押，凭学生证即可申请，额度3000-20000元。<br>2. 制造债务：您申请的是"砍头息"贷款，3000元借款实际到账2100元，7天后需还3000元。<br>3. 垒高债务：您已逾期，需要支付高额滞纳金和利息，不还的话利滚利会翻倍。<br>4. 暴力催收：今天不还钱就爆你通讯录，让你所有朋友都知道你借高利贷！<br>5. 威胁恐吓：把你的裸照、P图发给所有同学看你信不信？<br>6. 引诱续借：以贷养贷可以帮你渡过难关，只要再借一笔就能还清。',
'NETWORK',
'在校大学生、急需用钱的学生、攀比消费的学生',
'这个利息是怎么算的？\n我可以只借一小笔吗？\n我已经还了为什么还有催收电话？\n请问我可以不还吗？我没有钱。',
'1. 声称"无抵押、秒放款、低利息"\n2. 要求填写通讯录等敏感信息\n3. 贷款到账金额与申请金额不符\n4. 还款日期临近时平台失联\n5. 出现高额逾期费和暴力催收\n6. 以"裸照"或"P图"威胁',
'1. 远离校园贷，选择正规金融机构贷款\n2. 保护好个人信息和通讯录\n3. 遭遇暴力催收及时报警\n4. 不要以贷养贷，及时告知家长和学校\n5. 树立理性消费观念',
'教育部', '1.0', 1, 145, 1),

('杀猪盘话术模板',
'场景描述：骗子在社交平台、婚恋网站上寻找目标，通过建立"网恋"关系取得受害者信任后，诱导其参与虚假投资、博彩等，最终骗取钱财。<br><br>典型话术流程：<br>1. 包装身份：我是XX人，现在在XX做IT工作，离异/丧偶，一个人生活。偶尔发些高大上的生活照片。<br>2. 建立感情：每天早安晚安问候，关心你的生活，嘘寒问暖，让你觉得遇到了真爱。<br>3. 透露"内幕"：我发现一个投资平台的漏洞，我自己也赚了不少，现在带你一起赚钱。<br>4. 诱导投资：先让你小赚一笔，盈利了很开心。（实际是平台后台操控）<br>5. 加大投入：我看你今天又赚了，这个机会很难得，要不加大投入？我帮你分析。<br>6. 杀猪：平台突然维护，资金无法提现，客服说需要交"税费"才能解冻。\n7. 消失：交完费用后，对方再也联系不上，账户清零。',
'RELATIONSHIP',
'单身男女、离异人士、渴望感情的人群',
'真的吗？我对这个不太懂。\n这个平台安全吗？\n我暂时没有那么多钱。\n为什么突然提现不了？',
'1. 在正规婚恋平台认识，但很快转私聊\n2. 对方条件很好，但总找借口不见面\n3. 对方频繁提到"投资"、"赚钱"\n4. 发来不明链接或二维码让你注册\n5. 小额提现成功后诱骗加大投入\n6. 提现时要求交各种费用',
'1. 网络交友需谨慎，不要轻信陌生人\n2. 不要参与任何非正规平台的投资\n3. 发现对方总是回避见面要警惕\n4. 小心"内幕消息"、"平台漏洞"话术\n5. 发现被骗及时报警',
'民政部', '1.0', 1, 198, 1),

('冒充领导/熟人话术模板',
'场景描述：骗子通过盗取QQ、微信账号或手机通讯录，冒充受害者的领导、老师、熟人等，以急需用钱、帮忙转账等名义实施诈骗。<br><br>典型话术流程：<br>1. 盗取账号：骗子通过钓鱼网站或木马病毒盗取QQ/微信账号，向好友列表发送诈骗信息。<br>2. 伪装身份：我是XX，我的QQ/微信刚换了，这个是我的新号码。<br>3. 制造紧急：我在外面办事，现在急用钱，但转账限额了，你先帮我转一下，回头还你。<br>4. 伪造截图：这是我的转账截图，已经转给你了，可能有延迟，你先把钱转给我。<br>5. 持续施压：快点转给我吧，我很急，人家那边等着呢。<br>6. 骗取信任：钱先转过来，事情办完我请你吃饭。',
'TELEPHONE',
'职场人士、企业员工、学校师生',
'真的是你吗？你不是有我微信吗？\n我现在手头也不方便。\n你让其他人帮帮忙吧。\n我需要打电话确认一下。',
'1. 对方突然更换联系方式联系你\n2. 以"在外办事"、"急用钱"为由\n3. 声称转账有延迟，让你先垫付\n4. 不给你打电话核实的理由\n5. 语气急切，不断催促\n6. 声称"正在开会"、"信号不好"',
'1. 遇到领导、熟人突然换号要警惕\n2. 涉及金钱往来务必电话或视频核实\n3. 不要轻信转账截图\n4. 发现账号异常及时告知对方\n5. 发现被骗立即报警',
'公安厅', '1.0', 1, 167, 1),

('虚假投资理财话术模板',
'场景描述：骗子通过电话、网络等渠道，以"高收益、零风险、内部消息"为诱饵，诱导受害者参与虚假投资理财平台，先让受害者小赚尝甜头，等大额投入后直接卷款跑路。<br><br>典型话术流程：<br>1. 精准获客：您好，我是XX证券的客服王经理，我们有内幕消息股票，保证盈利30%以上。<br>2. 拉入群聊：您可以先加入我们的VIP交流群，群里有专业老师指导，免费的。<br>3. 课堂洗脑：每天有"老师"讲课，分享"战绩"，群里有很多"托儿"晒盈利截图。<br>4. 诱导开户：老师推荐的股票确实涨了，现在有个内部认购机会，需要开通专属账户。<br>5. 入金操作：先投入10万试试，老师会告诉你什么时候买、什么时候卖。<br>6. 小赚诱骗：第一笔投资果然盈利，你开始相信了。<br>7. 收割跑路：加大投入后，老师突然失联，平台无法登录。',
'FINANCE',
'投资者、退休老人、追求高收益的人群',
'这个投资回报率正常吗？\n我可以先提现看看吗？\n为什么今天突然登录不了了？\n你们平台有资质吗？',
'1. 声称"高收益、零风险、保本"\n2. 有"内幕消息"、"专业老师"指导\n3. 群里有人不断晒盈利截图（托儿）\n4. 初期投资确实能正常提现\n5. 提现需要缴纳"税费"、"保证金"\n6. 平台突然维护或无法登录',
'1. 警惕"高收益、零风险"的投资\n2. 选择有资质的正规金融机构\n3. 不要加入来路不明的投资群\n4. 小心"老师"推荐的陌生平台\n5. 发现被骗及时报警和投诉',
'银保监会', '1.0', 1, 212, 1),

('网络贷款话术模板',
'场景描述：针对急需用钱的人群，骗子在网络上发布"无抵押、秒放款"贷款广告，一旦受害者联系，就以"手续费"、"保证金"、"解冻费"等名义要求转账。<br><br>典型话术流程：<br>1. 广告引流：正规银行旗下产品，无抵押、无担保、秒放款，额度最高50万，先到先得！<br>2. 引导注册：请问您需要贷款多少？我帮您评估一下额度。请先下载我们的APP，填写个人信息。<br>3. 审核通过：恭喜您，审核通过额度10万元，但需要先支付1%的手续费才能放款。<br>4. 继续收费：您的银行卡号填错了一位，资金被冻结，需要交3000元解冻费。<br>5. 连环收费：解冻后需要验证还款能力，再交5000元保证金，放款后会一并返还。<br>6. 继续诈骗：您的信用评分不足，需要再交一笔提升评分，财务主管审批中...',
'NETWORK',
'急需用钱的人群、自由职业者、小微企业主',
'手续费是多少？\n为什么要交解冻费？\n我没有那么多钱，能不能少交点？\n我可以不贷了吗？钱我不要了。',
'1. 声称"无抵押、秒放款"\n2. 未审核就承诺高额度\n3. 要求先交各种费用（手续费、保证金）\n4. 银行卡号"填错"导致资金冻结\n5. 不断要求补充缴费\n6. 拒绝取消贷款',
'1. 选择银行等正规金融机构贷款\n2. 警惕"低门槛"贷款广告\n3. 正规贷款放款前不会收费\n4. 遇到收费要求立即停止\n5. 发现被骗及时报警',
'银保监会', '1.0', 1, 178, 1),

('冒充快递客服话术模板',
'场景描述：骗子冒充快递公司客服，声称受害者网购的快递丢失或损毁，要办理赔偿，诱导受害者泄露银行卡信息或转账。<br><br>典型话术流程：<br>1. 主动联系：您好，请问是XXX女士/先生吗？我是XX快递的客服，您的快递单号XXXX在运输过程中丢失了。<br>2. 表示歉意：非常抱歉给您带来不便，公司决定按相关规定给您办理赔偿，赔偿金额是商品价值的3倍。<br>3. 获取信息：为了方便退款，请您提供一下您的银行卡号和开户行信息。<br>4. 发送链接：请您点击我发送的链接，填写信息领取赔偿金。<br>5. 索要验证码：在办理过程中，系统会发送验证码，请您告诉我，我们核实后立即退款。<br>6. 盗刷账户：获得验证码后，对方便开始盗刷受害者银行卡。',
'SMS',
'网购消费者、经常收快递的人群',
'快递丢失了？请问是什么商品？\n赔偿的话应该联系卖家才对吧？\n为什么需要验证码？\n我可以自己去快递公司办理吗？',
'1. 能准确说出快递单号\n2. 主动提出"高额赔偿"\n3. 要求提供银行卡信息\n4. 发送来路不明的链接\n5. 索要验证码\n6. 声称不配合就无法赔偿',
'1. 快递丢失应由卖家联系快递公司理赔\n2. 不要点击陌生人发送的链接\n3. 不要向任何人透露验证码\n4. 退款会原路返回，不需要额外操作\n5. 如有疑问，直接联系快递公司官方客服',
'国家邮政局', '1.0', 1, 134, 1),

('虚假中奖话术模板',
'场景描述：骗子通过短信、邮件、网络弹窗等渠道，声称受害者中了某项大奖，需要缴纳"手续费"、"税费"、"保证金"等才能领取奖品。<br><br>典型话术流程：<br>1. 钓鱼信息：恭喜您！您的手机号码被抽中为本年度"XX活动"幸运用户，获得奖金188888元及苹果笔记本电脑一台！<br>2. 诱导联系：请在24小时内联系活动主办方领取，热线电话：400-XXX-XXXX，兑奖码：XXXX。<br>3. 核实身份：当您打电话过去，对方会核实您的身份，问您的姓名、身份证号、银行卡号。<br>4. 收取费用：恭喜您审核通过！但需要先缴纳20%的个人所得税和公证费，共计38000元。<br>5. 伪造通知：这是您中奖的公证书（伪造的），请放心缴纳费用，稍后奖金会连同奖品一起发放给您。<br>6. 继续收费：您好，由于跨行转账需要手续费，您还需要补交5000元。',
'SMS',
'普通市民、老年人、手机用户',
'我真的中奖了吗？请问是什么活动？\n为什么不直接从奖金里扣税？\n我可以先领一部分吗？\n请问我可以去现场领奖吗？',
'1. 未参与任何活动却收到中奖通知\n2. 奖品金额巨大（奖金188万等）\n3. 要求在24小时内回复（紧迫感）\n4. 需要先交"手续费"、"税费"\n5. 中奖信息来自短信、邮件\n6. 对方态度热情，不断催促',
'1. 天下没有免费的午餐\n2. 正规中奖不会要求先交费用\n3. 核实活动是否真实存在\n4. 不要向陌生人透露个人信息\n5. 发现被骗及时报警',
'市场监管部门', '1.0', 1, 156, 1);

-- =====================================================
-- 补充数据 - 新增用户（student4-student10, teacher3-teacher4, expert2）
-- =====================================================

INSERT INTO sys_user (username, password, real_name, role_id, status, points, level, department_id, class_id, phone, email, user_no, gender) VALUES
('student4', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '刘美玲', 1, 1, 120, 2, 1, 1, '13812340004', 'liumeiling@uni.edu.cn', '2023010104', 2),
('student5', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '陈建国', 1, 1, 95, 2, 2, 4, '13812340005', 'chenjianguo@uni.edu.cn', '2022010205', 1),
('student6', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '赵雪琴', 1, 1, 180, 3, 3, NULL, '13812340006', 'zhaoxueqin@uni.edu.cn', '2023010306', 2),
('student7', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '周宇航', 1, 1, 60, 1, 1, 2, '13812340007', 'zhouyuhang@uni.edu.cn', '2024010107', 1),
('student8', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '吴晓丽', 1, 1, 210, 3, 4, NULL, '13812340008', 'wuxiaoli@uni.edu.cn', '2022010408', 2),
('student9', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '郑浩然', 1, 1, 145, 2, 5, NULL, '13812340009', 'zhenghaoran@uni.edu.cn', '2023010509', 1),
('student10', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '孙思琪', 1, 1, 88, 2, 2, 4, '13812340010', 'sunsiqi@uni.edu.cn', '2023010210', 2),
('teacher3', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '黄志刚', 2, 1, 350, 4, 3, NULL, '13912340003', 'huangzhigang@uni.edu.cn', 'T202003', 1),
('teacher4', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '林秀英', 2, 1, 280, 3, 1, NULL, '13912340004', 'linxiuying@uni.edu.cn', 'T202004', 2),
('expert2', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '陈明华', 4, 1, 600, 5, NULL, NULL, '13712340002', 'chenminghua@uni.edu.cn', NULL, 1);

-- =====================================================
-- 补充知识内容 - 新增20篇反诈知识文章
-- =====================================================

INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
-- 冒充公检法诈骗（3篇）
('【深度解析】冒充公检法诈骗完整作案流程', 5, 1, '揭秘骗子如何一步步设局，让受害者深信不疑', '<h2>一、骗子如何获取你的信息</h2><p>骗子通过非法渠道购买个人信息，包括姓名、身份证号、手机号甚至家庭住址。这些信息让他们能够准确报出你的身份，建立初步信任。</p><h2>二、典型作案流程</h2><p>第一步：骗子使用改号软件拨打目标电话，显示为公检法机关的官方号码。第二步：自称是某公安局/检察院/法院工作人员，准确报出你的身份信息。第三步：声称你涉嫌某起严重案件，如洗钱、非法出入境、信用卡诈骗等。第四步：要求你配合调查，不能告诉任何人，包括家人。第五步：诱导你将资金转入所谓的"安全账户"进行核查。</p><h2>三、真实案例</h2><p>2024年3月，某高校教师张某接到自称"北京市公安局"的电话，对方准确报出其身份证号，称其涉嫌一起200万元的洗钱案。张某惊慌之下，按照对方指示，将自己的20万元存款转入"安全账户"，后发现被骗。</p><h2>四、防范要点</h2><p>记住：公检法机关不会通过电话办理案件，更不会要求转账！遇到此类电话，立即挂断，拨打110核实。</p>', '王专家', 4567, 234, 123, 1, 1, 1, 1, '2024-01-15 10:00:00', '冒充公检法,电信诈骗,防骗指南'),

('当你接到"警官"来电：冒充公检法诈骗的识别与应对', 5, 1, '手把手教你识别冒充公检法诈骗的六大破绽', '<h2>六大破绽识别冒充公检法诈骗</h2><p><strong>破绽一：来电显示异常</strong>。真警察用办公电话联系你，不会使用+86、00开头的境外号码或手机号码。</p><p><strong>破绽二：要求电话笔录</strong>。正规警方不会通过电话做笔录，更不会让你开启视频通话"做笔录"。</p><p><strong>破绽三：要求转账到安全账户</strong>。这是最明显的诈骗特征！公安机关绝对没有"安全账户"、"监管账户"，也不会要求公民转账。</p><p><strong>破绽四：威胁冻结资产</strong>。骗子常用"你的账户将被冻结"、"资产将被没收"等威胁手段，真警察会依法依规告知你相关权利。</p><p><strong>破绽五：要求保密</strong>。骗子会要求你不能告诉家人朋友，这是为了阻止你得到正确的建议和帮助。</p><p><strong>破绽六：出示"通缉令"</strong>。骗子会通过微信、QQ发送伪造的"通缉令"、"逮捕令"，真正的法律文书绝不会通过网络发送。</p><h2>正确做法</h2><p>遇到自称公检法机关的电话，不要慌张，立即挂断并拨打110报警，或直接到就近派出所咨询。</p>', '陈明华', 3890, 198, 87, 1, 1, 1, 1, '2024-02-20 14:30:00', '冒充公检法,识别技巧,反诈'),

('【紧急预警】近期冒充公检法诈骗高发，这些话术千万别信', 5, 1, '汇总最新冒充公检法诈骗话术，帮你识别陷阱', '<h2>最新诈骗话术汇总</h2><p><strong>话术1："你的护照涉嫌非法出入境"</strong>。骗子声称你的护照在某某海关有非法出入境记录，需要配合调查。</p><p><strong>话术2："你的医保卡被人冒用"</strong>。骗子声称你的医保卡在异地大量消费，涉嫌诈骗医保基金。</p><p><strong>话术3："你的银行卡涉嫌洗钱"</strong>。这是最常见的话术，骗子声称你的一张银行卡涉及洗钱案件。</p><p><strong>话术4："你的微信/QQ涉嫌发布违规信息"</strong>。骗子声称你的社交账号发布违规信息，要追究法律责任。</p><p><strong>话术5："你需要到某地配合调查"</strong>。骗子会要求你到某个偏僻地点"配合调查"，实际上是为了切断你与外界的联系。</p><h2>防骗提醒</h2><p>任何公检法机关都不会通过电话办案，不会要求你转账或汇款，不会通过网络发送法律文书。如有疑问，请直接拨打110报警。</p>', '王专家', 5234, 312, 156, 1, 1, 1, 1, '2024-03-10 09:00:00', '冒充公检法,预警,话术');

-- 刷单返利诈骗（3篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('刷单兼职的甜蜜陷阱：一位大学生的被骗经历', 4, 1, '真实案例讲述刷单返利诈骗的全过程', '<h2>案例回顾</h2><p>2024年2月，大学生李某在宿舍刷手机时，看到一条"兼职刷单，日赚200元"的广告。心动的她添加了对方QQ。</p><p><strong>第一天</strong>：对方发来一个链接，让她购买100元的商品。完成任务后，对方果然转来108元（本金+8元佣金）。李某觉得靠谱。</p><p><strong>第三天</strong>：对方说有更高佣金的任务，500元返80元。李某做了3单，成功拿到佣金240元。</p><p><strong>第五天</strong>：对方说有"连环任务"，需要连续做10单才能统一结算。李某先后投入8000元。</p><p><strong>第七天</strong>：李某发现无法提现，对方称"任务超时"需要再补做5单。李某意识到被骗，但已经损失8000元。</p><h2>诈骗特征</h2><p>前几单小额返利让你尝到甜头→诱导加大投入→以各种理由拒绝返款→继续要求转账→最终卷款跑路。</p><h2>防范建议</h2><p>刷单本身就是违法行为！任何刷单返利都是诈骗！不要轻信"动动手指就能赚钱"的兼职。</p>', '李老师', 6789, 456, 234, 1, 1, 1, 1, '2024-01-28 16:00:00', '刷单返利,兼职诈骗,大学生'),

('刷单诈骗套路大揭秘：为什么你总是"完成任务"后才能提现？', 4, 1, '深度分析刷单诈骗的技术手段和心理控制', '<h2>技术手段</h2><p><strong>虚假购物网站</strong>：骗子搭建的购物网站或APP，商品、订单都是虚假的，资金直接进入骗子账户。</p><p><strong>资金流转</strong>：受害者转给骗子→骗子转回部分作为"佣金"→继续诱骗更大金额→最后卷走全部。</p><p><strong>话术控制</strong>：骗子有一套完整的"撩人心法"，针对不同阶段的受害者有不同话术。</p><h2>心理控制</h2><p><strong>沉没成本</strong>：你已经投入了时间和金钱，不甘心就此放弃。</p><p><strong>损失厌恶</strong>：骗子强调"不完成任务就拿不回本金"，利用你对损失的恐惧。</p><p><strong>社会认同</strong>：群里的"托儿"不断晒单，让你觉得别人都赚到了。</p><h2>防骗要点</h2><p>刷单违法！不要贪图小利！发现被骗及时报警，不要继续转账！</p>', '陈明华', 4567, 289, 145, 1, 0, 1, 1, '2024-02-15 11:00:00', '刷单诈骗,套路,心理控制'),

('【重要提醒】刷单返利类诈骗为何盯上大学生群体？', 4, 1, '分析大学生成为刷单诈骗主要目标的原因', '<h2>为什么大学生容易被骗？</h2><p><strong>经济需求</strong>：大学生普遍经济压力较大，希望通过兼职赚取生活费。</p><p><strong>时间灵活</strong>：课余时间多，容易被"时间自由"的兼职吸引。</p><p><strong>社会经验不足</strong>：缺乏社会阅历，对诈骗手段了解不够。</p><p><strong>网络依赖</strong>：习惯在网络上寻找兼职信息，容易接触到诈骗广告。</p><p><strong>侥幸心理</strong>：觉得自己够聪明，不会被骗。</p><h2>真实数据</h2><p>根据反诈中心统计，刷单返利类诈骗受害者中，18-25岁年轻人占比超过40%，其中大学生群体占比最高。</p><h2>防骗建议</h2><p>寻找正规兼职渠道，如学校勤工俭学岗位、正规招聘网站等。任何声称"动动手指就能赚钱"的都是诈骗。</p>', '王专家', 3456, 178, 89, 1, 1, 1, 1, '2024-03-05 08:30:00', '刷单,大学生,防骗');

-- 冒充客服退款诈骗（2篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('"客服"主动退款？小心退款变贷款！', 2, 1, '揭秘冒充电商客服退款诈骗的新变种', '<h2>新型诈骗手法</h2><p>传统客服退款诈骗是让你转账，而新变种是让你"贷款"给对方！</p><p><strong>第一步</strong>：骗子准确说出你的购物信息，声称商品有问题可以退款。</p><p><strong>第二步</strong>：称退款已到账，让你查看"备用金"或"信用额度"。</p><p><strong>第三步</strong>：声称你多拿了钱，需要把多余的钱"退回去"，实际上是让你贷款转给对方。</p><p><strong>第四步</strong>：你还以为自己赚了，实际上是在各大平台贷款了一两万。</p><h2>真实案例</h2><p>2024年4月，刘同学接到"淘宝客服"电话，称其购买的化妆品有质量问题可退款300元。对方称已退款500元，让刘同学退回多收的200元。刘同学查看支付宝发现确实多了500元（其实是骗子指导她在贷款平台借的），于是转了200给对方。两天后，刘同学收到贷款平台催款通知，这才发现被骗500元贷款。</p><h2>防骗要点</h2><p>正规退款原路返回，不会要求你先转账！不要轻信"备用金"、"信用额度"等说辞！</p>', '李老师', 4567, 234, 112, 1, 1, 1, 1, '2024-04-12 10:00:00', '冒充客服,退款诈骗,新骗术'),

('警惕！这些"客服"话术正在掏空你的钱包', 2, 1, '汇总最新冒充电商客服诈骗话术', '<h2>常见客服诈骗话术</h2><p><strong>话术1："您的订单异常，需要退款"</strong>。骗子声称你的订单异常、支付失败等，要求你配合退款操作。</p><p><strong>话术2："快递在运输中丢失，我们双倍赔偿"</strong>。利用你对快递的关心，诱导你提供银行卡信息。</p><p><strong>话术3："您被设置为铂金会员，需要取消"</strong>。声称你不小心成为了收费会员，每月扣款，必须立即取消。</p><p><strong>话术4："系统故障，多收了您的钱"</strong>。利用你占便宜的心理，诱导你转账"退回"多收的款项。</p><p><strong>话术5："下载XX会议APP，我来教您操作"</strong>。骗子通过屏幕共享软件，实时看到你的操作和密码。</p><h2>防骗提示</h2><p>遇到客服电话，直接挂断，登录官方APP或官网核实。正规客服不会主动索要验证码、不会要求转账！</p>', '陈明华', 3890, 198, 98, 0, 1, 1, 1, '2024-05-08 14:00:00', '冒充客服,话术,防骗'),

-- 校园贷诈骗（2篇）
('校园贷的七宗罪：一位借贷大学生的血泪控诉', 3, 1, '真实讲述校园贷如何一步步毁掉一个人的生活', '<h2>第一宗罪：低息诱惑</h2><p>"月息只要0.99%"、"日息万分之一"……这些看似很低利率的背后，是年化超过20%甚至30%的高利贷。</p><h2>第二宗罪：砍头息</h2><p>借款3000元，实际到账只有2100元，另外900元被当作"服务费"直接扣除。</p><h2>第三宗罪：暴力催收</h2><p>逾期后，你会收到无数骚扰电话、威胁短信。催收人员会轰炸你的通讯录，让你的家人朋友都知道你借了钱。</p><h2>第四宗罪：高额违约金</h2><p>合同里藏着各种违约金条款，逾期一天可能就要支付借款金额10%的违约金。</p><h2>第五宗罪：以贷养贷</h2><p>还不上钱怎么办？平台会推荐你去另一个平台借款，形成恶性循环，债务越滚越大。</p><h2>第六宗罪：隐私泄露</h2><p>申请时填写的通讯录、相册等信息，都可能被用来威胁你。</p><h2>第七宗罪：毁掉未来</h2><p>校园贷逾期会影响个人征信，甚至被人起诉，最终被列入失信被执行人名单。</p><h2>警示</h2><p>远离校园贷！有困难找家长、学校或正规金融机构！</p>', '王专家', 8901, 567, 289, 1, 1, 1, 1, '2024-01-10 09:00:00', '校园贷,高利贷,大学生'),

('如何帮助身边陷入校园贷的同学？', 3, 1, '提供发现、帮助陷入校园贷同学的方法', '<h2>识别信号</h2><p><strong>经济异常</strong>：经常借钱、不时哭穷、生活费突然增加。</p><p><strong>行为异常</strong>：频繁接听神秘电话、躲着人使用手机、情绪不稳定。</p><p><strong>社交异常</strong>：突然疏远朋友、经常不在宿舍、神情恍惚。</p><h2>如何帮助</h2><p><strong>Step 1：主动关心</strong>。找一个私密、安静的环境，以朋友的身份表达关心。</p><p><strong>Step 2：了解情况</strong>。耐心倾听，了解借款金额、利率、还款期限等具体情况。</p><p><strong>Step 3：安抚情绪</strong>。告诉Ta这不是世界末日，你愿意陪Ta一起面对。</p><p><strong>Step 4：制定计划</strong>。统计全部债务，制定还款计划。如果利率过高，可以寻求法律援助。</p><p><strong>Step 5：告知家长</strong>。学生往往害怕告诉家长，但要帮助Ta认识到家长必须知情。</p><p><strong>Step 6：求助学校</strong>。学校有专门的心理咨询室和学生资助中心，可以提供帮助。</p><h2>防骗提醒</h2><p>如果遇到暴力催收、威胁恐吓，及时报警！</p>', '李老师', 3456, 234, 123, 0, 1, 1, 1, '2024-02-28 15:00:00', '校园贷,帮助同学,反诈');

-- 杀猪盘诈骗（2篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('网恋两个月，被骗28万：杀猪盘诈骗的完整还原', 5, 1, '深度还原一起杀猪盘诈骗案件的全过程', '<h2>相识</h2><p>2024年3月，王小姐在某婚恋网站认识了一名自称"李明"的男子。李明自称是某科技公司的IT工程师，离异无子。双方互加微信后，李明每天早晚问候，关心王小姐的生活起居。</p><h2>相知</h2><p>李明对王小姐嘘寒问暖，还经常发一些健身、做饭的照片。李明称自己曾在博彩网站工作，发现了"漏洞"，现在业余时间自己投资，赚了不少钱。</p><h2>入套</h2><p>在李明的指导下，王小姐注册了某投资平台，小额充值后确实赚到了钱并成功提现。尝到甜头后，王小姐陆续投入28万元。</p><h2>杀猪</h2><p>4月中旬，投资平台突然显示"系统维护"，无法提现。李明称需要缴纳5万元"税费"才能解冻。王小姐感觉不对，拒绝转账后，发现已被对方拉黑，平台也无法登录。</p><h2>教训</h2><p>网络交友需谨慎！对于陌生人推荐的"赚钱方法"，一定要保持警惕！</p>', '陈明华', 12345, 890, 456, 1, 1, 1, 1, '2024-05-15 10:00:00', '杀猪盘,网恋诈骗,投资诈骗'),

('杀猪盘诈骗的"养猪"阶段有哪些特征？', 5, 1, '教你识别杀猪盘诈骗的情感操控手段', '<h2>养猪阶段特征</h2><p><strong>1. 完美人设</strong>：对方往往条件"优秀"，离异或丧偶，从事IT、金融等高薪工作，经常健身、生活积极向上。</p><p><strong>2. 主动示好</strong>：很快表达好感，用"亲爱的"、"老婆"等亲密称呼，主动嘘寒问暖。</p><p><strong>3. 制造依赖</strong>：每天早安晚安问候，关心你的工作和生活，让你产生情感依赖。</p><p><strong>4. 回避见面</strong>：总有各种理由不见面，如"在国外出差"、"工作调动中"、"疫情封控"等。</p><p><strong>5. 透露"内幕"</strong>：在建立一定感情基础后，开始透露自己知道"投资内幕"、"平台漏洞"。</p><p><strong>6. 诱导注册</strong>：发送不明链接或二维码，让你注册投资平台。</p><h2>防范要点</h2><p>网络交友要谨慎！不要轻信陌生人！不要参与非正规平台投资！发现异常及时止损！</p>', '王专家', 5678, 345, 178, 1, 1, 1, 1, '2024-06-01 11:00:00', '杀猪盘,识别技巧,网络交友'),

-- 冒充领导/熟人诈骗（2篇）
('"领导"突然加微信？当心是诈骗！', 5, 1, '揭秘冒充领导诈骗的常见套路', '<h2>诈骗流程</h2><p><strong>第一步：获取信息</strong>。骗子通过非法渠道获取单位通讯录，或盗取领导的微信、QQ账号。</p><p><strong>第二步：伪装身份</strong>。骗子把头像、昵称都改成和领导一模一样，添加你为好友。</p><p><strong>第三步：嘘寒问暖</strong>。先是关心你的工作、生活，表现出领导的"平易近人"。</p><p><strong>第四步：提出要求</strong>。过几天后，"领导"声称自己办事需要用钱，但转账限额或不便直接转账，希望你先帮忙转账。</p><p><strong>第五步：伪造截图</strong>。会发一张转账截图给你，显示"已转账"，但你迟迟收不到到账通知。</p><p><strong>第六步：催促转账</strong>。"领导"不断催促，说事情紧急，让你先转账过去。</p><h2>防骗要点</h2><p>遇到领导、熟人突然加微信涉及金钱，务必电话或视频核实！不要轻信转账截图！</p>', '李老师', 4567, 234, 112, 1, 1, 1, 1, '2024-04-20 14:00:00', '冒充领导,熟人诈骗,微信'),

('QQ好友突然借钱？先做这件事！', 5, 1, '详解冒充QQ好友诈骗的识别与防范', '<h2>典型案例</h2><p>2024年3月，大学生小张收到高中同学"李某"的QQ消息："在吗？我刚出了车祸在医院，急需手术费，能先借我3000元吗？"小张想起李某确实有车，便没有多想，直接转账3000元。事后联系上李某才发现，李某的QQ号被盗了。</p><h2>诈骗特点</h2><p><strong>1. 精准盗号</strong>：骗子盗取QQ号后，会仔细研究账号主人的社交关系，选择合适的目标。</p><p><strong>2. 紧急事由</strong>：往往以"车祸"、"住院"、"朋友借钱"等紧急事由为借口，不给你思考时间。</p><p><strong>3. 拒绝核实</strong>：当你提出打电话确认时，对方会找各种理由拒绝。</p><p><strong>4. 持续施压</strong>：不断催促，说事情很紧急，错过最佳治疗时间等。</p><h2>正确做法</h2><p>任何好友借钱，一定通过电话、视频或当面确认！不要因为关系好就不好意思核实！</p>', '陈明华', 3890, 198, 89, 1, 0, 1, 1, '2024-05-10 09:30:00', 'QQ诈骗,好友借钱,盗号');

-- 虚假投资理财诈骗（2篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('"导师"带我赚钱？血本无归的教训！', 6, 1, '真实案例讲述虚假投资理财诈骗的危害', '<h2>案例回顾</h2><p>2024年2月，退休教师老王被拉入一个"股票交流群"。群里有个"张老师"每天分享股票分析，推荐的股票确实都涨了。群里有不少人晒盈利截图。</p><p>后来，张老师在直播中透露：现在有一个"内部渠道"，可以买到即将上市的新股，稳赚不赔。但需要开通专属账户。老王按照指示，下载了一个不知名券商APP，充值了10万元。</p><p>一周后，APP显示老王赚了30%，但提现时客服说需要缴纳3万元"税费"。老王又转了3万元后，发现APP无法登录，张老师也失联了。</p><h2>诈骗特征</h2><p><strong>1. 精准获客</strong>：通过电话、短信、社交媒体寻找有投资意向的人群。</p><p><strong>2. 洗脑群聊</strong>：群里大部分是托，晒盈利截图制造假象。</p><p><strong>3. 小额试水</strong>：初期投资确实能正常提现。</p><p><strong>4. 收割跑路</strong>：等你加大投入后，平台突然无法登录。</p><h2>防骗提示</h2><p>投资理财需选择正规金融机构！警惕"高收益、零风险"的投资！</p>', '王专家', 6789, 345, 167, 1, 1, 1, 1, '2024-03-15 10:00:00', '投资诈骗,虚假平台,导师诈骗'),

('如何识别正规投资平台与虚假平台？', 6, 1, '实用技巧教你辨别真假投资平台', '<h2>一看资质</h2><p>正规投资平台必须持有金融监管部门颁发的牌照，如证监会颁发的基金销售牌照、银保监会颁发的银行牌照等。可以登录证监会官网核实。</p><h2>二看收益</h2><p>正规银行理财年化收益一般在3%-5%左右。任何承诺"年化收益20%以上"、"保本高收益"的，都要高度警惕。</p><h2>三看入金账户</h2><p>正规平台资金转入的是监管账户，不会要求你转账到个人账户或不明账户。</p><h2>四看APP来源</h2><p>正规APP在手机应用商店可以下载，不会通过链接、二维码私下推广。</p><h2>五看提现规则</h2><p>正规平台提现T+1日到账，不会要求缴纳各种费用才能提现。</p><h2>六看客服</h2><p>正规平台有官方客服热线，不会用个人微信、QQ联系你。</p><h2>防骗提醒</h2><p>投资有风险！不要轻信"内幕消息"！</p>', '李老师', 4567, 234, 123, 0, 1, 1, 1, '2024-04-05 11:00:00', '投资理财,辨别真假,防骗技巧'),

-- 网络贷款诈骗（2篇）
('"无抵押、秒放款"？贷款没到手，先亏几万块！', 2, 1, '详解网络贷款诈骗的各种套路', '<h2>常见套路</h2><p><strong>套路一：手续费</strong>。贷款审批通过后，被告知需要先交1%-3%的手续费。</p><p><strong>套路二：保证金</strong>。声称需要先交一笔"保证金"证明还款能力，承诺放款后会返还。</p><p><strong>套路三：解冻费</strong>。你的银行卡号填错一位（骗子后台操控），资金被冻结，需要交"解冻费"。</p><p><strong>套路四：验资</strong>。声称需要"验资"看你有没有还款能力，要求你转账证明。</p><p><strong>套路五：流水</strong>。声称你的银行流水不足，需要"刷流水"提高额度，让你来回转账。</p><h2>真实案例</h2><p>2024年1月，急需用钱的小李在网上看到"无抵押贷款"广告，联系后被以各种费用名义骗走8000元，贷款一分没拿到。</p><h2>防骗要点</h2><p>正规贷款放款前不收费！选择银行等正规金融机构！</p>', '陈明华', 5678, 289, 145, 1, 1, 1, 1, '2024-02-10 09:00:00', '网络贷款,无抵押贷款,诈骗'),

('急需用钱怎么办？这些正规渠道要知道！', 2, 1, '介绍大学生可以使用的正规贷款渠道', '<h2>正规渠道推荐</h2><p><strong>1. 助学贷款</strong>：面向全日制在校困难学生，国家贴息，毕业后才开始还款。可咨询学校学生资助中心。</p><p><strong>2. 银行信用卡/消费贷</strong>：有稳定收入的大学生可以申请，需要监护人同意。</p><p><strong>3. 蚂蚁借呗/京东金条</strong>：正规互联网金融产品，有征信记录。</p><p><strong>4. 亲友借款</strong>：向家人朋友借款是最安全的方式。</p><h2>远离这些！</h2><p><strong>远离</strong>：校园贷、小贷公司、民间高利贷、P2P网贷等。</p><p><strong>警惕</strong>：任何声称"无门槛、秒放款"的贷款广告。</p><h2>理性消费建议</h2><p>量入为出，理性消费。遇到经济困难及时告知家人，不要一个人扛着。</p>', '王专家', 3456, 178, 89, 0, 1, 1, 1, '2024-03-20 14:00:00', '贷款,正规渠道,理性消费');

-- 冒充快递客服诈骗（1篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('快递丢失要赔偿？退款没收到，反倒搭进去几万块', 5, 1, '详解冒充快递客服诈骗的完整流程', '<h2>典型案例</h2><p>2024年4月，刘女士接到自称"某快递公司客服"的电话：您好，您的快递单号XXXX在运输途中丢失了，我们公司要给您办理赔偿。</p><p>刘女士确实有一个快递在路上，便相信了对方。对方称已把赔偿款打到她的支付宝"备用金"里，让她查看。</p><p>刘女士打开支付宝，发现"备用金"里有500元。对方说：多打了200元，需要退回来。</p><p>实际上，刘女士并没有收到任何赔偿，那500元是她从支付宝借出的短期借款。骗子正是利用了很多人不了解"备用金"功能，实施诈骗。</p><h2>诈骗步骤</h2><p><strong>1. 准确报出快递信息</strong>：让你相信快递确实有问题。</p><p><strong>2. 利用你不了解的功能</strong>：如备用金、借呗等，让你以为自己"收到了钱"。</p><p><strong>3. 诱导"退还"多余款项</strong>：实际上是让你把借出来的钱转给骗子。</p><h2>防骗要点</h2><p>快递理赔直接联系卖家或快递官方客服！不要轻信"备用金"、"信用额度"等说辞！</p>', '李老师', 4567, 234, 112, 1, 1, 1, 1, '2024-05-05 10:00:00', '冒充快递,退款诈骗,快递丢失'),

-- 虚假中奖诈骗（1篇）
('中了大奖先交税？这些都是诈骗！', 2, 1, '揭露虚假中奖诈骗的常见套路', '<h2>典型案例</h2><p>2024年2月，大学生小周收到一条短信：恭喜您！您的手机号码被抽中为本年度"XX公司"年度庆典活动幸运用户，奖金188888元！</p><p>小周按照短信提示，联系了活动"客服"。客服恭喜他审核通过，但需要先缴纳20%的个人所得税和公证费，共计38000元。</p><p>小周表示没有那么多钱，对方说可以先交一半，剩余的等收到奖金后再补交。小周用花呗套现交了19000元后，再也联系不上对方。</p><h2>诈骗特征</h2><p><strong>1. 未参与任何活动却收到中奖通知</strong>：这是最明显的诈骗特征！</p><p><strong>2. 奖品金额巨大</strong>：动辄几十万、上百万的奖金。</p><p><strong>3. 要求先交各种费用</strong>：个人所得税、公证费、保证金等。</p><p><strong>4. 设置领取期限</strong>：要求在24小时或48小时内完成领取，制造紧迫感。</p><h2>防骗要点</h2><p>天下没有免费的午餐！正规中奖不会要求先交费用！</p>', '陈明华', 3456, 189, 87, 0, 1, 1, 1, '2024-03-25 11:00:00', '中奖诈骗,短信诈骗,防骗'),

-- 冒充QQ/微信好友诈骗（1篇）
('微信借钱新骗局：语音确认也可能是假的！', 5, 1, '揭露AI换脸、语音合成等新型冒充好友诈骗', '<h2>新型诈骗手段</h2><p><strong>AI换脸诈骗</strong>：骗子利用AI技术，将你好友的脸换到一段视频上，通过视频通话骗取信任。</p><p><strong>语音合成诈骗</strong>：骗子获取你好友的几秒钟语音样本，通过AI合成出相似的声音，用于语音消息借钱。</p><p><strong>盗取社交账号</strong>：直接盗取微信、QQ账号，向好友列表发送借钱信息。</p><h2>真实案例</h2><p>2024年4月，小吴收到"大学同学"发来的微信消息借钱，还发来一段语音："真的是我，急用钱，下个月还你。"小吴听声音很像同学，便转账5000元。后来联系上同学才发现，同学的微信号被盗，语音是用AI合成的。</p><h2>防骗要点</h2><p>遇到好友借钱，务必通过电话、视频等多渠道核实！不要仅凭文字或语音消息就转账！</p>', '王专家', 4567, 234, 112, 1, 1, 1, 1, '2024-05-20 14:00:00', '微信诈骗,AI诈骗,语音合成'),

-- 游戏账号交易诈骗（1篇）
('卖游戏账号反被骗？这个套路要小心！', 2, 1, '详解游戏账号交易中的常见诈骗手法', '<h2>典型案例</h2><p>2024年3月，游戏玩家小张在游戏里收到一条消息：有人想购买他的游戏账号，开价5000元。</p><p>小张通过对方提供的"交易平台"挂卖账号，很快显示有人付款。提现时，平台提示"银行卡号错误，资金被冻结"，需要充值3000元才能解冻。</p><p>小张充值后，平台又提示"提现金额过大，需要再充值8000元升级VIP"。小张意识到不对，想要放弃交易，但充值进去的3000元已经拿不出来了。</p><h2>诈骗特征</h2><p><strong>1. 高价收购账号</strong>：用高于市场价的价格吸引你。</p><p><strong>2. 指定交易平台</strong>：让你在骗子搭建的虚假平台上交易。</p><p><strong>3. 各种理由冻结资金</strong>：银行卡号错误、提现金额过大等。</p><p><strong>4. 继续充值才能解冻</strong>：要求充值更多钱才能提现，形成无底洞。</p><h2>防骗要点</h2><p>游戏交易选择官方平台或有保障的第三方平台！不要私下交易！</p>', '李老师', 3890, 198, 95, 1, 0, 1, 1, '2024-04-25 09:00:00', '游戏交易,账号交易,防骗');

-- 兼职诈骗（1篇）
INSERT INTO knowledge_content (title, category_id, content_type, summary, content, author_name, view_count, like_count, collect_count, is_hot, is_recommend, status, audit_status, publish_time, tags) VALUES
('打字员、客服、刷单……那些让你先交钱的兼职都是诈骗', 4, 1, '揭露各类兼职诈骗的本质', '<h2>常见兼职诈骗类型</h2><p><strong>1. 打字员兼职</strong>：声称"日赚百元，足不出户"，但要先交"会员费"、"培训费"。</p><p><strong>2. 刷单兼职</strong>：前面已经分析，是诈骗。</p><p><strong>3. 手工兼职</strong>：做手工赚钱，但要先交"材料费"、"保证金"，做完后以"不合格"为由拒收。</p><p><strong>4. 配音兼职</strong>：声称零基础可以配音赚钱，但要先买设备、参加培训。</p><p><strong>5. 客服兼职</strong>：声称在家就能做，但要先交"工号费"、"培训费"。</p><h2>诈骗本质</h2><p>这些诈骗的共同点就是：<strong>先交钱</strong>。骗子会以各种名义让你先交钱，然后消失或继续设套。</p><h2>防骗要点</h2><p>任何正规兼职都不会收取费用！不要相信"先交钱后赚钱"的说辞！</p>', '陈明华', 4567, 234, 112, 1, 1, 1, 1, '2024-06-10 10:00:00', '兼职诈骗,打字员,手工兼职'),

-- 机票退改签诈骗（1篇）
('航班取消要退款？小心退款变转账！', 2, 1, '详解机票退改签诈骗的完整流程', '<h2>典型案例</h2><p>2024年5月，王同学收到一条短信："您购买的XX航班因机械故障取消，办理退票或改签请联系客服：400-XXX。"</p><p>王同学确实购买了该航班机票，便拨打了短信中的客服电话。对方称可以免费改签，但要退300元差价到她的银行卡上。</p><p>对方要求她提供银行卡号和手机收到的验证码。王同学提供后，发现自己银行卡里的8000元被全部转走了。</p><h2>诈骗步骤</h2><p><strong>1. 精准发送短信</strong>：骗子能准确说出你的航班信息，让你信以为真。</p><p><strong>2. 制造紧张感</strong>：声称航班取消，让你想尽快改签。</p><p><strong>3. 索要验证码</strong>：以"验证身份"、"退款到账"为由索要验证码，实际上是在转账。</p><h2>防骗要点</h2><p>收到航班变动信息，直接登录航空公司官网或拨打官方客服电话核实！不要拨打短信中提供的电话号码！不要向任何人透露验证码！</p>', '王专家', 3456, 178, 89, 0, 1, 1, 1, '2024-05-25 11:00:00', '机票诈骗,退改签,短信诈骗'),

-- 助学金诈骗（1篇）
('"发放助学金"需先转账？官方通知来了！', 3, 1, '揭露冒充教育部门发放助学金的诈骗手法', '<h2>典型案例</h2><p>2024年9月，新生小陈接到一个自称"学校资助中心"的电话：同学，你申请的助学金已经批准了，现在需要你提供银行卡号，我们把钱打给你。</p><p>小陈是贫困新生，确实申请了助学金，便相信了对方。对方说需要先"激活"银行卡，让小陈转账1元到指定账户"验证"。小陈转账后，发现自己卡里的5000元被全部转走了。</p><h2>诈骗步骤</h2><p><strong>1. 精准获取信息</strong>：骗子能说出你的姓名、学校、年级、贫困证明等信息。</p><p><strong>2. 制造信任</strong>：自称官方机构，让你放松警惕。</p><p><strong>3. 索要敏感信息</strong>：以"激活"、"验证"为由索要验证码或让你转账。</p><h2>防骗要点</h2><p>国家助学金发放不会收取任何费用！有任何问题直接联系学校资助中心！</p>', '李老师', 2890, 145, 67, 0, 1, 1, 1, '2024-09-15 10:00:00', '助学金,教育诈骗,贫困生');

-- =====================================================
-- 补充考试题目 - 新增40道（累计约54道）
-- =====================================================

INSERT INTO test_question (question_type, category_id, content, options, answer, analysis, difficulty, score, tags) VALUES
-- 冒充公检法诈骗（4道）
(1, 5, '接到自称是公安机关的电话，说你涉嫌一起洗钱案件，要求你将资金转入"安全账户"配合调查，你应该？', 
'["A. 立即配合转账", "B. 挂断电话并拨打110核实", "C. 提供个人银行信息", "D. 按对方要求操作"]', 
'B', '公检法机关不会通过电话办理案件，更不会要求转账到"安全账户"。遇到此类情况应立即挂断并报警。', 1, 10, '冒充公检法,电信诈骗'),

(1, 5, '以下哪个不是冒充公检法诈骗的特征？', 
'["A. 来电显示为境外号码", "B. 要求转账到安全账户", "C. 让你告诉家人朋友", "D. 声称你涉嫌严重犯罪"]', 
'C', '骗子通常要求你保密，不让告诉家人朋友。正规执法会保障你的合法权利。', 2, 10, '冒充公检法,识别技巧'),

(1, 5, '骗子冒充警察给你打电话，以下哪种情况说明一定是诈骗？', 
'["A. 对方准确报出你的身份证号", "B. 对方使用视频通话做笔录", "C. 对方要求转账到安全账户", "D. 对方态度严厉"]', 
'C', '公安机关绝对没有"安全账户"，这是诈骗的最明显特征。', 1, 10, '冒充公检法,防骗要点'),

(1, 5, '收到自称是检察院的短信，称你涉嫌信用卡诈骗，需要点击链接查看"通缉令"，你应该？', 
'["A. 点击链接查看", "B. 按照短信提示操作", "C. 删除短信，登录官网核实", "D. 回复短信询问"]', 
'C', '真正的法律文书不会通过网络发送，应通过官方渠道核实。', 1, 10, '冒充公检法,短信诈骗'),

-- 刷单返利诈骗（4道）
(1, 4, '在网上看到"刷单兼职，日赚200元，无需押金"的广告，你应该？', 
'["A. 立即联系开始刷单", "B. 这是诈骗，不理会", "C. 先小额尝试", "D. 分享给朋友一起赚钱"]', 
'B', '刷单本身就是违法行为，任何刷单返利都是诈骗！', 1, 10, '刷单返利,兼职诈骗'),

(1, 4, '刷单诈骗中，骗子为什么先让你成功提现？', 
'["A. 让你相信平台正规", "B. 测试你的银行卡是否可用", "C. 为了获得你的信任，为后续诈骗做准备", "D. 给你甜头尝尝"]', 
'C', '先给甜头是为了建立信任，等你加大投入后再实施诈骗。', 2, 10, '刷单返利,诈骗套路'),

(1, 4, '在做刷单任务时，平台提示"任务超时，账户冻结"，要求你继续充值解冻，你应该？', 
'["A. 按要求继续充值", "B. 这是诈骗，立即停止并报警", "C. 再试一次看能否提现", "D. 联系客服询问"]', 
'B', '这是典型的诈骗话术，继续充值只会让你损失更多。', 1, 10, '刷单返利,识别技巧'),

(1, 4, '为什么大学生容易成为刷单诈骗的目标群体？', 
'["A. 大学生都很有钱", "B. 大学生社会经验不足，经济压力大", "C. 大学生都爱贪小便宜", "D. 大学生都喜欢玩手机"]', 
'B', '大学生经济需求大、时间灵活、社会经验不足，容易被诈骗话术迷惑。', 2, 10, '刷单返利,大学生防骗'),

-- 冒充客服退款诈骗（3道）
(1, 2, '接到自称是电商客服的电话，说你购买的商品有问题可以退款，但需要你先转账验证，你应该？', 
'["A. 按客服要求转账", "B. 挂断电话，登录官方APP核实", "C. 提供验证码", "D. 先领了退款再说"]', 
'B', '正规退款原路返回，不需要先转账。遇到客服主动联系应通过官方渠道核实。', 1, 10, '冒充客服,退款诈骗'),

(1, 2, '客服说已把你的退款打到"备用金"里，让你查看后"退回"多收的钱，你应该？', 
'["A. 直接把多出的钱转回去", "B. 了解"备用金"是什么，可能是贷款", "C. 按客服说的操作", "D. 继续要求更多退款"]', 
'B', '备用金是支付宝的短期贷款功能，不是真正的退款。骗子正是利用这个实施诈骗。', 2, 10, '冒充客服,备用金诈骗'),

(1, 2, '以下哪种情况说明你可能遇到了冒充客服诈骗？', 
'["A. 客服态度热情", "B. 客服准确说出你的订单信息", "C. 客服要求你转账或提供验证码", "D. 客服说商品有问题"]', 
'C', '正规客服不会要求转账或索要验证码，这是诈骗的明显特征。', 1, 10, '冒充客服,识别技巧'),

-- 校园贷诈骗（3道）
(1, 3, '某贷款平台声称"月息0.99%，无抵押秒放款"，你应该？', 
'["A. 立即申请", "B. 警惕可能是高利贷陷阱", "C. 先借少量试试", "D. 介绍同学一起借"]', 
'B', '校园贷往往存在高利贷、砍头息等陷阱，要选择正规金融机构。', 1, 10, '校园贷,高利贷'),

(1, 3, '借了校园贷后无力偿还，平台建议你"以贷养贷"，你应该？', 
'["A. 按建议继续借贷", "B. 立即告知家长和学校，寻求帮助", "C. 继续在多个平台借贷", "D. 躲起来不接电话"]', 
'B', '以贷养贷只会让债务越滚越大，应及时向家长和学校求助。', 1, 10, '校园贷,以贷养贷'),

(1, 3, '以下哪项不是校园贷的风险？', 
'["A. 高额利息和违约金", "B. 暴力催收", "C. 影响个人征信", "D. 按时还款可以提升信用"]', 
'D', '校园贷存在诸多风险，即使按时还款也可能陷入债务陷阱。', 2, 10, '校园贷,风险'),

-- 杀猪盘诈骗（4道）
(1, 5, '在网上认识的对象，还没见过面，就说有投资平台漏洞可以带你赚钱，你应该？', 
'["A. 完全相信并投入资金", "B. 保持警惕，不要参与", "C. 先小额试试", "D. 告诉朋友一起投资"]', 
'B', '这是典型的杀猪盘特征，陌生人推荐的投资平台都是诈骗！', 1, 10, '杀猪盘,投资诈骗'),

(1, 5, '杀猪盘诈骗的"养猪"阶段通常有哪些表现？', 
'["A. 每天嘘寒问暖，关心你的生活", "B. 总是找借口不见面", "C. 透露知道"投资内幕"", "D. 以上都是"]', 
'D', '这些都是杀猪盘"养猪"阶段的典型特征，目的是建立情感信任后实施诈骗。', 2, 10, '杀猪盘,识别技巧'),

(1, 5, '网恋对象发来转账截图说已经转给你，但你的账户没到账，你应该？', 
'["A. 相信截图，先把钱转给对方", "B. 这是伪造的转账截图，不要转账", "C. 询问为什么没到账", "D. 催促对方再转一次"]', 
'B', '转账截图可以伪造，务必核实到账后再操作。', 1, 10, '杀猪盘,熟人诈骗'),

(1, 5, '婚恋网站上认识的人符合以下哪种情况要警惕？', 
'["A. 条件优秀但总是找借口不见面", "B. 频繁提到投资赚钱", "C. 发来不明链接让你注册", "D. 以上都要警惕"]', 
'D', '这些都是杀猪盘诈骗的常见特征，遇到任何一种都要高度警惕。', 2, 10, '杀猪盘,防骗要点'),

-- 冒充领导/熟人诈骗（3道）
(1, 5, '微信上收到"领导"的消息，说自己办事需要用钱但转账不便，让你先帮忙转，你应该？', 
'["A. 领导有事当然要帮", "B. 电话或视频核实领导身份后再决定", "C. 直接转账", "D. 先转一半表示心意"]', 
'B', '涉及金钱往来务必电话或视频核实，不要轻信微信消息。', 1, 10, '冒充领导,熟人诈骗'),

(1, 5, 'QQ好友发消息说出了车祸急需钱，向你借3000元，你应该？', 
'["A. 立即转账帮助朋友", "B. 通过电话、视频或当面确认后再决定", "C. 转一半表示心意", "D. 回复问清楚再借"]', 
'B', '盗取QQ账号诈骗很常见，务必多渠道核实身份。', 1, 10, 'QQ诈骗,好友借钱'),

(1, 5, '朋友发来语音消息借钱，声音听起来很像朋友本人，你应该？', 
'["A. 直接转账", "B. 可能是AI语音合成，仍需电话核实", "C. 语音确认了就可信", "D. 让朋友打字确认"]', 
'B', 'AI技术可以合成相似声音，不能仅凭语音就完全信任。', 2, 10, 'AI诈骗,语音合成'),

-- 虚假投资理财诈骗（4道）
(1, 6, '有人拉你进入股票交流群，群里"老师"推荐的股票确实都涨了，你应该？', 
'["A. 完全相信，跟随操作", "B. 警惕可能是诈骗，群里大部分人可能是托", "C. 先跟着买一点试试", "D. 把消息告诉朋友"]', 
'B', '群里晒盈利的可能是托，推荐的股票可能是骗子精心选择的，目的是让你相信后实施诈骗。', 2, 10, '投资诈骗,股票群'),

(1, 6, '投资平台声称"年化收益30%，保本高收益"，你应该？', 
'["A. 高收益机会难得，立即投资", "B. 警惕这是诈骗，正规投资不会有这么高的收益", "C. 先小额试试", "D. 介绍更多人一起投资"]', 
'B', '高收益必然伴随高风险，明显过高的收益承诺一定是诈骗！', 1, 10, '投资诈骗,高收益'),

(1, 6, '在某平台投资后想要提现，客服说需要缴纳5%的"税费"，你应该？', 
'["A. 按要求缴纳", "B. 这是诈骗，正规平台不会在提现时收费", "C. 先交一部分", "D. 询问为什么需要缴税"]', 
'B', '正规平台不会在提现时收取各种费用，这是诈骗的典型特征。', 1, 10, '投资诈骗,提现骗局'),

(1, 6, '如何判断一个投资平台是否正规？', 
'["A. 看是否有高收益承诺", "B. 看是否在手机应用商店可以下载", "C. 看是否有监管部门颁发的牌照", "D. B和C都是"]', 
'D', '正规投资平台应有牌照，且在正规渠道分发。', 2, 10, '投资理财,辨别真假'),

-- 网络贷款诈骗（3道）
(1, 2, '网上看到"无抵押、秒放款、低利息"的贷款广告，你应该？', 
'["A. 立即申请", "B. 警惕可能是诈骗，选择正规金融机构", "C. 先试试看能不能提现", "D. 分享给需要的朋友"]', 
'B', '正规贷款需要审核，不存在"无抵押秒放款"的情况。', 1, 10, '网络贷款,防骗'),

(1, 2, '申请贷款时，客服说需要先交"手续费"才能放款，你应该？', 
'["A. 按要求交手续费", "B. 这是诈骗，正规贷款放款前不会收费", "C. 先交一部分试试", "D. 询问手续费能不能少一点"]', 
'B', '正规贷款放款前不会收取任何费用，要求先交费的肯定是诈骗。', 1, 10, '网络贷款,手续费骗局'),

(1, 2, '贷款提现时平台提示"银行卡号错误资金被冻结"，需要交"解冻费"，你应该？', 
'["A. 按要求交解冻费", "B. 这是诈骗，平台不会冻结资金", "C. 换一张银行卡试试", "D. 联系客服说明情况"]', 
'B', '这是典型的贷款诈骗套路，平台后台可以操控让你"填错"卡号。', 2, 10, '网络贷款,解冻费骗局'),

-- 机票退改签诈骗（2道）
(1, 2, '收到短信说航班取消，要你拨打某电话办理退改签，你应该？', 
'["A. 立即拨打短信中的电话", "B. 登录航空公司官网或拨打官方客服核实", "C. 回复短信确认", "D. 按短信提示操作"]', 
'B', '收到航班变动信息应通过官方渠道核实，不要拨打短信中的电话。', 1, 10, '机票退改签,防骗'),

(1, 2, '办理机票改签时，对方要求你提供手机收到的验证码，你应该？', 
'["A. 提供验证码完成操作", "B. 这是诈骗，验证码是转账凭证", "C. 只提供部分验证码", "D. 询问为什么需要验证码"]', 
'B', '验证码是转账凭证，正规改签不会索要验证码。', 1, 10, '机票诈骗,验证码'),

-- 游戏账号交易诈骗（2道）
(1, 2, '在游戏里有人高价收购你的账号，要求你到指定平台交易，你应该？', 
'["A. 按对方要求交易", "B. 选择官方或有保障的第三方平台，不要私下交易", "C. 先在对方平台试试", "D. 把账号卖给朋友"]', 
'B', '指定平台往往是骗子搭建的虚假平台，应选择正规交易渠道。', 1, 10, '游戏交易,账号交易'),

(1, 2, '在游戏交易平台提现时，提示"银行卡号错误资金被冻结"，需要充值解冻，你应该？', 
'["A. 按要求充值", "B. 这是诈骗，停止交易", "C. 换一张银行卡试试", "D. 联系平台客服"]', 
'B', '这是游戏交易诈骗的典型套路，继续充值只会损失更多。', 1, 10, '游戏交易,解冻骗局'),

-- 助学金诈骗（2道）
(1, 3, '接到自称学校资助中心的电话，说助学金已批准需要先"激活"银行卡，你应该？', 
'["A. 按要求操作", "B. 挂断电话，直接联系学校资助中心核实", "C. 先转1元试试", "D. 提供银行卡信息"]', 
'B', '国家助学金发放不会收取任何费用，遇到此类情况应通过官方渠道核实。', 1, 10, '助学金,教育诈骗'),

(1, 3, '骗子为什么能准确说出你的姓名、学校、年级等信息？', 
'["A. 他们是真正的官方人员", "B. 这些信息可能是从非法渠道获取的", "C. 学校泄露的", "D. 运气好猜对了"]', 
'B', '骗子通过非法渠道购买个人信息，所以能准确报出你的信息。', 2, 10, '助学金,信息泄露'),

-- 中奖诈骗（2道）
(1, 2, '收到短信说你中了大奖188888元，需要先交20%的个人所得税才能领奖，你应该？', 
'["A. 高兴地交税", "B. 这是诈骗，正规中奖不会要求先交费", "C. 先交一半试试", "D. 询问能不能直接从奖金里扣"]', 
'B', '正规中奖不会要求先交任何费用，这是典型的中奖诈骗。', 1, 10, '中奖诈骗,短信诈骗'),

(1, 2, '为什么你会收到从未参与过的活动的中奖通知？', 
'["A. 运气好被抽中了", "B. 这是随机发送的诈骗信息", "C. 活动方泄露了信息", "D. 真的有这种好事"]', 
'B', '未参与活动却收到中奖通知是典型的诈骗特征。', 1, 10, '中奖诈骗,识别技巧'),

-- 兼职诈骗（2道）
(1, 4, '网上看到打字员兼职，声称"日赚百元，足不出户"，但要先交会员费，你应该？', 
'["A. 交费后开始工作", "B. 这是诈骗，正规兼职不会收取费用", "C. 先交少量试试", "D. 询问能不能优惠一点"]', 
'B', '任何正规兼职都不会收取费用，先交钱的都是诈骗。', 1, 10, '兼职诈骗,打字员'),

(1, 4, '手工兼职说做完后以"不合格"为由拒收，让你亏了材料费，这是什么套路？', 
'["A. 正常的手工兼职", "B. 这是诈骗，以不合格为借口骗取材料费", "C. 是你做得不够好", "D. 换一家试试"]', 
'B', '这是手工兼职诈骗的常见套路，让你先交材料费，然后找各种理由拒收。', 2, 10, '兼职诈骗,手工兼职'),

-- 综合防骗题（6道）
(1, 7, '以下哪种做法可以有效预防电信诈骗？', 
'["A. 不轻信陌生来电", "B. 不随意点击不明链接", "C. 不向陌生人转账", "D. 以上都是"]', 
'D', '预防电信诈骗需要多方面警惕，综合防范。', 1, 10, '综合防骗'),

(1, 7, '如果发现自己可能被骗了，应该怎么做？', 
'["A. 继续转账希望挽回损失", "B. 立即报警并停止转账", "C. 不好意思报警，自认倒霉", "D. 在网上寻求帮助"]', 
'B', '发现被骗后应立即报警并停止转账，不要继续投入资金。', 1, 10, '被骗处理'),

(1, 7, '安装反诈APP有什么作用？', 
'["A. 可以拦截诈骗电话和短信", "B. 可以识别钓鱼网站", "C. 可以学习防骗知识", "D. 以上都是"]', 
'D', '反诈APP具有多种防骗功能，建议安装使用。', 1, 10, '反诈APP'),

(1, 7, '以下哪个密码设置习惯最安全？', 
'["A. 所有账户用同一个密码", "B. 使用生日、电话号码作为密码", "C. 不同账户使用不同密码，并定期更换", "D. 密码写在纸上保存"]', 
'C', '使用不同密码可以防止一个账户泄露导致其他账户也被盗。', 2, 10, '账户安全'),

(1, 7, '遇到疑似诈骗但不确定时，正确的做法是？', 
'["A. 宁可信其有，按照对方要求操作", "B. 先试试看，不行再说", "C. 拨打110或咨询官方客服核实", "D. 告诉朋友让他们也试试"]', 
'C', '遇到疑似诈骗应及时向官方渠道核实，不要盲目操作。', 1, 10, '防骗技巧'),

(1, 7, '如果发现自己或同学陷入诈骗陷阱，应该？', 
'["A. 隐瞒不报", "B. 及时告诉家长、老师，必要时报警", "C. 独自处理", "D. 继续投入资金"]', 
'B', '发现被骗应及时求助，不要独自承担，及时报警可以增加挽回损失的机会。', 1, 10, '综合防骗');

-- =====================================================
-- 补充演练场景 - 新增5个（累计约9个）
-- =====================================================

INSERT INTO drill_scenario (scenario_name, scenario_desc, difficulty, duration, scenario_type, scenario_content, options, correct_answer, feedback, status) VALUES
-- 场景1：冒充QQ好友借钱
('QQ好友借钱诈骗演练', '模拟QQ好友账号被盗，骗子冒充好友向你借钱的场景', 2, 15, '冒充熟人诈骗', 
'你正在宿舍休息，突然收到高中同学"李明"的QQ消息："在吗？我刚出了车祸在医院，急需手术费，能先借我3000元吗？我回去就还你。"', 
'[{"title":"A. 立即转账3000元帮助同学", "risk":"high"}, {"title":"B. 回复问清楚情况", "risk":"medium"}, {"title":"C. 提出通过电话或视频核实身份", "risk":"low"}, {"title":"D. 假装没看到消息", "risk":"low"}]', 
'C', 
'正确做法是C选项。盗取QQ账号实施诈骗是常见的骗术，务必通过电话、视频或当面确认后再决定是否转账。不要因为关系好就不好意思核实。风险提示：即使对方能准确说出你们的关系，也可能是骗子提前了解的信息。', 1),

-- 场景2：游戏账号交易诈骗
('游戏账号交易诈骗演练', '模拟在网上出售游戏账号时遭遇虚假交易平台的场景', 3, 20, '游戏交易诈骗', 
'你是一个资深游戏玩家，最近有人联系你想购买你的游戏账号，开价5000元，对方要求在一个"专业游戏交易平台"进行交易。你按照对方指引注册了平台并挂卖账号，很快显示有人付款5000元。当你准备提现时，平台提示"银行卡号错误，资金被冻结"，需要充值3000元才能解冻。', 
'[{"title":"A. 按要求充值3000元解冻", "risk":"high"}, {"title":"B. 意识到是诈骗，停止交易并报警", "risk":"low"}, {"title":"C. 再充值1500元试试", "risk":"high"}, {"title":"D. 联系平台客服询问", "risk":"medium"}]', 
'B', 
'正确做法是B选项。这是典型的游戏交易诈骗套路：骗子高价收购账号引诱你，然后在虚假平台上以各种理由要求充值。正确的做法是立即停止交易，不要继续投入资金。风险提示：不要在对方指定的平台上交易，应选择官方或有保障的第三方平台。', 1),

-- 场景3：机票退改签诈骗
('机票退改签诈骗演练', '模拟收到航班取消短信，点击链接办理退票时的场景', 2, 15, '机票退改签诈骗', 
'你刚买了一张回家的机票，第二天收到一条短信："【航空通知】您购买的XX航班因机械故障取消，办理退票或改签请联系客服：400-XXX，退票补偿200元。"你确实购买了该航班机票。', 
'[{"title":"A. 立即拨打短信中的客服电话", "risk":"high"}, {"title":"B. 登录航空公司官网或拨打官方客服核实", "risk":"low"}, {"title":"C. 回复短信确认退票", "risk":"high"}, {"title":"D. 直接去机场办理", "risk":"medium"}]', 
'B', 
'正确做法是B选项。骗子能准确说出你的航班信息，让你信以为真。正确的做法是直接登录航空公司官网或拨打官方客服电话（不要拨打短信中的电话）核实航班信息。风险提示：不要拨打来历不明的客服电话，不要向任何人透露验证码。', 1),

-- 场景4：助学金诈骗
('助学金诈骗演练', '模拟接到电话声称发放助学金需要先激活银行卡的场景', 2, 15, '助学金诈骗', 
'你是大一新生，家境贫困，刚申请了国家助学金。某天接到一个自称"学校资助中心"的电话："同学你好，你申请的助学金已经批准了，现在需要你提供银行卡号，我们把钱打给你。另外需要先激活银行卡，转账1元到指定账户验证一下。"', 
'[{"title":"A. 提供银行卡号并转账1元验证", "risk":"high"}, {"title":"B. 挂断电话，直接去学校资助中心核实", "risk":"low"}, {"title":"C. 先问清楚再决定", "risk":"medium"}, {"title":"D. 提供银行卡号但不转账", "risk":"high"}]', 
'B', 
'正确做法是B选项。国家助学金发放不会收取任何费用，这明显是诈骗电话。正确的做法是挂断电话，直接去学校资助中心或拨打官方电话核实。风险提示：任何以"激活"、"验证"为由要求转账的都是诈骗。', 1),

-- 场景5：虚假招聘诈骗
('虚假招聘诈骗演练', '模拟在网上看到高薪兼职招聘信息，需要先交培训费的情景', 3, 20, '兼职诈骗', 
'你在网上看到一则招聘广告："高薪兼职！在家办公，日赚300元！招聘网络客服，负责回复客户问题，无需经验，培训免费！"你联系后，对方说需要先交500元"工号费"才能开始工作，并承诺工作一周后返还。', 
'[{"title":"A. 交500元工号费开始工作", "risk":"high"}, {"title":"B. 这是诈骗，正规兼职不会收取费用", "risk":"low"}, {"title":"C. 先交250元试试", "risk":"high"}, {"title":"D. 要求对方先让你试做一天", "risk":"medium"}]', 
'B', 
'正确做法是B选项。任何正规兼职都不会收取费用，"工号费"、"培训费"、"保证金"等都是诈骗的常用借口。正确的做法是立即停止联系，寻找正规兼职渠道。风险提示：天上不会掉馅饼，高薪兼职往往都是陷阱。', 1);

-- =====================================================
-- 补充预警信息 - 新增10条（累计约17条）
-- =====================================================

INSERT INTO warning_alert (risk_level, warning_type, content, risk_score, analysis, suggestion, related_user_name, related_knowledge, source, status, create_time) VALUES
-- 预警1
(1, 1, '【高发预警】近期冒充公检法诈骗案件频发，已有师生被骗', 92, 
'骗子冒充公安、检察院、法院工作人员，声称受害者涉嫌洗钱、非法出入境等案件，要求转账到"安全账户"配合调查', 
'1. 公检法机关不会通过电话办案\n2. 不会要求转账到任何账户\n3. 遇到此类电话立即挂断，拨打110报警\n4. 推送相关防范知识', 
'张某', '冒充公检法诈骗防范指南', 2, 0, '2024-01-20 10:00:00'),

-- 预警2
(1, 2, '【紧急预警】"杀猪盘"诈骗高发，网恋投资需警惕', 88, 
'骗子在婚恋网站寻找目标，通过建立网恋关系取得信任后诱导投资或转账，受害者损失惨重', 
'1. 网络交友需谨慎，不要轻信陌生人\n2. 不要参与非正规平台投资\n3. 发现对方总是回避见面要警惕\n4. 发现被骗及时报警', 
'王女士', '杀猪盘诈骗防范指南', 2, 0, '2024-02-15 14:30:00'),

-- 预警3
(1, 2, '【高发预警】刷单返利诈骗持续高发，大学生群体成主要目标', 90, 
'骗子以"日赚百元、无需押金"为诱饵，先给甜头后套牢，已有大量学生被骗', 
'1. 刷单本身就是违法行为\n2. 任何刷单返利都是诈骗\n3. 发现被骗及时报警，不要继续转账\n4. 推送反诈宣传材料', 
'李某', '网络兼职刷单诈骗防范指南', 2, 0, '2024-03-05 09:00:00'),

-- 预警4
(2, 3, '【预警】校园贷死灰复燃，多名学生陷入债务陷阱', 78, 
'一些非法校园贷平台打着"无抵押、秒放款"的旗号，引诱学生贷款，实际利率极高', 
'1. 远离校园贷，选择正规金融机构\n2. 保护好个人信息和通讯录\n3. 遭遇暴力催收及时报警\n4. 树立理性消费观念', 
'赵同学', '校园贷陷阱识别指南', 2, 0, '2024-03-18 11:00:00'),

-- 预警5
(1, 2, '【紧急预警】虚假投资理财平台诈骗猖獗，高收益是陷阱', 85, 
'骗子通过电话、网络等渠道，以"高收益、内部消息"为诱饵，诱导受害者参与虚假投资平台', 
'1. 警惕"高收益、零风险"的投资\n2. 选择有资质的正规金融机构\n3. 不要加入来路不明的投资群\n4. 发现被骗及时报警', 
'老王', '虚假投资理财诈骗识别', 2, 0, '2024-04-02 16:00:00'),

-- 预警6
(2, 1, '【高发预警】冒充客服退款诈骗新变种，小心"备用金"陷阱', 82, 
'骗子利用支付宝"备用金"功能实施诈骗，让受害者以为自己收到了退款，实际上是在贷款', 
'1. 正规退款原路返回，不需要转账\n2. 了解"备用金"是贷款功能\n3. 遇到客服主动联系要警惕\n4. 不要轻信"备用金"、"信用额度"说辞', 
'刘同学', '冒充客服退款诈骗防范', 2, 0, '2024-04-15 10:30:00'),

-- 预警7
(2, 1, '【预警】AI换脸、语音合成诈骗兴起，好友借钱也可能是假的', 75, 
'骗子利用AI技术合成声音或换脸，通过视频通话骗取信任实施诈骗', 
'1. 遇到好友借钱务必多渠道核实\n2. 不要仅凭语音或视频就完全信任\n3. 发现账号异常及时告知对方\n4. 发现被骗立即报警', 
'小吴', '微信借钱诈骗防范', 2, 0, '2024-05-08 14:00:00'),

-- 预警8
(2, 4, '【预警】游戏账号交易诈骗频发，高价收购是诱饵', 72, 
'骗子以高价收购游戏账号为诱饵，在虚假交易平台上以各种理由要求充值', 
'1. 游戏交易选择官方或有保障的第三方平台\n2. 不要在对方指定的平台上交易\n3. 发现平台要求充值才能提现要警惕\n4. 不要继续转账', 
'小张', '游戏账号交易诈骗防范', 2, 0, '2024-05-20 09:30:00'),

-- 预警9
(2, 4, '【预警】机票退改签诈骗高发，航班取消要核实', 70, 
'骗子冒充航空公司发送航班取消短信，诱导受害者拨打虚假客服电话实施诈骗', 
'1. 收到航班变动信息直接登录官网核实\n2. 不要拨打短信中提供的电话\n3. 不要向任何人透露验证码\n4. 正规改签不收取任何费用', 
'王同学', '机票退改签诈骗防范', 2, 0, '2024-06-05 11:00:00'),

-- 预警10
(3, 4, '【预警】虚假招聘兼职诈骗多发，先交钱都是骗局', 65, 
'骗子在网上发布高薪兼职信息，以"工号费"、"培训费"、"保证金"等名义收取费用后消失', 
'1. 任何正规兼职都不会收取费用\n2. 不要轻信"高薪、轻松"的兼职\n3. 寻找兼职要通过正规渠道\n4. 发现被骗及时报警', 
'陈同学', '兼职诈骗防范指南', 2, 0, '2024-06-18 15:00:00');

-- =====================================================
-- 补充学习记录 - 每个用户3-5条学习记录
-- =====================================================

INSERT INTO study_record (user_id, knowledge_id, study_duration, progress, is_completed, last_study_time, create_time) VALUES
-- student1的学习记录
(3, 1, 600, 100, 1, '2024-01-20 14:00:00', '2024-01-20 10:00:00'),
(3, 2, 450, 100, 1, '2024-01-25 16:00:00', '2024-01-25 14:00:00'),
(3, 3, 300, 80, 0, '2024-02-05 10:00:00', '2024-02-05 09:00:00'),
(3, 5, 500, 100, 1, '2024-02-15 15:00:00', '2024-02-15 11:00:00'),
(3, 8, 400, 100, 1, '2024-03-01 14:00:00', '2024-03-01 12:00:00'),

-- student2的学习记录
(4, 2, 480, 100, 1, '2024-01-18 11:00:00', '2024-01-18 09:00:00'),
(4, 4, 520, 100, 1, '2024-01-28 14:00:00', '2024-01-28 12:00:00'),
(4, 6, 380, 100, 1, '2024-02-10 16:00:00', '2024-02-10 14:00:00'),
(4, 9, 450, 100, 1, '2024-03-05 10:00:00', '2024-03-05 08:00:00'),
(4, 11, 350, 90, 0, '2024-03-20 15:00:00', '2024-03-20 13:00:00'),

-- student3的学习记录
(5, 1, 600, 100, 1, '2024-01-22 14:00:00', '2024-01-22 10:00:00'),
(5, 7, 480, 100, 1, '2024-02-01 11:00:00', '2024-02-01 09:00:00'),
(5, 10, 520, 100, 1, '2024-02-20 16:00:00', '2024-02-20 14:00:00'),
(5, 13, 400, 100, 1, '2024-03-10 14:00:00', '2024-03-10 12:00:00'),

-- student4的学习记录
(11, 3, 600, 100, 1, '2024-04-05 14:00:00', '2024-04-05 10:00:00'),
(11, 5, 480, 100, 1, '2024-04-12 11:00:00', '2024-04-12 09:00:00'),
(11, 8, 520, 100, 1, '2024-04-20 16:00:00', '2024-04-20 14:00:00'),
(11, 12, 400, 100, 1, '2024-05-01 14:00:00', '2024-05-01 12:00:00'),
(11, 15, 350, 80, 0, '2024-05-15 15:00:00', '2024-05-15 13:00:00'),

-- student5的学习记录
(12, 2, 600, 100, 1, '2024-04-08 14:00:00', '2024-04-08 10:00:00'),
(12, 4, 480, 100, 1, '2024-04-15 11:00:00', '2024-04-15 09:00:00'),
(12, 6, 520, 100, 1, '2024-04-25 16:00:00', '2024-04-25 14:00:00'),
(12, 9, 400, 100, 1, '2024-05-05 14:00:00', '2024-05-05 12:00:00'),

-- student6的学习记录
(13, 1, 600, 100, 1, '2024-05-10 14:00:00', '2024-05-10 10:00:00'),
(13, 7, 480, 100, 1, '2024-05-15 11:00:00', '2024-05-15 09:00:00'),
(13, 10, 520, 100, 1, '2024-05-22 16:00:00', '2024-05-22 14:00:00'),
(13, 13, 400, 100, 1, '2024-06-01 14:00:00', '2024-06-01 12:00:00'),
(13, 16, 350, 90, 0, '2024-06-10 15:00:00', '2024-06-10 13:00:00'),

-- student7的学习记录
(14, 3, 600, 100, 1, '2024-05-12 14:00:00', '2024-05-12 10:00:00'),
(14, 5, 480, 100, 1, '2024-05-18 11:00:00', '2024-05-18 09:00:00'),
(14, 8, 520, 100, 1, '2024-05-25 16:00:00', '2024-05-25 14:00:00'),

-- student8的学习记录
(15, 2, 600, 100, 1, '2024-05-15 14:00:00', '2024-05-15 10:00:00'),
(15, 4, 480, 100, 1, '2024-05-20 11:00:00', '2024-05-20 09:00:00'),
(15, 6, 520, 100, 1, '2024-05-28 16:00:00', '2024-05-28 14:00:00'),
(15, 9, 400, 100, 1, '2024-06-05 14:00:00', '2024-06-05 12:00:00'),
(15, 11, 350, 100, 1, '2024-06-12 15:00:00', '2024-06-12 13:00:00'),

-- student9的学习记录
(16, 1, 600, 100, 1, '2024-06-01 14:00:00', '2024-06-01 10:00:00'),
(16, 7, 480, 100, 1, '2024-06-08 11:00:00', '2024-06-08 09:00:00'),
(16, 10, 520, 100, 1, '2024-06-15 16:00:00', '2024-06-15 14:00:00'),

-- student10的学习记录
(17, 3, 600, 100, 1, '2024-05-18 14:00:00', '2024-05-18 10:00:00'),
(17, 5, 480, 100, 1, '2024-05-25 11:00:00', '2024-05-25 09:00:00'),
(17, 8, 520, 100, 1, '2024-06-02 16:00:00', '2024-06-02 14:00:00'),
(17, 12, 400, 80, 0, '2024-06-12 14:00:00', '2024-06-12 12:00:00'),

-- teacher1的学习记录
(6, 1, 900, 100, 1, '2024-02-01 10:00:00', '2024-02-01 08:00:00'),
(6, 4, 800, 100, 1, '2024-02-15 14:00:00', '2024-02-15 12:00:00'),
(6, 6, 850, 100, 1, '2024-03-01 16:00:00', '2024-03-01 14:00:00'),
(6, 10, 750, 100, 1, '2024-03-20 10:00:00', '2024-03-20 08:00:00'),
(6, 13, 700, 100, 1, '2024-04-10 14:00:00', '2024-04-10 12:00:00'),

-- teacher2的学习记录
(7, 2, 900, 100, 1, '2024-01-25 10:00:00', '2024-01-25 08:00:00'),
(7, 5, 800, 100, 1, '2024-02-10 14:00:00', '2024-02-10 12:00:00'),
(7, 7, 850, 100, 1, '2024-03-05 16:00:00', '2024-03-05 14:00:00'),
(7, 9, 750, 100, 1, '2024-03-25 10:00:00', '2024-03-25 08:00:00'),

-- teacher3的学习记录
(18, 1, 900, 100, 1, '2024-04-10 10:00:00', '2024-04-10 08:00:00'),
(18, 4, 800, 100, 1, '2024-04-20 14:00:00', '2024-04-20 12:00:00'),
(18, 6, 850, 100, 1, '2024-05-01 16:00:00', '2024-05-01 14:00:00'),
(18, 10, 750, 100, 1, '2024-05-15 10:00:00', '2024-05-15 08:00:00'),

-- teacher4的学习记录
(19, 2, 900, 100, 1, '2024-05-05 10:00:00', '2024-05-05 08:00:00'),
(19, 5, 800, 100, 1, '2024-05-12 14:00:00', '2024-05-12 12:00:00'),
(19, 7, 850, 100, 1, '2024-05-20 16:00:00', '2024-05-20 14:00:00');

-- =====================================================
-- 补充考试记录 - 每个用户2-3次考试记录
-- =====================================================

INSERT INTO test_record (user_id, paper_id, test_type, score, pass, duration, start_time, end_time, create_time) VALUES
-- student1的考试记录
(3, 1, 1, 85, 1, 25, '2024-01-30 10:00:00', '2024-01-30 10:25:00', '2024-01-30 10:00:00'),
(3, 1, 1, 92, 1, 20, '2024-03-10 14:00:00', '2024-03-10 14:20:00', '2024-03-10 14:00:00'),

-- student2的考试记录
(4, 1, 1, 78, 1, 30, '2024-02-01 10:00:00', '2024-02-01 10:30:00', '2024-02-01 10:00:00'),
(4, 1, 1, 88, 1, 22, '2024-03-25 14:00:00', '2024-03-25 14:22:00', '2024-03-25 14:00:00'),

-- student3的考试记录
(5, 1, 1, 65, 1, 35, '2024-02-15 10:00:00', '2024-02-15 10:35:00', '2024-02-15 10:00:00'),
(5, 1, 1, 80, 1, 28, '2024-04-05 14:00:00', '2024-04-05 14:28:00', '2024-04-05 14:00:00'),
(5, 1, 1, 95, 1, 18, '2024-06-01 10:00:00', '2024-06-01 10:18:00', '2024-06-01 10:00:00'),

-- student4的考试记录
(11, 1, 1, 72, 1, 32, '2024-04-20 10:00:00', '2024-04-20 10:32:00', '2024-04-20 10:00:00'),
(11, 1, 1, 85, 1, 25, '2024-05-25 14:00:00', '2024-05-25 14:25:00', '2024-05-25 14:00:00'),

-- student5的考试记录
(12, 1, 1, 68, 1, 38, '2024-04-28 10:00:00', '2024-04-28 10:38:00', '2024-04-28 10:00:00'),
(12, 1, 1, 90, 1, 20, '2024-06-10 14:00:00', '2024-06-10 14:20:00', '2024-06-10 14:00:00'),

-- student6的考试记录
(13, 1, 1, 82, 1, 26, '2024-05-28 10:00:00', '2024-05-28 10:26:00', '2024-05-28 10:00:00'),
(13, 1, 1, 88, 1, 22, '2024-06-18 14:00:00', '2024-06-18 14:22:00', '2024-06-18 14:00:00'),

-- student7的考试记录
(14, 1, 1, 55, 0, 40, '2024-05-30 10:00:00', '2024-05-30 10:40:00', '2024-05-30 10:00:00'),
(14, 1, 1, 75, 1, 30, '2024-06-15 14:00:00', '2024-06-15 14:30:00', '2024-06-15 14:00:00'),

-- student8的考试记录
(15, 1, 1, 90, 1, 18, '2024-06-08 10:00:00', '2024-06-08 10:18:00', '2024-06-08 10:00:00'),
(15, 1, 1, 95, 1, 15, '2024-06-20 14:00:00', '2024-06-20 14:15:00', '2024-06-20 14:00:00'),

-- student9的考试记录
(16, 1, 1, 70, 1, 35, '2024-06-08 10:00:00', '2024-06-08 10:35:00', '2024-06-08 10:00:00'),
(16, 1, 1, 82, 1, 28, '2024-06-22 14:00:00', '2024-06-22 14:28:00', '2024-06-22 14:00:00'),

-- student10的考试记录
(17, 1, 1, 60, 1, 38, '2024-06-15 10:00:00', '2024-06-15 10:38:00', '2024-06-15 10:00:00'),
(17, 1, 1, 78, 1, 30, '2024-06-25 14:00:00', '2024-06-25 14:30:00', '2024-06-25 14:00:00'),

-- teacher1的考试记录
(6, 1, 1, 92, 1, 18, '2024-02-20 10:00:00', '2024-02-20 10:18:00', '2024-02-20 10:00:00'),
(6, 1, 1, 98, 1, 15, '2024-04-15 14:00:00', '2024-04-15 14:15:00', '2024-04-15 14:00:00'),

-- teacher2的考试记录
(7, 1, 1, 95, 1, 16, '2024-02-28 10:00:00', '2024-02-28 10:16:00', '2024-02-28 10:00:00'),
(7, 1, 1, 100, 1, 12, '2024-04-25 14:00:00', '2024-04-25 14:12:00', '2024-04-25 14:00:00'),
(7, 1, 1, 98, 1, 14, '2024-06-10 10:00:00', '2024-06-10 10:14:00', '2024-06-10 10:00:00'),

-- teacher3的考试记录
(18, 1, 1, 88, 1, 20, '2024-05-05 10:00:00', '2024-05-05 10:20:00', '2024-05-05 10:00:00'),
(18, 1, 1, 95, 1, 15, '2024-06-12 14:00:00', '2024-06-12 14:15:00', '2024-06-12 14:00:00'),

-- teacher4的考试记录
(19, 1, 1, 85, 1, 22, '2024-05-25 10:00:00', '2024-05-25 10:22:00', '2024-05-25 10:00:00'),
(19, 1, 1, 92, 1, 18, '2024-06-18 14:00:00', '2024-06-18 14:18:00', '2024-06-18 14:00:00');

-- =====================================================
-- 数据补充完成
-- =====================================================

-- =====================================================
-- 十一、教师功能相关表（作业、通知、任务）
-- =====================================================

-- 班级任务表
DROP TABLE IF EXISTS class_task;
CREATE TABLE class_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(20) NOT NULL COMMENT '任务类型：VIDEO-视频学习, TEST-测试, KNOWLEDGE-知识学习',
    creator_id BIGINT NOT NULL COMMENT '创建者ID',
    creator_name VARCHAR(50) COMMENT '创建者姓名',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    class_name VARCHAR(100) COMMENT '班级名称',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    total_students INT NOT NULL DEFAULT 0 COMMENT '总学生数',
    completed_students INT NOT NULL DEFAULT 0 COMMENT '已完成学生数',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未开始, 1-进行中, 2-已结束',
    description VARCHAR(500) COMMENT '任务描述',
    related_id BIGINT COMMENT '关联资源ID（视频/测试/知识）',
    related_name VARCHAR(200) COMMENT '关联资源名称',
    points INT NOT NULL DEFAULT 10 COMMENT '奖励积分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级任务表';

-- 任务完成记录表
DROP TABLE IF EXISTS task_completion;
CREATE TABLE task_completion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_name VARCHAR(50) COMMENT '学生姓名',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '完成状态：0-未完成, 1-已完成',
    score INT COMMENT '测试得分',
    complete_time DATETIME COMMENT '完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_task_student (task_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务完成记录表';

-- 作业表
DROP TABLE IF EXISTS homework;
CREATE TABLE homework (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作业ID',
    homework_name VARCHAR(200) NOT NULL COMMENT '作业名称',
    homework_type VARCHAR(20) NOT NULL DEFAULT 'ASSIGNMENT' COMMENT '作业类型：ASSIGNMENT-普通作业, ESSAY-论文, PRACTICE-实践',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    class_name VARCHAR(100) COMMENT '班级名称',
    creator_id BIGINT NOT NULL COMMENT '创建者ID',
    creator_name VARCHAR(50) COMMENT '创建者姓名',
    description VARCHAR(500) COMMENT '作业描述',
    requirements TEXT COMMENT '作业要求',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '截止时间',
    total_students INT NOT NULL DEFAULT 0 COMMENT '总学生数',
    submitted_students INT NOT NULL DEFAULT 0 COMMENT '已提交人数',
    graded_students INT NOT NULL DEFAULT 0 COMMENT '已评分人数',
    total_score INT NOT NULL DEFAULT 100 COMMENT '总分',
    pass_score INT NOT NULL DEFAULT 60 COMMENT '及格分数',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿, 1-已发布, 2-已截止, 3-已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- 作业提交表
DROP TABLE IF EXISTS homework_submission;
CREATE TABLE homework_submission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提交ID',
    homework_id BIGINT NOT NULL COMMENT '作业ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_name VARCHAR(50) COMMENT '学生姓名',
    student_no VARCHAR(50) COMMENT '学号',
    content TEXT COMMENT '提交内容',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    score INT COMMENT '得分',
    comment TEXT COMMENT '教师评语',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未提交, 1-已提交, 2-已批改',
    submit_time DATETIME COMMENT '提交时间',
    graded_time DATETIME COMMENT '批改时间',
    grader_id BIGINT COMMENT '批改人ID',
    grader_name VARCHAR(50) COMMENT '批改人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_homework_student (homework_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- 班级通知表
DROP TABLE IF EXISTS class_notice;
CREATE TABLE class_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    class_name VARCHAR(100) COMMENT '班级名称',
    notice_title VARCHAR(200) NOT NULL COMMENT '通知标题',
    notice_content TEXT NOT NULL COMMENT '通知内容',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    sender_name VARCHAR(50) COMMENT '发送者姓名',
    notice_type TINYINT NOT NULL DEFAULT 1 COMMENT '通知类型：1-反诈提醒 2-学习通知 3-班级公告',
    priority TINYINT NOT NULL DEFAULT 1 COMMENT '优先级：1-普通 2-重要 3-紧急',
    target_type TINYINT NOT NULL DEFAULT 1 COMMENT '目标类型：1-全班 2-指定学生',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已发布 2-已撤回',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级通知表';

-- 通知已读状态表
DROP TABLE IF EXISTS class_notice_read;
CREATE TABLE class_notice_read (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    notice_id BIGINT NOT NULL COMMENT '通知ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_name VARCHAR(50) COMMENT '学生姓名',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_notice_student (notice_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读状态表';

-- =====================================================
-- 十二、教师功能初始数据
-- =====================================================

-- 插入班级数据
INSERT INTO class_info (id, class_name, class_code, teacher_id, teacher_name, description, student_count, status, create_time) VALUES
(1, '反诈安全 1 班', 'FK001', 6, '张老师', '反诈安全教育1班，主要学习电信诈骗防范知识', 45, 1, NOW()),
(2, '反诈安全 2 班', 'FK002', 7, '李老师', '反诈安全教育2班，主要学习网络安全知识', 38, 1, NOW()),
(3, '反诈安全 3 班', 'FK003', 18, '王老师', '反诈安全教育3班，主要学习网络诈骗防范', 42, 1, NOW()),
(4, '反诈安全 4 班', 'FK004', 19, '赵老师', '反诈安全教育4班，主要学习金融诈骗防范', 35, 1, NOW());

-- 插入任务数据
INSERT INTO class_task (task_name, task_type, creator_id, creator_name, class_id, class_name, start_time, end_time, total_students, completed_students, status, description, related_id, related_name, points, create_time) VALUES
('电信诈骗防范视频学习', 'VIDEO', 6, '张老师', 1, '反诈安全 1 班', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), 45, 32, 1, '观看电信诈骗防范教育视频，了解常见诈骗手段', 1, '电信诈骗防范教程', 15, NOW()),
('网络安全知识学习', 'KNOWLEDGE', 7, '李老师', 2, '反诈安全 2 班', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), 38, 15, 1, '学习网络安全基础知识，提升防骗意识', 2, '网络安全知识手册', 10, NOW()),
('防诈骗知识测试', 'TEST', 6, '张老师', 1, '反诈安全 1 班', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 45, 0, 1, '完成防诈骗知识测试，检验学习成果', 3, '防诈骗测试卷A', 20, NOW()),
('AI换脸诈骗案例学习', 'KNOWLEDGE', 18, '王老师', 3, '反诈安全 3 班', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY), 42, 0, 0, '学习AI换脸诈骗案例，了解新型诈骗手段', 4, 'AI诈骗案例分析', 15, NOW()),
('校园贷防范视频', 'VIDEO', 7, '李老师', 2, '反诈安全 2 班', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 38, 35, 2, '观看校园贷防范视频，了解校园贷陷阱', 5, '校园贷防范教育', 10, DATE_SUB(NOW(), INTERVAL 10 DAY));

-- 插入任务完成记录
INSERT INTO task_completion (task_id, student_id, student_name, status, score, complete_time, create_time) VALUES
(1, 3, 'student1', 1, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(1, 4, 'student2', 1, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(1, 5, 'student3', 1, NULL, NOW(), NOW()),
(1, 11, 'student4', 0, NULL, NULL, NOW()),
(2, 12, 'student5', 1, NULL, NOW(), NOW()),
(2, 13, 'student6', 1, NULL, NOW(), NOW()),
(2, 14, 'student7', 0, NULL, NULL, NOW()),
(3, 3, 'student1', 0, NULL, NULL, NOW()),
(3, 4, 'student2', 0, NULL, NULL, NOW());

-- 插入作业数据
INSERT INTO homework (homework_name, homework_type, class_id, class_name, creator_id, creator_name, description, requirements, start_time, end_time, total_students, submitted_students, graded_students, total_score, pass_score, status) VALUES
('反诈知识学习心得', 'ESSAY', 1, '反诈安全 1 班', 6, '张老师', '撰写一篇关于反诈知识学习的心得体会', '字数要求：不少于800字，内容真实，观点明确', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 45, 32, 28, 100, 60, 1),
('校园贷危害分析报告', 'ASSIGNMENT', 1, '反诈安全 1 班', 6, '张老师', '分析校园贷的危害并提出防范建议', '分析角度：经济、心理、社会影响，不少于500字', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 45, 15, 10, 80, 50, 1),
('网络诈骗防范手抄报', 'PRACTICE', 2, '反诈安全 2 班', 7, '李老师', '制作一份关于网络诈骗防范的手抄报', '尺寸：A4大小，内容完整，图文并茂', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY), 38, 25, 20, 100, 60, 1);

-- 插入作业提交记录
INSERT INTO homework_submission (homework_id, student_id, student_name, student_no, content, score, comment, status, submit_time, graded_time) VALUES
(1, 3, 'student1', 'STU001001', '通过这次反诈知识学习，我深刻认识到电信诈骗的危害性。学习到了很多识别诈骗电话和短信的方法...', 92, '分析深入，观点明确，继续保持', 2, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 4, 'student2', 'STU001002', '在学习了反诈知识后，我意识到防范诈骗需要时刻保持警惕。特别是在网络购物时...', 85, '内容充实，有自己的思考', 2, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(1, 5, 'student3', 'STU001003', '通过学习，我掌握了如何识别虚假链接和钓鱼网站的方法。建议学校多开展此类活动...', 78, '建议增加案例分析', 2, NOW(), NOW()),
(1, 11, 'student4', 'STU001004', NULL, NULL, NULL, 0, NULL, NULL),
(2, 3, 'student1', 'STU001001', '校园贷看似便利，实则暗藏高利贷陷阱。一旦逾期，利滚利会让借款人背负沉重债务...', 88, '分析全面，建议实用', 2, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(2, 4, 'student2', 'STU001002', '校园贷的危害主要体现在：高额利息、暴力催收、个人信息泄露等方面...', 82, '条理清晰，建议可行', 2, NOW(), NOW());

-- 插入班级通知数据
INSERT INTO class_notice (class_id, class_name, notice_title, notice_content, sender_id, sender_name, notice_type, priority, status) VALUES
(1, '反诈安全 1 班', '警惕虚假购物诈骗', '近期发现有不法分子在二手平台发布虚假商品信息，请同学们提高警惕，不要轻信低价诱惑，遇到可疑情况及时向老师报告。', 6, '张老师', 1, 2, 1),
(1, '反诈安全 1 班', '本周学习任务提醒', '请同学们在本周内完成反诈知识视频学习和测验任务，截止时间为本周日18:00。', 6, '张老师', 2, 1, 1),
(1, '反诈安全 1 班', '班级活动通知', '本周五下午将举行反诈知识竞赛，请做好准备，届时会有精美礼品哦！', 6, '张老师', 3, 1, 1),
(2, '反诈安全 2 班', '谨防刷单诈骗', '近期网络刷单诈骗频发，请同学们不要轻信高回报的刷单兼职，任何要求垫资的刷单都是诈骗！', 7, '李老师', 1, 3, 1),
(2, '反诈安全 2 班', '作业提交提醒', '网络诈骗防范手抄报作业本周日截止，请还未提交的同学尽快完成并提交。', 7, '李老师', 2, 1, 1),
(3, '反诈安全 3 班', '新生入学安全提示', '欢迎新同学！请大家注意防范校园贷、电信诈骗等，遇到问题及时向老师求助。', 18, '王老师', 3, 1, 1);

-- 插入通知已读记录
INSERT INTO class_notice_read (notice_id, student_id, student_name, is_read, read_time, create_time) VALUES
(1, 3, 'student1', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(1, 4, 'student2', 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), NOW()),
(1, 5, 'student3', 1, NOW(), NOW()),
(1, 11, 'student4', 0, NULL, NOW()),
(2, 3, 'student1', 1, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(2, 4, 'student2', 1, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(3, 3, 'student1', 1, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(4, 12, 'student5', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(4, 13, 'student6', 0, NULL, NOW());

-- =====================================================
-- 教师功能数据补充完成
-- =====================================================
