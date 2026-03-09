package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.OrderTrack;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单轨迹 Mapper
 */
@Mapper
public interface OrderTrackMapper extends BaseMapper<OrderTrack> {

    /**
     * 查询订单的轨迹记录
     */
    @Select("SELECT * FROM order_track WHERE order_id = #{orderId} ORDER BY create_time DESC")
    List<OrderTrack> selectByOrderId(Long orderId);

    /**
     * 查询围栏外的轨迹记录
     */
    @Select("SELECT * FROM order_track WHERE order_id = #{orderId} AND is_in_fence = 0 ORDER BY create_time DESC")
    List<OrderTrack> selectOutOfFenceByOrderId(Long orderId);
}
