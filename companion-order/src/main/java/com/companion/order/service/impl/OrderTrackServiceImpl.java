package com.companion.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.OrderTrack;
import com.companion.order.mapper.OrderTrackMapper;
import com.companion.order.service.OrderTrackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单轨迹服务实现
 */
@Service
@Slf4j
public class OrderTrackServiceImpl extends ServiceImpl<OrderTrackMapper, OrderTrack> implements OrderTrackService {

    @Override
    public OrderTrack addTrack(OrderTrack track) {
        track.setCreateTime(LocalDateTime.now());
        this.save(track);
        log.info("轨迹记录已添加: order_id={}, latitude={}, longitude={}", 
                track.getOrderId(), track.getLatitude(), track.getLongitude());
        return track;
    }

    @Override
    public List<OrderTrack> getOrderTracks(Long orderId) {
        return this.baseMapper.selectByOrderId(orderId);
    }

    @Override
    public List<OrderTrack> getOutOfFenceTracks(Long orderId) {
        return this.baseMapper.selectOutOfFenceByOrderId(orderId);
    }

    @Override
    public boolean isInFence(Long orderId, Double latitude, Double longitude) {
        // 这是一个简化的实现，实际应该调用地理位置计算服务
        log.debug("检查位置是否在围栏内: orderId={}, latitude={}, longitude={}", orderId, latitude, longitude);
        return true;
    }
}
