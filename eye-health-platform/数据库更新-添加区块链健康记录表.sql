-- =====================================================
-- 眼健康区块链数据表
-- 用于保存用户提交到区块链的眼健康数据记录
-- =====================================================

-- 1. 区块链健康记录表
CREATE TABLE IF NOT EXISTS `blockchain_health_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `wallet_address` VARCHAR(42) NOT NULL COMMENT '钱包地址',
    `eye_exam_data` TEXT COMMENT '验光单数据',
    `daily_habits` TEXT COMMENT '日常用眼习惯',
    `medication_record` TEXT COMMENT '用药记录',
    `transaction_hash` VARCHAR(66) NOT NULL COMMENT '交易哈希',
    `block_number` BIGINT COMMENT '区块号',
    `block_hash` VARCHAR(66) COMMENT '区块哈希',
    `network` VARCHAR(20) DEFAULT 'Polygon' COMMENT '网络类型',
    `timestamp` BIGINT COMMENT '时间戳',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (`user_id`) REFERENCES `user_info`(`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_wallet_address` (`wallet_address`),
    INDEX `idx_transaction_hash` (`transaction_hash`),
    INDEX `idx_block_number` (`block_number`),
    INDEX `idx_timestamp` (`timestamp`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区块链健康记录表';

-- 2. 数据授权表（用于管理数据授权）
CREATE TABLE IF NOT EXISTS `blockchain_data_authorization` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '授权ID',
    `owner_id` BIGINT NOT NULL COMMENT '数据所有者用户ID',
    `authorized_address` VARCHAR(42) NOT NULL COMMENT '被授权地址',
    `authorization_type` VARCHAR(20) DEFAULT 'health_data' COMMENT '授权类型',
    `duration` INT DEFAULT 604800 COMMENT '授权时长（秒），默认7天',
    `expire_time` DATETIME COMMENT '过期时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-已撤销 1-有效',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (`owner_id`) REFERENCES `user_info`(`id`),
    INDEX `idx_owner_id` (`owner_id`),
    INDEX `idx_authorized_address` (`authorized_address`),
    INDEX `idx_status` (`status`),
    INDEX `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区块链数据授权表';

-- 3. 添加注释说明
ALTER TABLE `blockchain_health_record` 
COMMENT='区块链健康记录表 - 保存用户提交到区块链的眼健康数据，包含交易哈希和区块信息';

ALTER TABLE `blockchain_data_authorization` 
COMMENT='区块链数据授权表 - 管理用户数据授权给其他地址访问的权限';

-- 4. 示例数据（可选，用于测试）
-- INSERT INTO `blockchain_health_record` 
-- (`user_id`, `wallet_address`, `eye_exam_data`, `daily_habits`, `medication_record`, `transaction_hash`, `block_number`, `network`, `timestamp`)
-- VALUES
-- (1, '0x2a1a0f3E9FE021b7C838c3B66f5588c22165b8F9', '左眼-500度，右眼-450度', '每天用眼8小时，经常熬夜', '叶黄素每日一粒', '0x1234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef', 12345678, 'Polygon', UNIX_TIMESTAMP());

