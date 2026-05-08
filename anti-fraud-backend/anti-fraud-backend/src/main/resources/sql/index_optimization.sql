-- ============================================================
-- 数据库索引优化脚本 - 完整版
-- 
-- 适用场景：高校反诈安全知识普及平台
-- 优化内容：
--   1. 单字段索引优化
--   2. 联合索引优化
--   3. 全文索引配置
--   4. 慢SQL优化建议
-- 
-- 使用说明：
--   1. 执行前请先备份数据库
--   2. 建议在业务低峰期执行
--   3. 大表添加索引建议使用 pt-online-schema-change
-- 
-- @author Anti Fraud Team
-- @date 2024
-- ============================================================

USE anti_fraud;

-- ============================================================
-- 第一部分：用户相关表索引优化
-- ============================================================

-- 用户表索引优化
-- 原有索引检查
-- SELECT INDEX_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = 'anti_fraud' AND TABLE_NAME = 'sys_user';

-- 用户名唯一索引（登录查询）
ALTER TABLE sys_user ADD UNIQUE INDEX uk_username (`username`) COMMENT '用户名唯一索引-登录查询';

-- 手机号唯一索引（手机号登录/验证）
ALTER TABLE sys_user ADD UNIQUE INDEX uk_phone (`phone`) COMMENT '手机号唯一索引-手机号查询';

-- 邮箱索引（邮箱登录/通知）
ALTER TABLE INDEX uk_email (`email`) COMMENT '邮箱索引-邮箱查询';

-- 角色索引（角色筛选）
ALTER TABLE sys_user ADD INDEX idx_role_id (`role_id`) COMMENT '角色索引-角色筛选';

-- 状态索引（状态筛选）
ALTER TABLE sys_user ADD INDEX idx_status (`status`) COMMENT '状态索引-状态筛选';

-- 积分索引（积分排行榜）
ALTER TABLE sys_user ADD INDEX idx_points (`points`) COMMENT '积分索引-积分排行';

-- 部门索引
ALTER TABLE sys_user ADD INDEX idx_department (`department`) COMMENT '部门索引-部门筛选';

-- 创建时间索引
ALTER TABLE sys_user ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引-时间范围';

-- 联合索引：角色+状态+创建时间
ALTER TABLE sys_user ADD INDEX idx_role_status_time (`role_id`, `status`, `create_time`) COMMENT '联合索引-角色状态时间查询';

-- ============================================================
-- 第二部分：知识内容表索引优化
-- ============================================================

-- 知识内容表
ALTER TABLE knowledge_content ADD INDEX idx_category_id (`category_id`) COMMENT '分类索引-分类查询';
ALTER TABLE knowledge_content ADD INDEX idx_status (`status`) COMMENT '状态索引-状态筛选';
ALTER TABLE knowledge_content ADD INDEX idx_audit_status (`audit_status`) COMMENT '审核状态索引';
ALTER TABLE knowledge_content ADD INDEX idx_view_count (`view_count`) COMMENT '浏览量索引-热门排行';
ALTER TABLE knowledge_content ADD INDEX idx_publish_time (`publish_time`) COMMENT '发布时间索引-时间排序';
ALTER TABLE knowledge_content ADD INDEX idx_is_top (`is_top`) COMMENT '置顶索引-置顶查询';

-- 联合索引：分类+状态+发布时间
ALTER TABLE knowledge_content ADD INDEX idx_cat_status_time (`category_id`, `status`, `publish_time`) COMMENT '联合索引-分类状态时间查询';

-- 联合索引：审核状态+发布时间
ALTER TABLE knowledge_content ADD INDEX idx_audit_pub_time (`audit_status`, `publish_time`) COMMENT '联合索引-审核时间查询';

-- 标题全文索引（需要MySQL 5.7+且配置了ngram分词器）
-- ALTER TABLE knowledge_content ADD FULLTEXT INDEX ft_title_content (`title`, `content`) WITH PARSER ngram COMMENT '标题内容全文索引';

-- ============================================================
-- 第三部分：举报表索引优化
-- ============================================================

-- 举报信息表
ALTER TABLE report_info ADD INDEX idx_report_time (`report_time`) COMMENT '举报时间索引-时间范围查询';
ALTER TABLE report_info ADD INDEX idx_status (`status`) COMMENT '状态索引-状态筛选';
ALTER TABLE report_info ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引-用户举报查询';
ALTER TABLE report_info ADD INDEX idx_risk_level (`risk_level`) COMMENT '风险等级索引';
ALTER TABLE report_info ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引';

-- 联合索引：状态+举报时间
ALTER TABLE report_info ADD INDEX idx_status_report_time (`status`, `report_time`) COMMENT '联合索引-状态时间范围查询';

