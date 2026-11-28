USE qingcheng_market_demo;
SET NAMES utf8mb4;

-- 可选教学演示数据：2 个账号和 6 件在售商品。
-- 演示账号密码均为 Demo123!，只用于本地教学库，不要用于公开环境。
INSERT INTO sys_user
    (id, username, password, nickname, student_no, school, college, credit_score, role, status, created_at, updated_at)
VALUES
    (1, 'demo_seller', '$2a$10$XYXTh1OTpSCbX9so1WxCFObLZYV9FIMlNbUqh0G5yGi.u4qNPA.c2',
     '林小满', '20260001', '青橙大学', '计算机学院', 100, 'USER', 1, NOW(), NOW()),
    (2, 'demo_buyer', '$2a$10$HDp/J4dnylV6LforwwlLLeE0vI5SOgAlZA90b.DehrCYWO7reIU3u',
     '陈一鸣', '20260002', '青橙大学', '软件学院', 100, 'USER', 1, NOW(), NOW());

INSERT INTO product
    (id, seller_id, category_id, title, description, price, original_price, condition_level,
     trade_location, status, view_count, favorite_count, search_text, created_at, updated_at)
VALUES
    (1, 1, 1, '高等数学 同济第七版 上下册',
     '大一高数教材，笔记完整，无缺页，适合期末复习。', 25.00, 89.00, '轻微使用痕迹',
     '青橙大学图书馆门口', 'ON_SALE', 36, 5,
     'gaodengshuxue tongjidiqiban shangxiace gdsxtjdqbsxc', NOW(), NOW()),
    (2, 2, 1, 'Java 程序设计 第5版',
     '课程教材，重点章节有划线，附一份课堂笔记。', 18.00, 68.00, '几乎全新',
     '青橙大学三食堂门口', 'ON_SALE', 24, 3,
     'java chengxusheji di5ban javacsjsd5b', NOW(), NOW()),
    (3, 2, 3, '宿舍护眼台灯',
     '三档调光，可夹床架，毕业出，功能正常。', 35.00, 99.00, '轻微使用痕迹',
     '青橙大学 6 号宿舍楼下', 'ON_SALE', 18, 2,
     'sushehuyantaideng sshytd', NOW(), NOW()),
    (4, 1, 5, '捷安特山地自行车',
     '毕业出，变速正常，刹车已保养，可校内试骑。', 260.00, 899.00, '明显使用痕迹',
     '青橙大学东门车棚', 'ON_SALE', 52, 8,
     'jieanteshandizixingche jatsdzxc', NOW(), NOW()),
    (5, 1, 1, '大学英语 读写教程 第三册',
     '附听力二维码，少量笔记，无破损。', 10.00, 45.00, '全新',
     '青橙大学图书馆门口', 'ON_SALE', 12, 1,
     'daxueyingyu duxiejiaocheng dxyydxjc', NOW(), NOW()),
    (6, 2, 2, '科学计算器',
     '考试可用，含电池，按键灵敏。', 15.00, 58.00, '轻微使用痕迹',
     '青橙大学教学楼 A 座', 'ON_SALE', 9, 1,
     'kexuejisuanqi kxjsq', NOW(), NOW());

INSERT INTO product_image (product_id, url, sort_order) VALUES
    (1, '/demo/book-math.svg', 0),
    (2, '/demo/book-java.svg', 0),
    (3, '/demo/lamp.svg', 0),
    (4, '/demo/bike.svg', 0),
    (5, '/demo/book-english.svg', 0),
    (6, '/demo/calculator.svg', 0);
