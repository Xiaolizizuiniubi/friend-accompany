package com.companion.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.OrderTrack;
import com.companion.order.mapper.OrderTrackMapper;
import com.companion.order.service.OrderTrackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单轨迹服务实现类
 */
@Slf4j
@Service
public class OrderTrackServiceImpl extends ServiceImpl<OrderTrackMapper, OrderTrack> implements OrderTrackService {

    private static final int FENCE_VIOLATION_MINUTES = 15;

    @Override
    public List<OrderTrack> getTracksByOrderId(Long orderId) {
        QueryWrapper<OrderTrack> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.orderByAsc("create_time");
        return list(queryWrapper);
    }

    @Override
    public boolean addTrack(OrderTrack track) {
        boolean result = save(track);
        log.info("订单{}轨迹点已保存：纬度={}, 经度={}", track.getOrderId(), track.getLatitude(), track.getLongitude());
        return result;
    }

    @Override
    public boolean checkFenceViolation(Long orderId) {
        QueryWrapper<OrderTrack> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("is_in_fence", 0);  // 围栏外
        queryWrapper.orderByDesc("create_time");
        List<OrderTrack> outFenceTracks = list(queryWrapper);

        if (outFenceTracks.isEmpty()) {
            return false;
        }

        OrderTrack lastOutFenceTrack = outFenceTracks.get(0);
        LocalDateTime violationStartTime = lastOutFenceTrack.getCreateTime();
        LocalDateTime currentTime = LocalDateTime.now();
        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(violationStartTime, currentTime);

        boolean isViolation = minutes > FENCE_VIOLATION_MINUTES;
        if (isViolation) {
            log.warn("订单{}超过15分钟离开围栏，已触发告警", orderId);
        }
        return isViolation;
    }
}
