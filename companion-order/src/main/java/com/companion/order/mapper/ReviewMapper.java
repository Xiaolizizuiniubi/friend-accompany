package com.companion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.Review;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评价数据访问层
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
