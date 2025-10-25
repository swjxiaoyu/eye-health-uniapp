-- 创建用户收藏表
CREATE TABLE IF NOT EXISTS `user_favorites` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `goods_id` bigint(20) NOT NULL COMMENT '商品ID',
    `type` int(11) NOT NULL DEFAULT '1' COMMENT '收藏类型：1-商品，2-文章，3-服务',
    `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`, `type`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_goods_id` (`goods_id`),
    KEY `idx_type` (`type`),
    KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 插入一些测试数据
INSERT INTO `user_favorites` (`user_id`, `goods_id`, `type`, `created_time`, `updated_time`, `deleted`) VALUES
(1, 1, 1, NOW(), NOW(), 0),
(1, 2, 1, NOW(), NOW(), 0),
(1, 3, 1, NOW(), NOW(), 0);
