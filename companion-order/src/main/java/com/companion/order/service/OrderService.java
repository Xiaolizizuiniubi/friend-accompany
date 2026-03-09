package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Order;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Order order);

    /**
     * 获取订单详情
     */
    Order getOrderDetail(Long orderId);

    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId, Integer status);

    /**
     * 查询用户订单列表
     */
    List<Order> getUserOrders(Long userId);

    /**
     * 查询指定状态的订单
     */
    List<Order> getOrdersByStatus(Integer status);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, String cancelReason);

    /**
     * 检查订单号是否存在
     */
    boolean orderNoExists(String orderNo);

    /**
     * 生成唯一的订单号
     */
    String generateOrderNo();
}
