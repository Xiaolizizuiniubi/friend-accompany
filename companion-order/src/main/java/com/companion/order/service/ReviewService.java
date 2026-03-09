package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Review;

import java.util.List;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 获取用户收到的评价
     *
     * @param toUserId 被评价者ID
     * @return 评价列表
     */
    List<Review> getReviewsByToUserId(Long toUserId);

    /**
     * 获取用户发出的评价
     *
     * @param fromUserId 评价者ID
     * @return 评价列表
     */
    List<Review> getReviewsByFromUserId(Long fromUserId);

    /**
     * 获取订单评价
     *
     * @param orderId 订单ID
     * @return 评价列表
     */
    List<Review> getReviewsByOrderId(Long orderId);

    /**
     * 更新评价审核状态
     *
     * @param id 评价ID
     * @param auditStatus 审核状态
     * @param rejectReason 驳回原因（当驳回时）
     * @return 是否更新成功
     */
    boolean updateAuditStatus(Long id, Integer auditStatus, String rejectReason);
}
