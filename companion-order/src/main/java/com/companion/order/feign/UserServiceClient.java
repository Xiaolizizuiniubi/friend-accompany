package com.companion.order.feign;

import com.companion.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户服务 Feign 客户端
 * 用于订单服务调用用户服务获取用户信息
 */
@FeignClient(name = "companion-user", url = "http://localhost:8081")
public interface UserServiceClient {

    /**
     * 获取用户信息
     */
    @GetMapping("/api/user/{id}")
    R<Object> getUserInfo(@PathVariable("id") Long userId);

    /**
     * 检查用户是否为购买者（女性）
     */
    @GetMapping("/api/user/{id}/check-buyer")
    R<Object> checkIsBuyer(@PathVariable("id") Long userId);

    /**
     * 检查用户是否为提供者
     */
    @GetMapping("/api/user/{id}/check-provider")
    R<Object> checkIsProvider(@PathVariable("id") Long userId);

    /**
     * 获取用户实名认证状态
     */
    @GetMapping("/api/user/{id}/auth-status")
    R<Object> getAuthStatus(@PathVariable("id") Long userId);
}
