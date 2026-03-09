package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.OrderTrack;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单轨迹数据访问层
 */
@Mapper
public interface OrderTrackMapper extends BaseMapper<OrderTrack> {
}
