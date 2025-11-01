-- 数据库更新脚本：为管理员表添加钱包登录字段
-- 执行时间：请根据实际情况更新

USE eye_health_platform;

-- 添加钱包地址字段
ALTER TABLE admin_user 
ADD COLUMN wallet_address VARCHAR(42) UNIQUE COMMENT '钱包地址 0x开头的以太坊地址' AFTER status;

-- 添加登录类型字段
ALTER TABLE admin_user 
ADD COLUMN login_type TINYINT DEFAULT 0 COMMENT '登录类型 0-传统登录 1-MetaMask 2-WalletConnect' AFTER wallet_address;

-- 添加索引
ALTER TABLE admin_user ADD INDEX idx_wallet_address (wallet_address);
ALTER TABLE admin_user ADD INDEX idx_login_type (login_type);

-- 查看表结构
DESC admin_user;

