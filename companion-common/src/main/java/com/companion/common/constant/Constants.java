package com.companion.common.constant;

/**
 * 常量类
 */
public interface Constants {

    /**
     * 性别常量
     */
    interface Gender {
        Integer MALE = 1;
        Integer FEMALE = 2;
    }

    /**
     * 角色常量
     */
    interface Role {
        Integer BUYER = 0;      // 购买者（女性用户）
        Integer PROVIDER = 1;   // 提供者（陪玩）
    }

    /**
     * 订单状态
     */
    interface OrderStatus {
        Integer PENDING = 0;        // 待接单
        Integer ACCEPTED = 1;       // 已接单
        Integer IN_PROGRESS = 2;    // 进行中
        Integer COMPLETED = 3;      // 已完成
        Integer CANCELLED = 4;      // 已取消
        Integer REFUNDED = 5;       // 已退款
    }

    /**
     * 支付状态
     */
    interface PaymentStatus {
        Integer PENDING = 0;     // 待支付
        Integer SUCCESS = 1;     // 已支付
        Integer FAILED = 2;      // 支付失败
        Integer REFUNDING = 3;   // 退款中
        Integer REFUNDED = 4;    // 已退款
    }

    /**
     * 用户状态
     */
    interface UserStatus {
        Integer ACTIVE = 1;      // 活跃
        Integer INACTIVE = 0;    // 非活跃
        Integer BANNED = 2;      // 封禁
    }

    /**
     * HTTP请求头常量
     */
    interface Header {
        String AUTHORIZATION = "Authorization";
        String TOKEN_PREFIX = "Bearer ";
    }

    /**
     * Redis键前缀
     */
    interface RedisKey {
        String USER_TOKEN_PREFIX = "user:token:";
        String VERIFICATION_CODE_PREFIX = "verification:code:";
        String DEPOSIT_PREFIX = "deposit:";
    }
}
