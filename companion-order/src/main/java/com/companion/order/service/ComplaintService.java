package com.companion.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.Complaint;

import java.util.List;

/**
 * 投诉服务接口
 */
public interface ComplaintService extends IService<Complaint> {

    /**
     * 获取投诉者的投诉列表
     *
     * @param fromUserId 投诉者ID
     * @return 投诉列表
     */
    List<Complaint> getComplaintsByFromUserId(Long fromUserId);

    /**
     * 获取被投诉者的投诉列表
     *
     * @param toUserId 被投诉者ID
     * @return 投诉列表
     */
    List<Complaint> getComplaintsByToUserId(Long toUserId);

    /**
     * 获取订单相关投诉
     *
     * @param orderId 订单ID
     * @return 投诉列表
     */
    List<Complaint> getComplaintsByOrderId(Long orderId);

    /**
     * 处理投诉
     *
     * @param id 投诉ID
     * @param result 处理结果（1-支持投诉方，2-支持被投诉方，3-两方调解）
     * @param remark 处理备注
     * @param handlerId 处理员ID
     * @return 是否处理成功
     */
    boolean handleComplaint(Long id, Integer result, String remark, Long handlerId);
}