-- 联合索引：风险等级+状态
ALTER TABLE report_info ADD INDEX idx_risk_status (`risk_level`, `status`) COMMENT '联合索引-风险状态查询';

-- ============================================================
-- 第四部分：预警表索引优化
-- ============================================================

-- 预警信息表
ALTER TABLE warning_info ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引-预警时间查询';
ALTER TABLE warning_info ADD INDEX idx_level (`warning_level`) COMMENT '预警级别索引-级别筛选';
ALTER TABLE warning_info ADD INDEX idx_status (`status`) COMMENT '状态索引-状态筛选';
ALTER TABLE warning_info ADD INDEX idx_publish_time (`publish_time`) COMMENT '发布时间索引';

-- 联合索引：级别+状态+发布时间
ALTER TABLE warning_info ADD INDEX idx_level_status_time (`warning_level`, `status`, `publish_time`) COMMENT '联合索引-级别状态时间查询';

-- ============================================================
-- 第五部分：学习记录表索引优化
-- ============================================================

-- 学习记录表
ALTER TABLE study_record ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引-用户学习记录';
ALTER TABLE study_record ADD INDEX idx_knowledge_id (`knowledge_id`) COMMENT '知识ID索引-知识学习统计';
ALTER TABLE study_record ADD INDEX idx_last_study_time (`last_study_time`) COMMENT '最后学习时间索引';

-- 联合索引：用户ID+知识ID+创建时间
ALTER TABLE study_record ADD INDEX idx_user_knowledge_time (`user_id`, `knowledge_id`, `create_time`) COMMENT '联合索引-用户学习某知识的时间';

-- 联合索引：用户ID+最后学习时间
ALTER TABLE study_record ADD INDEX idx_user_last_time (`user_id`, `last_study_time`) COMMENT '联合索引-用户最近学习';

-- ============================================================
-- 第六部分：测试记录表索引优化
-- ============================================================

-- 测试记录表
ALTER TABLE test_record ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引-用户答题记录';
ALTER TABLE test_record ADD INDEX idx_paper_id (`paper_id`) COMMENT '试卷ID索引';
ALTER TABLE test_record ADD INDEX idx_submit_time (`submit_time`) COMMENT '提交时间索引';
ALTER TABLE test_record ADD INDEX idx_score (`score`) COMMENT '分数索引-分数统计';

-- 联合索引：用户ID+试卷ID
ALTER TABLE test_record ADD INDEX idx_user_paper (`user_id`, `paper_id`) COMMENT '联合索引-用户某次测试记录';

-- 联合索引：用户ID+提交时间
ALTER TABLE test_record ADD INDEX idx_user_submit_time (`user_id`, `submit_time`) COMMENT '联合索引-用户测试历史';

-- ============================================================
-- 第七部分：讲座/活动表索引优化
-- ============================================================

-- 讲座信息表
ALTER TABLE lecture ADD INDEX idx_start_time (`start_time`) COMMENT '开始时间索引-讲座时间查询';
ALTER TABLE lecture ADD INDEX idx_status (`status`) COMMENT '状态索引-状态筛选';
ALTER TABLE lecture ADD INDEX idx_category_id (`category_id`) COMMENT '分类索引';

-- 联合索引：状态+开始时间
ALTER TABLE lecture ADD INDEX idx_status_start_time (`status`, `start_time`) COMMENT '联合索引-状态时间查询';

-- 活动表
ALTER TABLE activity_info ADD INDEX idx_status (`status`) COMMENT '状态索引';
ALTER TABLE activity_info ADD INDEX idx_start_time (`start_time`) COMMENT '开始时间索引';
ALTER TABLE activity_info ADD INDEX idx_end_time (`end_time`) COMMENT '结束时间索引';

-- 联合索引：状态+开始时间+结束时间
ALTER TABLE activity_info ADD INDEX idx_status_time_range (`status`, `start_time`, `end_time`) COMMENT '联合索引-活动查询';

-- ============================================================
-- 第八部分：积分记录表索引优化
-- ============================================================

-- 积分记录表
ALTER TABLE points_record ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引';
ALTER TABLE points_record ADD INDEX idx_type (`type`) COMMENT '类型索引';
ALTER TABLE points_record ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引';

-- 联合索引：用户ID+类型+创建时间
ALTER TABLE points_record ADD INDEX idx_user_type_time (`user_id`, `type`, `create_time`) COMMENT '联合索引-用户积分明细';

-- ============================================================
-- 第九部分：作品表索引优化
-- ============================================================

-- 作品表
ALTER TABLE works ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引-用户作品查询';
ALTER TABLE works ADD INDEX idx_status (`status`) COMMENT '审核状态索引';
ALTER TABLE works ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引';

-- 联合索引：用户ID+状态
ALTER TABLE works ADD INDEX idx_user_status (`user_id`, `status`) COMMENT '联合索引-用户作品状态';

