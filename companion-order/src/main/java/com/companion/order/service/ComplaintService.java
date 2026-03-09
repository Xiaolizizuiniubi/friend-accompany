package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Complaint;

import java.util.List;

/**
 * 投诉服务接口
 */
public interface ComplaintService extends IService<Complaint> {

    /**
     * 创建投诉
     */
    Complaint createComplaint(Complaint complaint);

    /**
     * 获取订单投诉
     */
    Complaint getOrderComplaint(Long orderId);

    /**
     * 查询用户发出的投诉
     */
    List<Complaint> getMyComplaints(Long userId);

    /**
     * 查询用户收到的投诉
     */
    List<Complaint> getReceivedComplaints(Long userId);

    /**
     * 查询待处理的投诉
     */
    List<Complaint> getPendingComplaints();

    /**
     * 处理投诉
     */
    boolean handleComplaint(Long complaintId, Integer result, String remark, Long handlerId);

    /**
     * 删除投诉
     */
    boolean deleteComplaint(Long complaintId);
}
