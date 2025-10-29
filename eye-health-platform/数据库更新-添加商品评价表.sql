-- 商品评价表
CREATE TABLE IF NOT EXISTS `goods_review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `rating` INT NOT NULL COMMENT '评分(1-5)',
  `comment` TEXT COMMENT '评价内容',
  `tags` VARCHAR(500) COMMENT '评价标签，逗号分隔',
  `images` TEXT COMMENT '评价图片，JSON格式',
  `status` INT DEFAULT 1 COMMENT '状态 1-正常 0-删除',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  INDEX `idx_order_id` (`order_id`),
  INDEX `idx_goods_id` (`goods_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- 为order_info表添加commented字段
ALTER TABLE `order_info` 
ADD COLUMN `commented` INT DEFAULT 0 COMMENT '是否已评价 0-未评价 1-已评价';

