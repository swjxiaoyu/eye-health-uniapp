-- 创建轮播图表
CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) DEFAULT NULL COMMENT '标题',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `image` VARCHAR(500) NOT NULL COMMENT '图片URL',
  `link_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
  `link_type` TINYINT(1) DEFAULT 0 COMMENT '链接类型 0-无链接 1-商品详情 2-分类页面 3-外部链接',
  `link_value` VARCHAR(200) DEFAULT NULL COMMENT '链接值（商品ID、分类ID或外部URL）',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序顺序，数字越小越靠前',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `click_count` INT(11) DEFAULT 0 COMMENT '点击次数',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_sort_order` (`sort_order`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 插入默认数据
INSERT INTO `banner` (`title`, `description`, `image`, `link_url`, `link_type`, `sort_order`, `status`) VALUES
('守护您的眼部健康', '专业眼科服务，呵护双眼', 'https://via.placeholder.com/750x300/27ae60/ffffff?text=眼健康平台', '/pages/health-record/health-record', 0, 1, 1),
('区块链产品溯源', '真伪验证，品质保障', 'https://via.placeholder.com/750x300/3498db/ffffff?text=区块链溯源', '/pages/product-trace-blockchain/product-trace-blockchain', 0, 2, 1),
('AI智能推荐', '个性化眼健康方案', 'https://via.placeholder.com/750x300/9b59b6/ffffff?text=AI智能推荐', '/pages/ai-recommend/ai-recommend', 0, 3, 1);

