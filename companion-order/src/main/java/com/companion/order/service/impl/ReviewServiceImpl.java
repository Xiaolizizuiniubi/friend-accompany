package com.companion.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.Review;
import com.companion.order.mapper.ReviewMapper;
import com.companion.order.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现类
 */
@Slf4j
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Override
    public List<Review> getReviewsByToUserId(Long toUserId) {
        QueryWrapper<Review> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("to_user_id", toUserId);
        queryWrapper.eq("audit_status", 1);  // 只返回通过审核的
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<Review> getReviewsByFromUserId(Long fromUserId) {
        QueryWrapper<Review> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("from_user_id", fromUserId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<Review> getReviewsByOrderId(Long orderId) {
        QueryWrapper<Review> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public boolean updateAuditStatus(Long id, Integer auditStatus, String rejectReason) {
        Review review = new Review();
        review.setId(id);
        review.setAuditStatus(auditStatus);
        review.setRejectReason(rejectReason);
        review.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(review);
        log.info("评价{}审核状态更新为{}", id, auditStatus);
        return result;
    }
}
