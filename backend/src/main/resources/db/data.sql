USE qingcheng_market_demo;
SET NAMES utf8mb4;

INSERT INTO category (id, name, icon, sort, status, created_at) VALUES
(1, '教材书籍', 'Reading', 10, 1, NOW()),
(2, '数码电子', 'Monitor', 20, 1, NOW()),
(3, '生活电器', 'HomeFilled', 30, 1, NOW()),
(4, '运动户外', 'Basketball', 40, 1, NOW()),
(5, '代步出行', 'Bicycle', 50, 1, NOW()),
(6, '宿舍家具', 'OfficeBuilding', 60, 1, NOW()),
(7, '美妆个护', 'MagicStick', 70, 1, NOW()),
(8, '其他闲置', 'More', 80, 1, NOW());

INSERT INTO system_config (config_key, config_value, description, updated_at) VALUES
('credit.good', '2', '好评（4-5 分）信用加分', NOW()),
('credit.neutral', '0', '中评（3 分）信用变动', NOW()),
('credit.bad', '-3', '差评（1-2 分）信用扣分', NOW());
