package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Review;

import java.util.List;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 创建评价
     */
    Review createReview(Review review);

    /**
     * 获取订单评价
     */
    Review getOrderReview(Long orderId);

    /**
     * 查询用户收到的评价
     */
    List<Review> getReceivedReviews(Long userId);

    /**
     * 查询用户发出的评价
     */
    List<Review> getMyReviews(Long userId);

    /**
     * 查询待审核的评价
     */
    List<Review> getPendingReviews();

    /**
     * 审核评价
     */
    boolean auditReview(Long reviewId, Integer auditStatus, String rejectReason);

    /**
     * 删除评价
     */
    boolean deleteReview(Long reviewId);
}
