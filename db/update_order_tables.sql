-- ========================================
-- 陪玩平台 - 订单相关表更新脚本
-- ========================================
-- 注：如果仍使用旧的orders/review/complaint表，请先删除并重建；
-- 或直接运行本脚本覆盖原有表结构

USE companion_db;

-- ========================================
-- 删除旧表（如果存在）
-- ========================================
DROP TABLE IF EXISTS order_track;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS complaint;
DROP TABLE IF EXISTS orders;

-- ========================================
-- 1. 订单表（新版本）
-- ========================================
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号（唯一）',
    buyer_id BIGINT NOT NULL COMMENT '购买者ID',
    provider_id BIGINT NOT NULL COMMENT '陪玩者ID',
    service_type INT COMMENT '服务类型（1-陪玩，2-陪吃，3-陪购，4-其他）',
    service_date VARCHAR(20) COMMENT '服务日期',
    start_time VARCHAR(10) COMMENT '开始时间（HH:mm格式）',
    end_time VARCHAR(10) COMMENT '结束时间（HH:mm格式）',
    location_poi LONGTEXT COMMENT '服务地点POI（JSON格式）',
    service_locations LONGTEXT COMMENT '服务地点坐标列表（JSON格式）',
    amount DECIMAL(10, 2) COMMENT '订单金额',
    deposit_amount DECIMAL(10, 2) COMMENT '提供者押金金额',
    platform_fee DECIMAL(10, 2) COMMENT '平台手续费',
    status INT DEFAULT 0 COMMENT '订单状态（0-待接单，1-待服务，2-服务中，3-待评价，4-已完成，5-已取消，6-投诉中）',
    pay_status INT DEFAULT 0 COMMENT '支付状态（0-未支付，1-已支付，2-已退款）',
    pay_time DATETIME COMMENT '支付时间',
    cancel_reason VARCHAR(500) COMMENT '取消原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志（0-正常，1-删除）',

    INDEX idx_buyer_id (buyer_id),
    INDEX idx_provider_id (provider_id),
    INDEX idx_status (status),
    INDEX idx_pay_status (pay_status),
    INDEX idx_order_no (order_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ========================================
-- 2. 订单轨迹表（电子围栏）
-- ========================================
CREATE TABLE IF NOT EXISTS order_track (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '轨迹ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    latitude DOUBLE COMMENT '纬度',
    longitude DOUBLE COMMENT '经度',
    location_desc VARCHAR(500) COMMENT '位置描述',
    is_in_fence INT DEFAULT 1 COMMENT '是否在围栏内（1-是，0-否）',
    record_type INT DEFAULT 2 COMMENT '记录类型（1-订单开始，2-巡检点，3-异常告警，4-订单结束）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志（0-正常，1-删除）',

    INDEX idx_order_id (order_id),
    INDEX idx_is_in_fence (is_in_fence),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单轨迹表（电子围栏位置追踪）';

-- ========================================
-- 3. 评价表（新版本）
-- ========================================
CREATE TABLE IF NOT EXISTS review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    from_user_id BIGINT NOT NULL COMMENT '评价者ID',
    to_user_id BIGINT NOT NULL COMMENT '被评价者ID',
    score INT COMMENT '评分（1-5分）',
    content LONGTEXT COMMENT '评价内容',
    tags JSON COMMENT '标签（JSON数组）',
    audit_status INT DEFAULT 0 COMMENT '审核状态（0-待审核，1-通过，2-驳回）',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志（0-正常，1-删除）',

    INDEX idx_order_id (order_id),
    INDEX idx_from_user_id (from_user_id),
    INDEX idx_to_user_id (to_user_id),
    INDEX idx_audit_status (audit_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价实体';

-- ========================================
-- 4. 投诉表（新版本）
-- ========================================
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '投诉ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    from_user_id BIGINT NOT NULL COMMENT '投诉者ID',
    to_user_id BIGINT NOT NULL COMMENT '被投诉者ID',
    reason LONGTEXT COMMENT '投诉原因（JSON数组）',
    images LONGTEXT COMMENT '凭证图片（JSON数组，图片URL列表）',
    status INT DEFAULT 0 COMMENT '投诉状态（0-待处理，1-已处理）',
    result INT COMMENT '处理结果（1-支持投诉方，2-支持被投诉方，3-两方调解）',
    remark VARCHAR(500) COMMENT '处理备注',
    handler_id BIGINT COMMENT '处理员ID',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '删除标志（0-正常，1-删除）',

    INDEX idx_order_id (order_id),
    INDEX idx_from_user_id (from_user_id),
    INDEX idx_to_user_id (to_user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投诉实体';
