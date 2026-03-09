package com.companion.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.RealNameAuth;
import org.apache.ibatis.annotations.Mapper;

/**
 * 实名认证Mapper
 */
@Mapper
public interface RealNameAuthMapper extends BaseMapper<RealNameAuth> {

    /**
     * 根据用户ID查询实名认证记录
     */
    RealNameAuth selectByUserId(Long userId);
}
