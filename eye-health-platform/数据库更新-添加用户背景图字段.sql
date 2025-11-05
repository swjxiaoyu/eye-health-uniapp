-- 为用户信息表添加背景图字段
-- 日期: 2024年1月

-- 添加背景图URL字段
ALTER TABLE user_info 
ADD COLUMN background_image VARCHAR(500) COMMENT '背景图URL' AFTER avatar;

-- 验证：查看表结构
DESC user_info;

