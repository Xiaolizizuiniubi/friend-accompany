package com.companion.order.controller;

import com.companion.common.result.R;
import com.companion.common.entity.Complaint;
import com.companion.order.service.ComplaintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 投诉管理 Controller
 */
@RestController
@RequestMapping("/api/complaint")
@Slf4j
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 创建投诉
     */
    @PostMapping
    public R<Complaint> createComplaint(@RequestBody Complaint complaint) {
        try {
            Complaint created = complaintService.createComplaint(complaint);
            return R.success("投诉已提交，等待处理", created);
        } catch (Exception e) {
            log.error("提交投诉失败", e);
            return R.fail("提交投诉失败");
        }
    }

    /**
     * 查询订单投诉
     */
    @GetMapping("/order/{orderId}")
    public R<Complaint> getOrderComplaint(@PathVariable Long orderId) {
        Complaint complaint = complaintService.getOrderComplaint(orderId);
        if (complaint == null) {
            return R.fail("该订单暂无投诉");
        }
        return R.success("获取投诉信息成功", complaint);
    }

    /**
     * 查询我的投诉
     */
    @GetMapping("/my/{userId}")
    public R<List<Complaint>> getMyComplaints(@PathVariable Long userId) {
        List<Complaint> complaints = complaintService.getMyComplaints(userId);
        return R.success("获取我的投诉列表成功", complaints);
    }

    /**
     * 查询收到的投诉
     */
    @GetMapping("/received/{userId}")
    public R<List<Complaint>> getReceivedComplaints(@PathVariable Long userId) {
        List<Complaint> complaints = complaintService.getReceivedComplaints(userId);
        return R.success("获取收到的投诉列表成功", complaints);
    }

    /**
     * 查询待处理投诉
     */
    @GetMapping("/pending")
    public R<List<Complaint>> getPendingComplaints() {
        List<Complaint> complaints = complaintService.getPendingComplaints();
        return R.success("获取待处理投诉列表成功", complaints);
    }

    /**
     * 处理投诉
     */
    @PutMapping("/{complaintId}/handle")
    public R<Void> handleComplaint(@PathVariable Long complaintId,
                             @RequestParam Integer result,
                             @RequestParam(required = false) String remark,
                             @RequestParam Long handlerId) {
        boolean success = complaintService.handleComplaint(complaintId, result, remark, handlerId);
        if (success) {
            return R.success("投诉已处理");
        }
        return R.fail("投诉处理失败");
    }

    /**
     * 删除投诉
     */
    @DeleteMapping("/{complaintId}")
    public R<Void> deleteComplaint(@PathVariable Long complaintId) {
        boolean success = complaintService.deleteComplaint(complaintId);
        if (success) {
            return R.success("投诉已删除");
        }
        return R.fail("投诉删除失败");
    }
}
