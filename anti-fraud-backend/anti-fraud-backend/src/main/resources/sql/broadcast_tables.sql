-- ============================================================
-- 广播表（字典表、配置表）
-- 
-- 说明：
-- 广播表是一类特殊的表，数据量小但在所有分片中都保留一份
-- 适用于：字典表、配置表、枚举表等
-- 
-- @author Anti Fraud Team
-- ============================================================

USE anti_fraud;

-- ============================================================
-- 1. 系统字典表
-- ============================================================

CREATE TABLE IF NOT EXISTS `sys_dict` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dict_type` varchar(50) NOT NULL COMMENT '字典类型',
  `dict_code` varchar(50) NOT NULL COMMENT '字典编码',
  `dict_label` varchar(100) NOT NULL COMMENT '字典标签',
  `dict_value` varchar(100) NOT NULL COMMENT '字典值',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`dict_type`, `dict_code`),
  KEY `idx_dict_type` (`dict_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典表';

-- ============================================================
-- 2. 系统配置表
-- ============================================================

CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `config_type` varchar(20) DEFAULT 'string' COMMENT '配置类型: string, number, boolean, json',
  `config_name` varchar(100) NOT NULL COMMENT '配置名称',
  `config_group` varchar(50) DEFAULT 'default' COMMENT '配置分组',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`),
  KEY `idx_config_group` (`config_group`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ============================================================
-- 3. 地区编码表
-- ============================================================

CREATE TABLE IF NOT EXISTS `area_code` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `area_code` varchar(20) NOT NULL COMMENT '地区编码',
  `area_name` varchar(100) NOT NULL COMMENT '地区名称',
  `parent_code` varchar(20) DEFAULT NULL COMMENT '父级编码',
  `area_level` tinyint(4) DEFAULT '1' COMMENT '地区级别: 1-省, 2-市, 3-区/县',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_area_code` (`area_code`),
  KEY `idx_parent_code` (`parent_code`),
  KEY `idx_area_level` (`area_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地区编码表';

-- ============================================================
-- 4. 反欺诈类型表
-- ============================================================

CREATE TABLE IF NOT EXISTS `fraud_type` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type_code` varchar(50) NOT NULL COMMENT '类型编码',
  `type_name` varchar(100) NOT NULL COMMENT '类型名称',
  `type_description` text COMMENT '类型描述',
  `risk_level` tinyint(4) DEFAULT '1' COMMENT '风险等级: 1-低, 2-中, 3-高, 4-极高',
  `icon_url` varchar(255) DEFAULT NULL COMMENT '图标URL',
  `keywords` varchar(500) DEFAULT NULL COMMENT '关键词（逗号分隔）',
  `case_count` int(11) DEFAULT '0' COMMENT '案件数量',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`),
  KEY `idx_risk_level` (`risk_level`),
  KEY `idx_status` (`status`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反欺诈类型表';

-- ============================================================
-- 5. 插入初始化数据
-- ============================================================

-- 系统字典数据
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_label`, `dict_value`, `sort_order`, `status`) VALUES
-- 用户状态
('user_status', 'NORMAL', '正常', '1', 1, 1),
('user_status', 'DISABLED', '禁用', '0', 2, 1),
-- 用户角色
('user_role', 'ADMIN', '管理员', 'admin', 1, 1),
('user_role', 'TEACHER', '教师', 'teacher', 2, 1),
('user_role', 'STUDENT', '学生', 'student', 3, 1),
-- 举报状态
('report_status', 'PENDING', '待处理', '0', 1, 1),
('report_status', 'PROCESSING', '处理中', '1', 2, 1),
('report_status', 'RESOLVED', '已处理', '2', 3, 1),
('report_status', 'REJECTED', '已驳回', '3', 4, 1),
-- 举报风险等级
('risk_level', 'LOW', '低', '0', 1, 1),
('risk_level', 'MEDIUM', '中', '1', 2, 1),
('risk_level', 'HIGH', '高', '2', 3, 1),
('risk_level', 'CRITICAL', '极高', '3', 4, 1),
-- 预警级别
('warning_level', 'INFO', '提示', '0', 1, 1),
('warning_level', 'WARNING', '警告', '1', 2, 1),
('warning_level', 'DANGER', '危险', '2', 3, 1),
('warning_level', 'CRITICAL', '严重', '3', 4, 1);

-- 系统配置数据
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `config_name`, `config_group`, `status`) VALUES
('site_name', '高校反诈安全知识普及平台', 'string', '网站名称', 'basic', 1),
('site_logo', '/static/logo.png', 'string', '网站Logo', 'basic', 1),
('copyright', '©2024 Anti Fraud Platform', 'string', '版权信息', 'basic', 1),
('page_size', '10', 'number', '默认分页大小', 'basic', 1),
('upload_max_size', '104857600', 'number', '文件上传大小限制', 'upload', 1),
('es_sync_interval', '3600000', 'number', 'ES同步间隔(ms)', 'search', 1),
('cache_enabled', 'true', 'boolean', '是否启用缓存', 'cache', 1),
('cache_ttl', '3600', 'number', '缓存TTL(秒)', 'cache', 1);

-- 地区编码数据（示例）
INSERT INTO `area_code` (`area_code`, `area_name`, `parent_code`, `area_level`, `status`) VALUES
('110000', '北京市', NULL, 1, 1),
('110100', '市辖区', '110000', 2, 1),
('310000', '上海市', NULL, 1, 1),
('310100', '市辖区', '310000', 2, 1),
('440000', '广东省', NULL, 1, 1),
('440100', '广州市', '440000', 2, 1),
('440300', '深圳市', '440000', 2, 1);

-- 反欺诈类型数据
INSERT INTO `fraud_type` (`type_code`, `type_name`, `type_description`, `risk_level`, `keywords`, `sort_order`, `status`) VALUES
('TELEPHONE_FRAUD', '电话诈骗', '冒充熟人、公检法等电话诈骗', 3, '电话,冒充,转账', 1, 1),
('ONLINE_FRAUD', '网络诈骗', '网络购物、兼职刷单等诈骗', 3, '网络,刷单,购物', 2, 1),
('SMS_FRAUD', '短信诈骗', '中奖、积分兑换等短信诈骗', 2, '短信,中奖,兑换', 3, 1),
('INVESTMENT_FRAUD', '投资诈骗', '虚假投资平台、高收益陷阱', 4, '投资,高收益,平台', 4, 1),
('LOAN_FRAUD', '贷款诈骗', '无抵押贷款、注销网贷诈骗', 3, '贷款,无抵押,注销', 5, 1),
('GAME_FRAUD', '游戏诈骗', '游戏装备、账号交易诈骗', 2, '游戏,装备,交易', 6, 1),
('SOCIAL_FRAUD', '社交诈骗', '杀猪盘、网恋诈骗', 4, '网恋,杀猪盘,社交', 7, 1),
('DEFRAUD_FAMILY', '冒充熟人诈骗', '冒充老师、朋友等熟人诈骗', 3, '冒充,熟人,老师', 8, 1);
