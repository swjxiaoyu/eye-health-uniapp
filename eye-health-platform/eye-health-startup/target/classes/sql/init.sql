-- Eye Health Platform 数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS eye_health_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE eye_health_platform;

-- 1. 用户信息表
CREATE TABLE user_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    uuid VARCHAR(36) NOT NULL UNIQUE COMMENT '用户UUID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
    birthday DATE COMMENT '生日',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 2. 用户地址表
CREATE TABLE user_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '收货人电话',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认地址 0-否 1-是',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- 3. 商品分类表
CREATE TABLE goods_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    level TINYINT DEFAULT 1 COMMENT '分类层级',
    sort_order INT DEFAULT 0 COMMENT '排序',
    icon VARCHAR(255) COMMENT '分类图标',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_level (level),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 4. 商品信息表
CREATE TABLE goods_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    original_price DECIMAL(10,2) COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sales INT DEFAULT 0 COMMENT '销量',
    description TEXT COMMENT '商品描述',
    images TEXT COMMENT '商品图片JSON',
    specifications TEXT COMMENT '规格参数JSON',
    usage_method TEXT COMMENT '使用方法',
    precautions TEXT COMMENT '注意事项',
    trace_code VARCHAR(100) COMMENT '溯源编码',
    status TINYINT DEFAULT 1 COMMENT '状态 0-下架 1-上架',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (category_id) REFERENCES goods_category(id),
    INDEX idx_category_id (category_id),
    INDEX idx_price (price),
    INDEX idx_status (status),
    INDEX idx_trace_code (trace_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- 5. 订单信息表
CREATE TABLE order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    status TINYINT DEFAULT 1 COMMENT '订单状态 1-待支付 2-已支付 3-已发货 4-已完成 5-已取消',
    pay_time DATETIME COMMENT '支付时间',
    ship_time DATETIME COMMENT '发货时间',
    complete_time DATETIME COMMENT '完成时间',
    cancel_time DATETIME COMMENT '取消时间',
    cancel_reason VARCHAR(255) COMMENT '取消原因',
    remark VARCHAR(500) COMMENT '订单备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单信息表';

-- 6. 订单商品表
CREATE TABLE order_goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    goods_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    goods_image VARCHAR(255) COMMENT '商品图片',
    goods_price DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    quantity INT NOT NULL COMMENT '购买数量',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (order_id) REFERENCES order_info(id),
    FOREIGN KEY (goods_id) REFERENCES goods_info(id),
    INDEX idx_order_id (order_id),
    INDEX idx_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- 7. 购物车表
CREATE TABLE shopping_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '数量',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    FOREIGN KEY (goods_id) REFERENCES goods_info(id),
    UNIQUE KEY uk_user_goods (user_id, goods_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 8. 健康档案表
CREATE TABLE health_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '档案ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '档案名称',
    age INT COMMENT '年龄',
    gender TINYINT COMMENT '性别 0-未知 1-男 2-女',
    height DECIMAL(5,2) COMMENT '身高(cm)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    left_eye_vision DECIMAL(3,1) COMMENT '左眼视力',
    right_eye_vision DECIMAL(3,1) COMMENT '右眼视力',
    eye_pressure DECIMAL(4,1) COMMENT '眼压',
    eye_diseases TEXT COMMENT '眼部疾病史',
    medications TEXT COMMENT '用药情况',
    allergies TEXT COMMENT '过敏史',
    notes TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康档案表';

-- 9. 视力检测记录表
CREATE TABLE vision_test_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    profile_id BIGINT COMMENT '健康档案ID',
    test_type VARCHAR(50) NOT NULL COMMENT '检测类型',
    left_eye_result DECIMAL(3,1) COMMENT '左眼结果',
    right_eye_result DECIMAL(3,1) COMMENT '右眼结果',
    test_result TEXT COMMENT '检测结果JSON',
    test_time DATETIME NOT NULL COMMENT '检测时间',
    notes TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    FOREIGN KEY (profile_id) REFERENCES health_profile(id),
    INDEX idx_user_id (user_id),
    INDEX idx_test_time (test_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视力检测记录表';

-- 10. 用户收藏表
CREATE TABLE user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    FOREIGN KEY (goods_id) REFERENCES goods_info(id),
    UNIQUE KEY uk_user_goods (user_id, goods_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 11. 优惠券表
CREATE TABLE coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    type TINYINT NOT NULL COMMENT '类型 1-满减券 2-折扣券 3-代金券',
    discount_amount DECIMAL(10,2) COMMENT '优惠金额',
    discount_rate DECIMAL(3,2) COMMENT '折扣率',
    min_amount DECIMAL(10,2) COMMENT '最低消费金额',
    max_discount DECIMAL(10,2) COMMENT '最大优惠金额',
    total_count INT NOT NULL COMMENT '发放总数',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    valid_start_time DATETIME NOT NULL COMMENT '有效期开始时间',
    valid_end_time DATETIME NOT NULL COMMENT '有效期结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    INDEX idx_status (status),
    INDEX idx_valid_time (valid_start_time, valid_end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 12. 用户优惠券表
CREATE TABLE user_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status TINYINT DEFAULT 1 COMMENT '状态 1-未使用 2-已使用 3-已过期',
    used_time DATETIME COMMENT '使用时间',
    order_id BIGINT COMMENT '使用订单ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user_info(id),
    FOREIGN KEY (coupon_id) REFERENCES coupon(id),
    FOREIGN KEY (order_id) REFERENCES order_info(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 初始化数据

-- 商品分类初始化
INSERT INTO goods_category (name, parent_id, level, sort_order, icon, status) VALUES
('护眼产品', 0, 1, 1, '👁️', 1),
('眼部护理', 0, 1, 2, '💧', 1),
('视力检测', 0, 1, 3, '🔍', 1),
('保健品', 0, 1, 4, '💊', 1);

INSERT INTO goods_category (name, parent_id, level, sort_order, icon, status) VALUES
('护眼仪', 1, 2, 1, '🔧', 1),
('眼贴', 1, 2, 2, '📄', 1),
('眼罩', 1, 2, 3, '😴', 1),
('眼药水', 2, 2, 1, '💧', 1),
('洗眼液', 2, 2, 2, '🧴', 1);

-- 示例商品数据
INSERT INTO goods_info (name, category_id, price, original_price, stock, description, images, trace_code, status) VALUES
('智能护眼仪', 5, 299.00, 399.00, 100, '智能护眼仪，缓解眼部疲劳，采用先进的红外热敷技术，有效改善眼部血液循环', '["https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=300&h=200&fit=crop&crop=center"]', 'EYE001', 1),
('草本眼贴', 6, 59.00, 79.00, 200, '天然草本眼贴，舒缓眼部疲劳，含有多种中草药精华，安全无刺激', '["https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=300&h=200&fit=crop&crop=center"]', 'EYE002', 1),
('蒸汽眼罩', 7, 39.00, 49.00, 150, '蒸汽眼罩，助眠护眼，持续发热40分钟，缓解眼部疲劳', '["https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=300&h=200&fit=crop&crop=center"]', 'EYE003', 1),
('护眼眼药水', 8, 29.00, 39.00, 300, '护眼眼药水，缓解眼部干涩，不含防腐剂，温和不刺激', '["https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=300&h=200&fit=crop&crop=center"]', 'EYE004', 1),
('洗眼液', 9, 45.00, 55.00, 250, '温和洗眼液，清洁眼部，去除杂质，保持眼部清洁', '["https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=300&h=200&fit=crop&crop=center"]', 'EYE005', 1);

-- 优惠券初始化
INSERT INTO coupon (name, type, discount_amount, min_amount, total_count, valid_start_time, valid_end_time, status) VALUES
('新用户专享券', 1, 20.00, 100.00, 1000, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('满减优惠券', 1, 50.00, 300.00, 500, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('护眼产品折扣券', 2, NULL, NULL, 200, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1);

-- 创建测试用户
INSERT INTO user_info (uuid, username, password, email, phone, nickname, status) VALUES
('test-uuid-001', 'testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'test@example.com', '13800138000', '测试用户', 1);

