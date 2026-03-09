package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.OrderTrack;

import java.util.List;

/**
 * 订单轨迹服务接口
 */
public interface OrderTrackService extends IService<OrderTrack> {

    /**
     * 获取订单轨迹列表
     *
     * @param orderId 订单ID
     * @return 轨迹列表
     */
    List<OrderTrack> getTracksByOrderId(Long orderId);

    /**
     * 添加轨迹点
     *
     * @param track 轨迹数据
     * @return 是否添加成功
     */
    boolean addTrack(OrderTrack track);

    /**
     * 检查是否离开围栏（超15分钟）
     *
     * @param orderId 订单ID
     * @return 是否离开围栏
     */
    boolean checkFenceViolation(Long orderId);
}
