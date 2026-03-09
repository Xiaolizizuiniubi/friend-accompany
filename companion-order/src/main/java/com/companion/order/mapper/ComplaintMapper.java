package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 投诉 Mapper
 */
@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {

    /**
     * 查询订单相关的投诉
     */
    @Select("SELECT * FROM complaint WHERE order_id = #{orderId}")
    Complaint selectByOrderId(Long orderId);

    /**
     * 查询用户发出的投诉
     */
    @Select("SELECT * FROM complaint WHERE from_user_id = #{userId} ORDER BY create_time DESC")
    List<Complaint> selectByFromUserId(Long userId);

    /**
     * 查询用户收到的投诉
     */
    @Select("SELECT * FROM complaint WHERE to_user_id = #{userId} ORDER BY create_time DESC")
    List<Complaint> selectByToUserId(Long userId);

    /**
     * 查询待处理的投诉
     */
    @Select("SELECT * FROM complaint WHERE status = 0 ORDER BY create_time DESC")
    List<Complaint> selectPendingComplaints();
}
