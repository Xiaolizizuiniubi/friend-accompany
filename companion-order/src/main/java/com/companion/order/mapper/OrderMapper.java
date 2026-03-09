package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 查询用户的订单列表
     */
    @Select("SELECT * FROM orders WHERE buyer_id = #{userId} OR provider_id = #{userId} ORDER BY create_time DESC")
    List<Order> selectByUserId(Long userId);

    /**
     * 查询指定状态的订单
     */
    @Select("SELECT * FROM orders WHERE status = #{status} ORDER BY create_time DESC")
    List<Order> selectByStatus(Integer status);

    /**
     * 检查订单号是否存在
     */
    @Select("SELECT COUNT(*) FROM orders WHERE order_no = #{orderNo}")
    Integer checkOrderNoExists(String orderNo);
}
