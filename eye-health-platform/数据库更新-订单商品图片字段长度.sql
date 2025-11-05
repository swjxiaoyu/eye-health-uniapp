-- 修改订单商品表中的商品图片字段长度
-- 日期: 2024年1月
-- 问题: goods_image 字段长度不足，导致商品图片URL过长无法插入

-- 修改 goods_image 字段长度为 VARCHAR(500)
ALTER TABLE order_goods 
MODIFY COLUMN goods_image VARCHAR(500) COMMENT '商品图片';

-- 验证：查看表结构
DESC order_goods;

