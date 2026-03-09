package com.companion.order.feign;

import com.companion.common.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户服务Feign客户端
 */
@FeignClient(name = "companion-user", url = "http://localhost:8081")
public interface UserServiceClient {

    /**
     * 根据ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/api/user/{id}")
    R getUserById(@PathVariable("id") Long userId);

    /**
     * 检查用户是否是购买者
     *
     * @param userId 用户ID
     * @return 是否是购买者
     */
    @GetMapping("/api/user/{id}/check-buyer")
    R checkBuyer(@PathVariable("id") Long userId);

    /**
     * 检查提供者是否有足够押金
     *
     * @param userId 用户ID
     * @return 用户信息（包含押金）
     */
    @GetMapping("/api/user/{id}/check-deposit")
    R checkDeposit(@PathVariable("id") Long userId);
}
