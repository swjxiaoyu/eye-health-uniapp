-- 商品分类测试数据
INSERT INTO goods_category (id, name, parent_id, level, sort_order, icon, status, created_time, updated_time, deleted) VALUES
(1, '护眼产品', 0, 1, 1, '👁️', 1, NOW(), NOW(), 0),
(2, '保健品', 0, 1, 2, '💊', 1, NOW(), NOW(), 0),
(3, '医疗器械', 0, 1, 3, '🏥', 1, NOW(), NOW(), 0),
(4, '眼镜配件', 0, 1, 4, '👓', 1, NOW(), NOW(), 0);

-- 商品测试数据
INSERT INTO goods_info (id, name, category_id, price, original_price, stock, sales, description, images, specifications, usage_method, precautions, trace_code, status, created_time, updated_time, deleted) VALUES
(1, '护眼叶黄素软胶囊', 2, 89.00, 129.00, 100, 1234, '天然叶黄素，保护视网膜健康', '["/static/images/product1.jpg"]', '{"规格":"60粒装","口味":"原味"}', '每日1-2粒，饭后服用', '孕妇及哺乳期妇女慎用', 'EH2024001', 1, NOW(), NOW(), 0),
(2, '蓝光护目镜', 4, 199.00, NULL, 50, 856, '防蓝光，减少眼疲劳', '["/static/images/product2.jpg"]', '{"颜色":"黑色","尺寸":"标准"}', '长时间使用电子设备时佩戴', '避免剧烈运动时使用', 'EH2024002', 1, NOW(), NOW(), 0),
(3, '眼部按摩仪', 3, 299.00, 399.00, 30, 567, '智能按摩，缓解眼疲劳', '["/static/images/product3.jpg"]', '{"颜色":"白色","型号":"标准版"}', '每日使用15-20分钟', '眼部有炎症时暂停使用', 'EH2024003', 1, NOW(), NOW(), 0),
(4, '维生素A软胶囊', 2, 59.00, NULL, 200, 2341, '补充维生素A，维护视力健康', '["/static/images/product4.jpg"]', '{"规格":"30粒装","含量":"5000IU"}', '每日1粒，饭后服用', '不可过量服用', 'EH2024004', 1, NOW(), NOW(), 0),
(5, '护眼贴', 1, 39.00, NULL, 500, 3456, '冷敷护眼，缓解眼部疲劳', '["/static/images/product5.jpg"]', '{"规格":"10片装","材质":"无纺布"}', '每日1-2次，每次15-20分钟', '皮肤过敏者慎用', 'EH2024005', 1, NOW(), NOW(), 0),
(6, '视力训练仪', 3, 599.00, NULL, 20, 234, '科学训练，改善视力', '["/static/images/product6.jpg"]', '{"型号":"VT-200","功能":"多模式训练"}', '每日训练30分钟', '严格按照说明书使用', 'EH2024006', 1, NOW(), NOW(), 0);

-- 更新商品分类的ID序列
ALTER TABLE goods_category AUTO_INCREMENT = 5;
ALTER TABLE goods_info AUTO_INCREMENT = 7;
