-- 测试用户数据
INSERT INTO user_info (uuid, username, password, email, phone, nickname, avatar, gender, birthday, status, created_time, updated_time) VALUES
('test_user_001', 'testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'test@example.com', '13800138000', '测试用户', '/static/images/default-avatar.png', 1, '1990-01-01', 1, NOW(), NOW()),
('test_user_002', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@example.com', '13800138001', '管理员', '/static/images/admin-avatar.png', 1, '1985-05-15', 1, NOW(), NOW()),
('test_user_003', 'demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'demo@example.com', '13800138002', '演示用户', '/static/images/demo-avatar.png', 2, '1992-08-20', 1, NOW(), NOW());

-- 测试商品数据
INSERT INTO goods_category (name, description, sort_order, status, created_time, updated_time) VALUES
('护眼保健品', '各种护眼保健品', 1, 1, NOW(), NOW()),
('护目镜', '蓝光护目镜、防辐射眼镜', 2, 1, NOW(), NOW()),
('眼部按摩仪', '各种眼部按摩设备', 3, 1, NOW(), NOW()),
('视力检测设备', '家用视力检测工具', 4, 1, NOW(), NOW());

-- 测试商品信息
INSERT INTO goods_info (name, description, category_id, price, original_price, stock, sales, image, images, status, created_time, updated_time) VALUES
('护眼叶黄素软胶囊', '富含叶黄素和玉米黄质，有效保护视网膜', 1, 89.00, 120.00, 100, 25, '/static/images/lutein-capsules.jpg', '["/static/images/lutein-capsules-1.jpg","/static/images/lutein-capsules-2.jpg"]', 1, NOW(), NOW()),
('蓝光护目镜', '有效过滤蓝光，保护眼睛', 2, 199.00, 299.00, 50, 15, '/static/images/blue-light-glasses.jpg', '["/static/images/blue-light-glasses-1.jpg","/static/images/blue-light-glasses-2.jpg"]', 1, NOW(), NOW()),
('眼部按摩仪', '智能眼部按摩，缓解眼疲劳', 3, 299.00, 399.00, 30, 8, '/static/images/eye-massager.jpg', '["/static/images/eye-massager-1.jpg","/static/images/eye-massager-2.jpg"]', 1, NOW(), NOW()),
('家用视力表', '标准视力检测表，居家必备', 4, 39.00, 59.00, 200, 45, '/static/images/vision-chart.jpg', '["/static/images/vision-chart-1.jpg","/static/images/vision-chart-2.jpg"]', 1, NOW(), NOW());

-- 测试优惠券
INSERT INTO coupon (name, type, discount_value, min_amount, max_discount, total_count, used_count, start_time, end_time, status, created_time, updated_time) VALUES
('新用户专享券', 1, 10.00, 50.00, 10.00, 1000, 0, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW(), NOW()),
('满减优惠券', 2, 20.00, 200.00, 20.00, 500, 0, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1, NOW(), NOW()),
('折扣优惠券', 3, 0.8, 100.00, 50.00, 200, 0, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, NOW(), NOW());

-- 测试健康档案
INSERT INTO health_profile (user_id, name, gender, birthday, phone, email, address, emergency_contact, emergency_phone, medical_history, allergies, current_medications, created_time, updated_time) VALUES
(1, '测试用户', 1, '1990-01-01', '13800138000', 'test@example.com', '北京市朝阳区', '张三', '13900139000', '无', '无', '无', NOW(), NOW()),
(2, '管理员', 1, '1985-05-15', '13800138001', 'admin@example.com', '上海市浦东新区', '李四', '13900139001', '无', '无', '无', NOW(), NOW()),
(3, '演示用户', 2, '1992-08-20', '13800138002', 'demo@example.com', '广州市天河区', '王五', '13900139002', '无', '无', '无', NOW(), NOW());

-- 测试视力检测记录
INSERT INTO vision_test_record (user_id, left_eye_vision, right_eye_vision, test_date, test_type, notes, created_time, updated_time) VALUES
(1, 1.0, 1.0, NOW(), 1, '正常视力', NOW(), NOW()),
(1, 0.8, 0.9, DATE_SUB(NOW(), INTERVAL 1 MONTH), 1, '轻微下降', NOW(), NOW()),
(2, 1.2, 1.2, NOW(), 1, '视力良好', NOW(), NOW()),
(3, 0.6, 0.7, NOW(), 1, '需要配镜', NOW(), NOW());
