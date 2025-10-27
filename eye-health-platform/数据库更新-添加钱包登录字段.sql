-- 为用户信息表添加钱包登录相关字段
-- 日期: 2024年1月

-- 1. 添加钱包地址字段
ALTER TABLE user_info 
ADD COLUMN wallet_address VARCHAR(42) UNIQUE COMMENT '钱包地址 0x开头的以太坊地址' AFTER status;

-- 2. 添加登录类型字段
ALTER TABLE user_info 
ADD COLUMN login_type TINYINT DEFAULT 0 COMMENT '登录类型 0-传统登录 1-MetaMask 2-WalletConnect' AFTER wallet_address;

-- 3. 添加钱包地址索引
ALTER TABLE user_info 
ADD INDEX idx_wallet_address (wallet_address);

-- 4. 添加登录类型索引
ALTER TABLE user_info 
ADD INDEX idx_login_type (login_type);

-- 验证：查看表结构
DESC user_info;

-- 检查索引
SHOW INDEX FROM user_info;

