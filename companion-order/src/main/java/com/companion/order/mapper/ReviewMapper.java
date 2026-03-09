package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评价 Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 查询订单的评价
     */
    @Select("SELECT * FROM review WHERE order_id = #{orderId}")
    Review selectByOrderId(Long orderId);

    /**
     * 查询用户收到的评价
     */
    @Select("SELECT * FROM review WHERE to_user_id = #{userId} ORDER BY create_time DESC")
    List<Review> selectByToUserId(Long userId);

    /**
     * 查询用户发出的评价
     */
    @Select("SELECT * FROM review WHERE from_user_id = #{userId} ORDER BY create_time DESC")
    List<Review> selectByFromUserId(Long userId);

    /**
     * 查询待审核的评价
     */
    @Select("SELECT * FROM review WHERE audit_status = 0 ORDER BY create_time DESC")
    List<Review> selectPendingReviews();
}
