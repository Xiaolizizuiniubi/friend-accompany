package com.companion.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.Complaint;
import com.companion.order.mapper.ComplaintMapper;
import com.companion.order.service.ComplaintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投诉服务实现类
 */
@Slf4j
@Service
public class ComplaintServiceImpl extends ServiceImpl<ComplaintMapper, Complaint> implements ComplaintService {

    @Override
    public List<Complaint> getComplaintsByFromUserId(Long fromUserId) {
        QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("from_user_id", fromUserId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<Complaint> getComplaintsByToUserId(Long toUserId) {
        QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("to_user_id", toUserId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<Complaint> getComplaintsByOrderId(Long orderId) {
        QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public boolean handleComplaint(Long id, Integer result, String remark, Long handlerId) {
        Complaint complaint = new Complaint();
        complaint.setId(id);
        complaint.setResult(result);
        complaint.setRemark(remark);
        complaint.setHandlerId(handlerId);
        complaint.setStatus(1);  // 标记为已处理
        complaint.setHandleTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());
        boolean updateResult = updateById(complaint);
        log.info("投诉{}已处理，处理结果为{}", id, result);
        return updateResult;
    }
}
