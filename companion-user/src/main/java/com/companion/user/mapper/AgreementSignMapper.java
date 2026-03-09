package com.companion.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.companion.common.entity.AgreementSign;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 协议签署记录Mapper
 */
@Mapper
public interface AgreementSignMapper extends BaseMapper<AgreementSign> {

    /**
     * 查询用户是否已签署某个协议
     */
    AgreementSign selectByUserIdAndType(Long userId, Integer agreementType);

    /**
     * 查询用户已签署的所有协议
     */
    List<AgreementSign> selectByUserId(Long userId);

    /**
     * 查询用户是否签署过特定协议
     */
    boolean hasSigned(Long userId, Integer agreementType);
}
