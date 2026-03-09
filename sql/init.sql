-- 创建数据库
CREATE DATABASE IF NOT EXISTS companion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE companion_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar_url VARCHAR(500) COMMENT '头像URL',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    gender TINYINT COMMENT '性别(1-男,2-女)',
    age INT COMMENT '年龄',
    id_card VARCHAR(18) UNIQUE COMMENT '身份证号',
    real_name_status TINYINT DEFAULT 0 COMMENT '实名认证状态(0-未认证,1-已认证,2-认证中)',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色(0-购买者,1-提供者)',
    bio VARCHAR(500) COMMENT '个人简介',
    status TINYINT DEFAULT 1 COMMENT '用户状态(1-活跃,0-非活跃,2-封禁)',
    deposit_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '押金金额',
    balance DECIMAL(10, 2) DEFAULT 0 COMMENT '账户余额',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志(0-正常,1-删除)',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_role (role),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    buyer_id BIGINT NOT NULL COMMENT '购买者ID',
    provider_id BIGINT NOT NULL COMMENT '提供者ID',
    service_type TINYINT NOT NULL COMMENT '服务类型',
    service_location VARCHAR(500) NOT NULL COMMENT '服务地点',
    service_start_time DATETIME NOT NULL COMMENT '服务开始时间',
    service_end_time DATETIME NOT NULL COMMENT '服务结束时间',
    service_duration INT COMMENT '服务时长（分钟）',
    price DECIMAL(10, 2) NOT NULL COMMENT '服务价格',
    status TINYINT DEFAULT 0 COMMENT '订单状态(0-待接单,1-已接单,2-进行中,3-已完成,4-已取消,5-已退款)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_provider_id (provider_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 支付表
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '支付ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
    payment_method TINYINT NOT NULL COMMENT '支付方式(1-支付宝,2-微信,3-银行卡)',
    status TINYINT DEFAULT 0 COMMENT '支付状态(0-待支付,1-已支付,2-支付失败,3-退款中,4-已退款)',
    transaction_id VARCHAR(100) COMMENT '交易ID',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_order_id (order_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付表';
