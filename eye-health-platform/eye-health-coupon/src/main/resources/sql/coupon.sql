-- 优惠券表
CREATE TABLE `coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `type` tinyint(4) NOT NULL COMMENT '优惠券类型：1-满减券，2-折扣券，3-代金券',
  `discount_amount` decimal(10,2) DEFAULT NULL COMMENT '优惠金额',
  `discount_rate` decimal(3,2) DEFAULT NULL COMMENT '折扣率',
  `min_amount` decimal(10,2) DEFAULT NULL COMMENT '最低消费金额',
  `max_discount` decimal(10,2) DEFAULT NULL COMMENT '最大优惠金额',
  `total_count` int(11) NOT NULL DEFAULT '0' COMMENT '发放总数',
  `used_count` int(11) NOT NULL DEFAULT '0' COMMENT '已使用数量',
  `valid_start_time` datetime NOT NULL COMMENT '有效期开始时间',
  `valid_end_time` datetime NOT NULL COMMENT '有效期结束时间',
  `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '优惠券状态：0-禁用，1-启用',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_valid_time` (`valid_start_time`, `valid_end_time`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE `user_coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户优惠券ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `coupon_id` bigint(20) NOT NULL COMMENT '优惠券ID',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '优惠券状态：1-未使用，2-已使用，3-已过期',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint(20) DEFAULT NULL COMMENT '使用订单ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_status` (`status`),
  KEY `idx_order_id` (`order_id`),
  UNIQUE KEY `uk_user_coupon` (`user_id`, `coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 插入测试数据
INSERT INTO `coupon` (`name`, `type`, `discount_amount`, `discount_rate`, `min_amount`, `max_discount`, `status`, `valid_start_time`, `valid_end_time`, `total_count`, `used_count`) VALUES
('新用户专享券', 1, 10.00, NULL, 50.00, NULL, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1000, 0),
('满减优惠券', 1, 20.00, NULL, 100.00, NULL, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 500, 0),
('折扣优惠券', 2, NULL, 0.80, 200.00, 50.00, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 200, 0),
('代金券', 3, 30.00, NULL, 0.00, NULL, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1000, 0),
('节日特惠券', 1, 30.00, NULL, 150.00, NULL, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 300, 0);
