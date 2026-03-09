package com.companion.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.Order;
import com.companion.order.mapper.OrderMapper;
import com.companion.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务实现
 */
@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    public Order createOrder(Order order) {
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            order.setOrderNo(generateOrderNo());
        }
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        this.save(order);
        log.info("订单创建成功: {}", order.getOrderNo());
        return order;
    }

    @Override
    public Order getOrderDetail(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            log.warn("订单不存在: {}", orderId);
        }
        return order;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer status) {
        Order order = this.getById(orderId);
        if (order == null) {
            log.warn("订单不存在: {}", orderId);
            return false;
        }
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);
        log.info("订单状态更新: {} -> {}", orderId, status);
        return true;
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        return this.baseMapper.selectByUserId(userId);
    }

    @Override
    public List<Order> getOrdersByStatus(Integer status) {
        return this.baseMapper.selectByStatus(status);
    }

    @Override
    public boolean cancelOrder(Long orderId, String cancelReason) {
        Order order = this.getById(orderId);
        if (order == null) {
            log.warn("订单不存在: {}", orderId);
            return false;
        }
        if (order.getStatus() == 4) {
            log.warn("订单已取消: {}", orderId);
            return false;
        }
        order.setStatus(4);
        order.setCancelReason(cancelReason);
        order.setUpdateTime(LocalDateTime.now());
        this.updateById(order);
        log.info("订单已取消: {} -> {}", orderId, cancelReason);
        return true;
    }

    @Override
    public boolean orderNoExists(String orderNo) {
        Integer count = this.baseMapper.checkOrderNoExists(orderNo);
        return count != null && count > 0;
    }

    @Override
    public String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
