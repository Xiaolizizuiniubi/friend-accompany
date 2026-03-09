package com.companion.order.controller;

import com.companion.common.result.R;
import com.companion.common.entity.OrderTrack;
import com.companion.order.service.OrderTrackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单轨迹管理 Controller（电子围栏）
 */
@RestController
@RequestMapping("/api/order-track")
@Slf4j
public class OrderTrackController {

    @Autowired
    private OrderTrackService orderTrackService;

    /**
     * 添加轨迹记录
     */
    @PostMapping
    public R<OrderTrack> addTrack(@RequestBody OrderTrack track) {
        try {
            OrderTrack added = orderTrackService.addTrack(track);
            return R.success("轨迹记录已添加", added);
        } catch (Exception e) {
            log.error("添加轨迹失败", e);
            return R.fail("添加轨迹失败");
        }
    }

    /**
     * 查询订单轨迹列表
     */
    @GetMapping("/{orderId}")
    public R<List<OrderTrack>> getOrderTracks(@PathVariable Long orderId) {
        List<OrderTrack> tracks = orderTrackService.getOrderTracks(orderId);
        return R.success("获取轨迹列表成功", tracks);
    }

    /**
     * 查询围栏外的轨迹（告警记录）
     */
    @GetMapping("/{orderId}/out-of-fence")
    public R<List<OrderTrack>> getOutOfFenceTracks(@PathVariable Long orderId) {
        List<OrderTrack> tracks = orderTrackService.getOutOfFenceTracks(orderId);
        return R.success("获取围栏告警记录成功", tracks);
    }

    /**
     * 检查位置是否在围栏内
     */
    @PostMapping("/check-fence")
    public R<Boolean> checkInFence(@RequestParam Long orderId,
                          @RequestParam Double latitude,
                          @RequestParam Double longitude) {
        boolean inFence = orderTrackService.isInFence(orderId, latitude, longitude);
        return R.success("位置检查完成", inFence);
    }
}
