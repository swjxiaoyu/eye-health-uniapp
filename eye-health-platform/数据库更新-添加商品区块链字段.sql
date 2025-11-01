-- 数据库更新脚本：为商品表添加区块链相关字段
-- 执行时间：请根据实际情况更新

USE eye_health_platform;

-- 添加区块链产品ID字段
ALTER TABLE goods_info 
ADD COLUMN product_id VARCHAR(100) COMMENT '区块链产品ID（用于区块链注册）' AFTER trace_code;

-- 添加制造商字段
ALTER TABLE goods_info 
ADD COLUMN manufacturer VARCHAR(200) COMMENT '制造商' AFTER product_id;

-- 添加批次号字段
ALTER TABLE goods_info 
ADD COLUMN batch_number VARCHAR(100) COMMENT '批次号' AFTER manufacturer;

-- 添加生产日期字段（Unix时间戳）
ALTER TABLE goods_info 
ADD COLUMN production_date BIGINT COMMENT '生产日期（Unix时间戳）' AFTER batch_number;

-- 添加过期日期字段（Unix时间戳）
ALTER TABLE goods_info 
ADD COLUMN expiry_date BIGINT COMMENT '过期日期（Unix时间戳）' AFTER production_date;

-- 添加区块链交易哈希字段
ALTER TABLE goods_info 
ADD COLUMN blockchain_tx_hash VARCHAR(100) COMMENT '区块链交易哈希' AFTER expiry_date;

-- 添加区块链注册状态字段
ALTER TABLE goods_info 
ADD COLUMN blockchain_registered TINYINT DEFAULT 0 COMMENT '是否已注册到区块链 0-否 1-是' AFTER blockchain_tx_hash;

-- 添加索引
ALTER TABLE goods_info ADD INDEX idx_product_id (product_id);
ALTER TABLE goods_info ADD INDEX idx_blockchain_registered (blockchain_registered);

-- 查看表结构
DESC goods_info;

