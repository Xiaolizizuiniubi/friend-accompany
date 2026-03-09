package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 投诉数据访问层
 */
@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {
}
