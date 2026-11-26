CREATE DATABASE IF NOT EXISTS qingcheng_market_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE qingcheng_market_demo;

SET NAMES utf8mb4;


CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
    username VARCHAR(30) NOT NULL COMMENT '登录账号',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname VARCHAR(30) NOT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    student_no VARCHAR(30) DEFAULT NULL COMMENT '学号',
    school VARCHAR(60) DEFAULT NULL COMMENT '学校',
    college VARCHAR(60) DEFAULT NULL COMMENT '学院',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(60) DEFAULT NULL COMMENT '邮箱',
    student_verified TINYINT NOT NULL DEFAULT 0 COMMENT '学生认证：0 未认证，1 已认证',
    credit_score INT NOT NULL DEFAULT 100 COMMENT '信用分',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1 正常，0 停用',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_user_username (username),
    UNIQUE KEY uk_user_student_no (student_no),
    KEY idx_user_role (role),
    KEY idx_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类主键',
    name VARCHAR(30) NOT NULL COMMENT '分类名称',
    icon VARCHAR(40) DEFAULT NULL COMMENT '前端图标标识',
    sort INT NOT NULL DEFAULT 99 COMMENT '排序值',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_category_name (name),
    KEY idx_category_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品主键',
    seller_id BIGINT NOT NULL COMMENT '卖家用户主键',
    category_id BIGINT NOT NULL COMMENT '分类主键',
    title VARCHAR(80) NOT NULL COMMENT '商品标题',
    description TEXT NOT NULL COMMENT '商品描述',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '购入原价',
    condition_level VARCHAR(20) NOT NULL COMMENT '成色',
    trade_location VARCHAR(80) NOT NULL COMMENT '交易地点',
    status VARCHAR(20) NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE/OFF_SHELF/LOCKED/SOLD/DELETED',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览数',
    favorite_count INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    search_text VARCHAR(500) DEFAULT NULL COMMENT '拼音及首字母检索串',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_product_seller (seller_id),
    KEY idx_product_category (category_id),
    KEY idx_product_status (status),
    KEY idx_product_price (price),
    KEY idx_product_created (created_at),
    FULLTEXT KEY ft_product_search (title, description, search_text) WITH PARSER ngram,
    CONSTRAINT fk_product_seller FOREIGN KEY (seller_id) REFERENCES sys_user (id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE product_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片主键',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    url VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    KEY idx_image_product (product_id),
    CONSTRAINT fk_image_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

CREATE TABLE favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏主键',
    user_id BIGINT NOT NULL COMMENT '用户主键',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_favorite_user_product (user_id, product_id),
    KEY idx_favorite_product (product_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_favorite_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE product_view (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '浏览记录主键',
    user_id BIGINT NOT NULL COMMENT '用户主键',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    created_at DATETIME NOT NULL,
    KEY idx_view_user_time (user_id, created_at),
    KEY idx_view_product (product_id),
    CONSTRAINT fk_view_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_view_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品浏览记录表';

CREATE TABLE product_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '留言主键',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    user_id BIGINT NOT NULL COMMENT '留言用户',
    parent_id BIGINT DEFAULT NULL COMMENT '父留言主键',
    content VARCHAR(300) NOT NULL COMMENT '留言内容',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 正常，0 隐藏',
    created_at DATETIME NOT NULL,
    KEY idx_message_product (product_id),
    KEY idx_message_user_time (user_id, created_at),
    CONSTRAINT fk_message_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT fk_message_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品留言表';

CREATE TABLE trade_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单主键',
    order_no VARCHAR(30) NOT NULL COMMENT '订单号',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    buyer_id BIGINT NOT NULL COMMENT '买家主键',
    seller_id BIGINT NOT NULL COMMENT '卖家主键',
    amount DECIMAL(10,2) NOT NULL COMMENT '成交金额',
    status VARCHAR(20) NOT NULL COMMENT 'PENDING_CONFIRM/PENDING_TRADE/COMPLETED/CANCELLED',
    remark VARCHAR(200) DEFAULT NULL COMMENT '买家留言',
    trade_location VARCHAR(80) DEFAULT NULL COMMENT '交易地点快照',
    delivery_method VARCHAR(20) NOT NULL DEFAULT 'OFFLINE' COMMENT '交付方式：OFFLINE 面交，ONLINE 线上',
    cancel_reason VARCHAR(100) DEFAULT NULL COMMENT '取消原因',
    buyer_confirmed TINYINT NOT NULL DEFAULT 0 COMMENT '买家确认：0/1',
    seller_confirmed TINYINT NOT NULL DEFAULT 0 COMMENT '卖家确认：0/1',
    confirmed_at DATETIME DEFAULT NULL COMMENT '卖家接单时间',
    completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
    cancelled_at DATETIME DEFAULT NULL COMMENT '取消时间',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_product (product_id),
    KEY idx_order_buyer (buyer_id, created_at),
    KEY idx_order_seller (seller_id, created_at),
    KEY idx_order_status (status),
    CONSTRAINT fk_order_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES sys_user (id),
    CONSTRAINT fk_order_seller FOREIGN KEY (seller_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易订单表';

CREATE TABLE review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价主键',
    order_id BIGINT NOT NULL COMMENT '订单主键',
    product_id BIGINT NOT NULL COMMENT '商品主键',
    reviewer_id BIGINT NOT NULL COMMENT '评价人',
    reviewee_id BIGINT NOT NULL COMMENT '被评价人',
    rating TINYINT NOT NULL COMMENT '1-5 分',
    tags VARCHAR(80) DEFAULT NULL COMMENT '评价标签',
    content VARCHAR(300) DEFAULT NULL COMMENT '评价内容',
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_review_order_reviewer (order_id, reviewer_id),
    KEY idx_review_product (product_id),
    KEY idx_review_reviewee (reviewee_id),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES trade_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id),
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易评价表';

CREATE TABLE credit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '信用流水主键',
    user_id BIGINT NOT NULL COMMENT '用户主键',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单',
    change_value INT NOT NULL COMMENT '变动值',
    reason VARCHAR(100) NOT NULL COMMENT '变动原因',
    created_at DATETIME NOT NULL,
    KEY idx_credit_user (user_id, created_at),
    CONSTRAINT fk_credit_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用分流水表';

CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置主键',
    config_key VARCHAR(60) NOT NULL COMMENT '配置键',
    config_value VARCHAR(100) NOT NULL COMMENT '配置值',
    description VARCHAR(120) DEFAULT NULL COMMENT '说明',
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
