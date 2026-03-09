package com.companion.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.Review;
import com.companion.order.mapper.ReviewMapper;
import com.companion.order.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现
 */
@Service
@Slf4j
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Override
    public Review createReview(Review review) {
        review.setCreateTime(LocalDateTime.now());
        review.setAuditStatus(0); // 默认待审核
        this.save(review);
        log.info("评价已创建: order_id={}, from_user_id={}, to_user_id={}", 
                review.getOrderId(), review.getFromUserId(), review.getToUserId());
        return review;
    }

    @Override
    public Review getOrderReview(Long orderId) {
        return this.baseMapper.selectByOrderId(orderId);
    }

    @Override
    public List<Review> getReceivedReviews(Long userId) {
        return this.baseMapper.selectByToUserId(userId);
    }

    @Override
    public List<Review> getMyReviews(Long userId) {
        return this.baseMapper.selectByFromUserId(userId);
    }

    @Override
    public List<Review> getPendingReviews() {
        return this.baseMapper.selectPendingReviews();
    }

    @Override
    public boolean auditReview(Long reviewId, Integer auditStatus, String rejectReason) {
        Review review = this.getById(reviewId);
        if (review == null) {
            log.warn("评价不存在: {}", reviewId);
            return false;
        }
        review.setAuditStatus(auditStatus);
        if (auditStatus == 2) { // 驳回
            review.setRejectReason(rejectReason);
        }
        this.updateById(review);
        log.info("评价已审核: reviewId={}, auditStatus={}", reviewId, auditStatus);
        return true;
    }

    @Override
    public boolean deleteReview(Long reviewId) {
        boolean result = this.removeById(reviewId);
        if (result) {
            log.info("评价已删除: {}", reviewId);
        }
        return result;
    }
}
