package com.companion.order.controller;

import com.companion.common.result.R;
import com.companion.common.entity.Order;
import com.companion.order.service.OrderService;
import com.companion.order.feign.UserServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单管理 Controller
 */
@RestController
@RequestMapping("/api/order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserServiceClient userServiceClient;

    /**
     * 创建订单
     */
    @PostMapping
    public R<Order> createOrder(@RequestBody Order order) {
        try {
            // 验证购买者身份（通过 Feign 调用用户服务）
            R<Object> buyerCheck = userServiceClient.checkIsBuyer(order.getBuyerId());
            if (!buyerCheck.isSuccess()) {
                return R.fail("购买者信息验证失败");
            }

            // 验证提供者身份
            R<Object> providerCheck = userServiceClient.checkIsProvider(order.getProviderId());
            if (!providerCheck.isSuccess()) {
                return R.fail("提供者信息验证失败");
            }

            Order created = orderService.createOrder(order);
            return R.success( "订单创建成功", created);
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return R.fail("创建订单失败");
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public R<Order> getOrder(@PathVariable Long orderId) {
        Order order = orderService.getOrderDetail(orderId);
        if (order == null) {
            return R.fail("订单不存在");
        }
        return R.success( "获取订单成功",order);
    }

    /**
     * 查询用户订单列表
     */
    @GetMapping("/user/{userId}")
    public R<List<Order>> getUserOrders(@PathVariable Long userId) {
        List<Order> orders = orderService.getUserOrders(userId);
        return R.success( "获取用户订单成功", orders);
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/{orderId}/status")
    public R<Void> updateOrderStatus(@PathVariable Long orderId, @RequestParam Integer status) {
        boolean result = orderService.updateOrderStatus(orderId, status);
        if (result) {
            return R.success("订单状态更新成功");
        }
        return R.fail("订单状态更新失败");
    }

    /**
     * 取消订单
     */
    @PutMapping("/{orderId}/cancel")
    public R<Void> cancelOrder(@PathVariable Long orderId, @RequestParam String cancelReason) {
        boolean result = orderService.cancelOrder(orderId, cancelReason);
        if (result) {
            return R.success("订单已取消");
        }
        return R.fail("订单取消失败");
    }

    /**
     * 查询指定状态的订单
     */
    @GetMapping("/status/{status}")
    public R<List<Order>> getOrdersByStatus(@PathVariable Integer status) {
        List<Order> orders = orderService.getOrdersByStatus(status);
        return R.success("查询订单成功",orders);
    }
}
