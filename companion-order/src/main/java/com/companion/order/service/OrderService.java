package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Order;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 获取订单列表
     *
     * @param buyerId 购买者ID
     * @return 订单列表
     */
    List<Order> getOrdersByBuyerId(Long buyerId);

    /**
     * 获取提供者的订单列表
     *
     * @param providerId 提供者ID
     * @return 订单列表
     */
    List<Order> getOrdersByProviderId(Long providerId);

    /**
     * 根据订单号获取订单
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getByOrderNo(String orderNo);

    /**
     * 更新订单状态
     *
     * @param id 订单ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateStatus(Long id, Integer status);
}
