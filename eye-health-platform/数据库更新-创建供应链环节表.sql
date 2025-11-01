-- 数据库更新脚本：创建供应链环节表
-- 执行时间：请根据实际情况更新

USE eye_health_platform;

-- 创建供应链环节表
CREATE TABLE IF NOT EXISTS supply_chain_step (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    product_id VARCHAR(100) NOT NULL COMMENT '产品ID（区块链产品ID）',
    goods_id BIGINT COMMENT '关联的商品ID（关联goods_info表）',
    step_name VARCHAR(100) NOT NULL COMMENT '环节名称（如：原料采购、生产制造、质量检测、包装入库、发货配送）',
    location VARCHAR(200) NOT NULL COMMENT '位置',
    operator VARCHAR(100) NOT NULL COMMENT '操作员',
    notes TEXT COMMENT '备注信息',
    blockchain_tx_hash VARCHAR(100) COMMENT '区块链交易哈希（如果已注册到区块链）',
    blockchain_registered TINYINT DEFAULT 0 COMMENT '是否已注册到区块链 0-否 1-是',
    step_order INT DEFAULT 0 COMMENT '环节顺序（用于排序）',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    
    INDEX idx_product_id (product_id),
    INDEX idx_goods_id (goods_id),
    INDEX idx_blockchain_registered (blockchain_registered),
    INDEX idx_step_order (step_order),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应链环节表';

-- 查看表结构
DESC supply_chain_step;

-- 示例数据（可选）
-- INSERT INTO supply_chain_step (product_id, goods_id, step_name, location, operator, notes, step_order) 
-- VALUES ('EYE-2025-001', 1, '原料采购', '北京市朝阳区XX仓库', '张三', '原料采购完成', 1);

