package com.companion.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.Complaint;
import com.companion.order.mapper.ComplaintMapper;
import com.companion.order.service.ComplaintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投诉服务实现
 */
@Service
@Slf4j
public class ComplaintServiceImpl extends ServiceImpl<ComplaintMapper, Complaint> implements ComplaintService {

    @Override
    public Complaint createComplaint(Complaint complaint) {
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setStatus(0); // 默认待处理
        this.save(complaint);
        log.info("投诉已创建: order_id={}, from_user_id={}, to_user_id={}", 
                complaint.getOrderId(), complaint.getFromUserId(), complaint.getToUserId());
        return complaint;
    }

    @Override
    public Complaint getOrderComplaint(Long orderId) {
        return this.baseMapper.selectByOrderId(orderId);
    }

    @Override
    public List<Complaint> getMyComplaints(Long userId) {
        return this.baseMapper.selectByFromUserId(userId);
    }

    @Override
    public List<Complaint> getReceivedComplaints(Long userId) {
        return this.baseMapper.selectByToUserId(userId);
    }

    @Override
    public List<Complaint> getPendingComplaints() {
        return this.baseMapper.selectPendingComplaints();
    }

    @Override
    public boolean handleComplaint(Long complaintId, Integer result, String remark, Long handlerId) {
        Complaint complaint = this.getById(complaintId);
        if (complaint == null) {
            log.warn("投诉不存在: {}", complaintId);
            return false;
        }
        complaint.setStatus(1); // 已处理
        complaint.setResult(result);
        complaint.setRemark(remark);
        complaint.setHandlerId(handlerId);
        complaint.setHandleTime(LocalDateTime.now());
        this.updateById(complaint);
        log.info("投诉已处理: complaintId={}, result={}", complaintId, result);
        return true;
    }

    @Override
    public boolean deleteComplaint(Long complaintId) {
        boolean result = this.removeById(complaintId);
        if (result) {
            log.info("投诉已删除: {}", complaintId);
        }
        return result;
    }
}
