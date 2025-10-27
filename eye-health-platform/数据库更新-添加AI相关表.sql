-- AI模块相关表创建脚本
-- 数据库名：eye_health_platform

-- 1. AI推荐记录表
CREATE TABLE IF NOT EXISTS `ai_recommendation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '推荐ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recommendation_type` VARCHAR(50) NOT NULL COMMENT '推荐类型：product/advice/exercise/diet',
    `content` TEXT NOT NULL COMMENT '推荐内容',
    `goods_id` BIGINT COMMENT '推荐商品ID（如果是商品推荐）',
    `goods_name` VARCHAR(255) COMMENT '推荐商品名称',
    `goods_price` DECIMAL(10, 2) COMMENT '推荐商品价格',
    `goods_image` VARCHAR(500) COMMENT '推荐商品图片',
    `reason` TEXT COMMENT '推荐理由',
    `score` INT DEFAULT 5 COMMENT '推荐分数 1-10',
    `is_viewed` TINYINT(1) DEFAULT 0 COMMENT '是否已查看 0-未查看 1-已查看',
    `is_adopted` TINYINT(1) DEFAULT 0 COMMENT '是否已采纳 0-未采纳 1-已采纳',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_recommendation_type` (`recommendation_type`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI推荐记录表';

-- 2. AI聊天会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(255) NOT NULL COMMENT '会话标题',
    `session_type` VARCHAR(50) NOT NULL COMMENT '会话类型：chat/advice/vision/analysis',
    `last_message_time` DATETIME COMMENT '最后消息时间',
    `message_count` INT DEFAULT 0 COMMENT '消息数量',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_session_type` (`session_type`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI聊天会话表';

-- 3. AI聊天记录表
CREATE TABLE IF NOT EXISTS `chat_history` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `message_type` VARCHAR(20) NOT NULL COMMENT '消息类型：user/ai',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI聊天记录表';

-- 4. 眼健康分析结果表
CREATE TABLE IF NOT EXISTS `eye_health_analysis` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分析ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `analysis_type` VARCHAR(50) NOT NULL COMMENT '分析类型：daily/weekly/monthly/trend',
    `analysis_date` DATE NOT NULL COMMENT '分析日期',
    `health_score` INT COMMENT '整体健康评分 1-100',
    `vision_trend` VARCHAR(255) COMMENT '视力变化趋势',
    `fatigue_index` DECIMAL(5, 2) COMMENT '眼疲劳指数',
    `usage_habit_score` INT COMMENT '用眼习惯评分',
    `exercise_completion_rate` DECIMAL(5, 2) COMMENT '护眼操完成率',
    `risk_level` VARCHAR(20) COMMENT '风险等级：low/medium/high',
    `main_issues` TEXT COMMENT '主要问题',
    `improvement_suggestions` TEXT COMMENT '改善建议',
    `analysis_result` TEXT COMMENT '分析结果JSON',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_analysis_type` (`analysis_type`),
    INDEX `idx_analysis_date` (`analysis_date`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='眼健康分析结果表';

-- 插入测试数据（可选）
-- 为用户ID=5插入一个测试推荐记录
INSERT INTO `ai_recommendation` (
    `user_id`, 
    `recommendation_type`, 
    `content`, 
    `reason`, 
    `score`, 
    `is_viewed`, 
    `is_adopted`
) VALUES (
    5,
    'product',
    '推荐使用叶黄素胶囊，有效保护视力',
    '基于您的眼部健康状况，推荐使用此产品',
    8,
    0,
    0
);

