package com.companion.order.controller;

import com.companion.common.result.R;
import com.companion.common.entity.Review;
import com.companion.order.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价管理 Controller
 */
@RestController
@RequestMapping("/api/review")
@Slf4j
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 提交评价
     */
    @PostMapping
    public R<Review> createReview(@RequestBody Review review) {
        try {
            Review created = reviewService.createReview(review);
            return R.success("评价提交成功，待审核", created);
        } catch (Exception e) {
            log.error("提交评价失败", e);
            return R.fail("提交评价失败");
        }
    }

    /**
     * 查询订单评价
     */
    @GetMapping("/order/{orderId}")
    public R<Review> getOrderReview(@PathVariable Long orderId) {
        Review review = reviewService.getOrderReview(orderId);
        if (review == null) {
            return R.fail("该订单暂无评价");
        }
        return R.success("获取评价成功", review);
    }

    /**
     * 查询用户收到的评价
     */
    @GetMapping("/received/{userId}")
    public R<List<Review>> getReceivedReviews(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getReceivedReviews(userId);
        return R.success("获取评价列表成功", reviews);
    }

    /**
     * 查询用户发出的评价
     */
    @GetMapping("/my/{userId}")
    public R<List<Review>> getMyReviews(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getMyReviews(userId);
        return R.success("获取我的评价列表成功", reviews);
    }

    /**
     * 查询待审核的评价
     */
    @GetMapping("/pending")
    public R<List<Review>> getPendingReviews() {
        List<Review> reviews = reviewService.getPendingReviews();
        return R.success("获取待审核评价列表成功", reviews);
    }

    /**
     * 审核评价
     */
    @PutMapping("/{reviewId}/audit")
    public R<Void> auditReview(@PathVariable Long reviewId,
                         @RequestParam Integer auditStatus,
                         @RequestParam(required = false) String rejectReason) {
        boolean result = reviewService.auditReview(reviewId, auditStatus, rejectReason);
        if (result) {
            return R.success("评价审核完成");
        }
        return R.fail("评价审核失败");
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/{reviewId}")
    public R<Void> deleteReview(@PathVariable Long reviewId) {
        boolean result = reviewService.deleteReview(reviewId);
        if (result) {
            return R.success("评价已删除");
        }
        return R.fail("评价删除失败");
    }
}
