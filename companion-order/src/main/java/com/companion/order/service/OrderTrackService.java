package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.OrderTrack;

import java.util.List;

/**
 * 订单轨迹服务接口
 */
public interface OrderTrackService extends IService<OrderTrack> {

    /**
     * 添加轨迹记录
     */
    OrderTrack addTrack(OrderTrack track);

    /**
     * 查询订单轨迹列表
     */
    List<OrderTrack> getOrderTracks(Long orderId);

    /**
     * 查询围栏外的轨迹
     */
    List<OrderTrack> getOutOfFenceTracks(Long orderId);

    /**
     * 检查是否在围栏内
     */
    boolean isInFence(Long orderId, Double latitude, Double longitude);
}
