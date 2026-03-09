-- ========================================
-- 陪玩平台数据库初始化脚本
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS companion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE companion_db;

-- ========================================
-- 1. 服务类型表
-- ========================================
CREATE TABLE IF NOT EXISTS service_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '服务类型ID',
    name VARCHAR(100) NOT NULL UNIQUE COMMENT '服务类型名称（如：唱歌、游戏、陪逛街等）',
    icon VARCHAR(500) COMMENT '服务类型图标URL',
    sort INT DEFAULT 0 COMMENT '排序字段（数值越小越靠前）',
    status TINYINT DEFAULT 1 COMMENT '状态（0-禁用,1-启用）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_status (status),
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务类型表';

-- ========================================
-- 2. 用户表
-- ========================================
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号（注册登录凭证）',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别（0-未知,1-男,2-女）',
    birthday DATE COMMENT '出生日期',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色（0-购买者,1-提供者,2-管理员）',
    real_name_status TINYINT DEFAULT 0 COMMENT '实名认证状态（0-未认证,1-已认证）',
    status TINYINT DEFAULT 0 COMMENT '用户状态（0-正常,1-封禁）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_phone (phone),
    INDEX idx_status (status),
    INDEX idx_role (role),
    INDEX idx_real_name_status (real_name_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户基础信息表';

-- ========================================
-- 3. 实名认证表
-- ========================================
CREATE TABLE IF NOT EXISTS real_name_auth (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '认证记录ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    real_name VARCHAR(100) NOT NULL COMMENT '真实姓名',
    id_card VARCHAR(18) NOT NULL UNIQUE COMMENT '身份证号',
    face_image_url VARCHAR(500) COMMENT '人脸认证照片URL',
    auth_status TINYINT DEFAULT 0 COMMENT '认证状态（0-待审核,1-通过,2-驳回）',
    auth_time DATETIME COMMENT '认证通过时间',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交申请时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_user_id (user_id),
    INDEX idx_auth_status (auth_status),
    INDEX idx_id_card (id_card),

    CONSTRAINT fk_real_name_auth_user FOREIGN KEY (user_id)
        REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实名认证表';

-- ========================================
-- 4. 协议签署记录表
-- ========================================
CREATE TABLE IF NOT EXISTS agreement_sign (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '签署记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    agreement_type TINYINT NOT NULL COMMENT '协议类型（1-陪玩协议,2-押金规则,3-隐私政策）',
    sign_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签署时间',
    ip_address VARCHAR(50) COMMENT '签署时的IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理信息（设备/浏览器）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',

    INDEX idx_user_id (user_id),
    INDEX idx_agreement_type (agreement_type),
    INDEX idx_sign_time (sign_time),

    CONSTRAINT fk_agreement_sign_user FOREIGN KEY (user_id)
        REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='协议签署记录表';

-- ========================================
-- 5. 服务提供者详情表
-- ========================================
CREATE TABLE IF NOT EXISTS provider_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '提供者详情ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID（关联用户表）',
    service_types JSON NOT NULL COMMENT '服务类型ID列表（JSON数组，如[1,2,3]）',
    skills JSON COMMENT '技能列表（JSON数组，如["唱歌","游戏","舞蹈"]）',
    equipment JSON COMMENT '拥有的设备列表（JSON数组，如["麦克风","耳机","游戏手柄"]）',
    height INT COMMENT '身高（单位：cm）',
    introduction LONGTEXT COMMENT '个人介绍/自我描述',
    photos JSON COMMENT '展示照片URL列表（JSON数组，首张为封面）',
    avg_score DECIMAL(3, 2) DEFAULT 0 COMMENT '平均评分（0-5）',
    review_count INT DEFAULT 0 COMMENT '评价数量',
    deposit_status TINYINT DEFAULT 0 COMMENT '押金状态（0-未缴纳,1-已缴纳）',
    deposit_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '已缴押金金额（元）',
    is_verified TINYINT DEFAULT 0 COMMENT '是否通过平台人工审核（0-未审核,1-已通过,2-已驳回）',
    verified_time DATETIME COMMENT '审核通过时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_user_id (user_id),
    INDEX idx_deposit_status (deposit_status),
    INDEX idx_avg_score (avg_score),
    INDEX idx_is_verified (is_verified),

    CONSTRAINT fk_provider_detail_user FOREIGN KEY (user_id)
        REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务提供者详情表';

-- ========================================
-- 6. 订单表
-- ========================================
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号（业务单号，用于对账）',
    buyer_id BIGINT NOT NULL COMMENT '购买者ID（女性用户）',
    provider_id BIGINT NOT NULL COMMENT '服务提供者ID',
    service_type_id BIGINT NOT NULL COMMENT '服务类型ID',
    service_location VARCHAR(500) NOT NULL COMMENT '服务地点（具体位置）',
    service_start_time DATETIME NOT NULL COMMENT '服务开始时间',
    service_end_time DATETIME NOT NULL COMMENT '服务结束时间',
    service_duration INT COMMENT '实际服务时长（分钟）',
    price DECIMAL(10, 2) NOT NULL COMMENT '服务价格（元）',
    status TINYINT DEFAULT 0 COMMENT '订单状态（0-待接单,1-已接单,2-进行中,3-已完成,4-已取消,5-已退款）',
    cancellation_reason VARCHAR(500) COMMENT '取消原因',
    remark VARCHAR(500) COMMENT '备注信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '订单创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',

    INDEX idx_buyer_id (buyer_id),
    INDEX idx_provider_id (provider_id),
    INDEX idx_status (status),
    INDEX idx_service_type_id (service_type_id),
    INDEX idx_create_time (create_time),
    INDEX idx_service_start_time (service_start_time),

    CONSTRAINT fk_orders_buyer FOREIGN KEY (buyer_id)
        REFERENCES user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_provider FOREIGN KEY (provider_id)
        REFERENCES user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_service_type FOREIGN KEY (service_type_id)
        REFERENCES service_type(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ========================================
-- 7. 支付记录表
-- ========================================
CREATE TABLE IF NOT EXISTS payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '支付记录ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '支付金额（元）',
    payment_method TINYINT NOT NULL COMMENT '支付方式（1-支付宝,2-微信支付,3-银行卡,4-余额）',
    status TINYINT DEFAULT 0 COMMENT '支付状态（0-待支付,1-已支付,2-支付失败,3-退款中,4-已退款）',
    transaction_id VARCHAR(100) COMMENT '第三方交易ID',
    refund_id VARCHAR(100) COMMENT '退款ID',
    refund_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '已退款金额',
    refund_reason VARCHAR(500) COMMENT '退款原因',
    remark VARCHAR(500) COMMENT '备注',
    paid_time DATETIME COMMENT '支付完成时间',
    refunded_time DATETIME COMMENT '退款完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_order_id (order_id),
    INDEX idx_status (status),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_create_time (create_time),

    CONSTRAINT fk_payment_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- ========================================
-- 8. 用户评价表
-- ========================================
CREATE TABLE IF NOT EXISTS review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    order_id BIGINT NOT NULL UNIQUE COMMENT '订单ID',
    reviewer_id BIGINT NOT NULL COMMENT '评价人ID',
    reviewed_id BIGINT NOT NULL COMMENT '被评价人ID',
    score TINYINT NOT NULL COMMENT '评分（1-5）',
    content VARCHAR(500) COMMENT '评价内容',
    tags JSON COMMENT '评价标签（JSON数组）',
    anonymous TINYINT DEFAULT 0 COMMENT '是否匿名（0-实名,1-匿名）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_order_id (order_id),
    INDEX idx_reviewed_id (reviewed_id),
    INDEX idx_reviewer_id (reviewer_id),
    INDEX idx_create_time (create_time),

    CONSTRAINT fk_review_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE RESTRICT,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id)
        REFERENCES user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_review_reviewed FOREIGN KEY (reviewed_id)
        REFERENCES user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户评价表';

-- ========================================
-- 9. 投诉举报表
-- ========================================
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '投诉ID',
    order_id BIGINT COMMENT '关联订单ID',
    complainer_id BIGINT NOT NULL COMMENT '投诉人ID',
    complained_id BIGINT NOT NULL COMMENT '被投诉人ID',
    complaint_type TINYINT NOT NULL COMMENT '投诉类型（1-服务态度,2-服务质量,3-欺诈,4-骚扰,5-其他）',
    content LONGTEXT NOT NULL COMMENT '投诉内容',
    images JSON COMMENT '证据截图URL列表',
    status TINYINT DEFAULT 0 COMMENT '处理状态（0-待处理,1-处理中,2-已驳回,3-已解决）',
    handle_result VARCHAR(500) COMMENT '处理结果',
    handler_id BIGINT COMMENT '处理人（管理员）ID',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投诉时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_complainer_id (complainer_id),
    INDEX idx_complained_id (complained_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),

    CONSTRAINT fk_complaint_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE SET NULL,
    CONSTRAINT fk_complaint_complainer FOREIGN KEY (complainer_id)
        REFERENCES user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaint_complained FOREIGN KEY (complained_id)
        REFERENCES user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投诉举报表';

-- ========================================
-- 初始化服务类型数据
-- ========================================
INSERT INTO service_type (name, icon, sort, status) VALUES
('唱歌陪唱', 'https://example.com/icons/singing.png', 1, 1),
('游戏陪玩', 'https://example.com/icons/gaming.png', 2, 1),
('陪逛街', 'https://example.com/icons/shopping.png', 3, 1),
('陪吃饭', 'https://example.com/icons/dining.png', 4, 1),
('看电影', 'https://example.com/icons/movie.png', 5, 1),
('陪旅游', 'https://example.com/icons/travel.png', 6, 1),
('聊天倾听', 'https://example.com/icons/chat.png', 7, 1);

-- ========================================
-- 数据库初始化完成
-- ========================================