-- ============================================================
-- 第十部分：学习薄弱点表索引优化
-- ============================================================

-- 学习薄弱点表
ALTER TABLE learning_weakness ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引';
ALTER TABLE learning_weakness ADD INDEX idx_category (`category`) COMMENT '分类索引';
ALTER TABLE learning_weakness ADD INDEX idx_correct_rate (`correct_rate`) COMMENT '正确率索引';

-- 联合索引：用户ID+分类
ALTER TABLE learning_weakness ADD INDEX idx_user_category (`user_id`, `category`) COMMENT '联合索引-用户薄弱点';

-- ============================================================
-- 第十一部分：其他表索引优化
-- ============================================================

-- 活动报名表
ALTER TABLE activity_registration ADD INDEX idx_activity_id (`activity_id`) COMMENT '活动ID索引';
ALTER TABLE activity_registration ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引';
ALTER TABLE activity_registration ADD INDEX idx_status (`status`) COMMENT '状态索引';

-- 联合索引：活动ID+用户ID
ALTER TABLE activity_registration ADD INDEX idx_activity_user (`activity_id`, `user_id`) COMMENT '联合索引-报名查询';

-- 演练记录表
ALTER TABLE simulation_record ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引';
ALTER TABLE simulation_record ADD INDEX idx_scene_id (`scene_id`) COMMENT '场景ID索引';
ALTER TABLE simulation_record ADD INDEX idx_end_time (`end_time`) COMMENT '结束时间索引';

-- 导出任务表
ALTER TABLE export_task ADD INDEX idx_user_id (`user_id`) COMMENT '用户ID索引';
ALTER TABLE export_task ADD INDEX idx_status (`status`) COMMENT '状态索引';
ALTER TABLE export_task ADD INDEX idx_create_time (`create_time`) COMMENT '创建时间索引';

-- ============================================================
-- 第十二部分：全文索引（Elasticsearch替代方案）
-- ============================================================

-- 说明：以下全文索引仅作为备选方案
-- 建议使用Elasticsearch进行全文检索，性能更优

-- 知识内容标题全文索引
-- ALTER TABLE knowledge_content ADD FULLTEXT INDEX ft_title (`title`) COMMENT '标题全文索引';

-- 知识内容标题+摘要全文索引
-- ALTER TABLE knowledge_content ADD FULLTEXT INDEX ft_title_summary (`title`, `summary`) COMMENT '标题摘要全文索引';

-- 举报描述全文索引
-- ALTER TABLE report_info ADD FULLTEXT INDEX ft_description (`description`) COMMENT '举报描述全文索引';

-- ============================================================
-- 第十三部分：索引优化验证
-- ============================================================

-- 查看所有索引
-- SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME, NON_UNIQUE 
-- FROM information_schema.STATISTICS 
-- WHERE TABLE_SCHEMA = 'anti_fraud' 
-- ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

-- 查看索引使用情况（需要开启performance_schema）
-- SELECT object_schema, object_name, index_name, count_star, sum_timer_wait 
-- FROM performance_schema.table_io_waits_summary_by_index_usage 
-- WHERE object_schema = 'anti_fraud' 
-- ORDER BY sum_timer_wait DESC;

-- 检查未使用的索引
-- SELECT object_schema, object_name, index_name 
-- FROM performance_schema.table_io_waits_summary_by_index_usage 
-- WHERE index_name IS NOT NULL 
--   AND count_star = 0 
--   AND object_schema = 'anti_fraud';

-- ============================================================
-- 第十四部分：慢SQL优化建议
-- ============================================================

-- 1. 用户登录查询优化（使用uk_username索引）
-- 优化前：SELECT * FROM sys_user WHERE username = 'xxx' OR phone = 'xxx'
-- 优化后：使用uk_username和uk_phone分别查询后UNION

-- 2. 举报列表查询优化（使用idx_status_report_time索引）
-- 优化前：SELECT * FROM report_info WHERE status = 1 ORDER BY create_time DESC
-- 优化后：确保使用idx_status_report_time联合索引

-- 3. 学习进度统计优化（使用idx_user_knowledge_time索引）
-- 优化前：SELECT COUNT(*) FROM study_record WHERE user_id = ? AND knowledge_id = ?
-- 优化后：确保使用idx_user_knowledge_time索引

-- 4. 分页查询优化
-- 优化前：SELECT * FROM knowledge_content LIMIT 10000, 10
-- 优化后：使用游标分页或ID分页

-- ============================================================
-- 执行完成
-- ============================================================

-- ANALYZE TABLE sys_user;
-- ANALYZE TABLE knowledge_content;
-- ANALYZE TABLE report_info;
-- ANALYZE TABLE warning_info;
-- ANALYZE TABLE study_record;
-- ANALYZE TABLE test_record;
