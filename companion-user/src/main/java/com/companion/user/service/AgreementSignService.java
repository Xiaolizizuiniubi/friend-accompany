package com.companion.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.AgreementSign;

import java.util.List;

/**
 * 协议签署Service接口
 */
public interface AgreementSignService extends IService<AgreementSign> {

    /**
     * 签署协议
     *
     * @param userId 用户ID
     * @param agreementType 协议类型
     * @param ipAddress IP地址
     * @param userAgent 用户代理
     * @return 签署记录
     */
    AgreementSign signAgreement(Long userId, Integer agreementType, String ipAddress, String userAgent);

    /**
     * 获取用户已签署的所有协议
     *
     * @param userId 用户ID
     * @return 协议列表
     */
    List<AgreementSign> getUserSignedAgreements(Long userId);

    /**
     * 检查用户是否已签署某个协议
     *
     * @param userId 用户ID
     * @param agreementType 协议类型
     * @return 是否已签署
     */
    boolean hasUserSigned(Long userId, Integer agreementType);

    /**
     * 获取协议内容（根据类型）
     *
     * @param agreementType 协议类型
     * @return 协议内容
     */
    String getAgreementContent(Integer agreementType);

    /**
     * 验证协议类型是否有效
     *
     * @param agreementType 协议类型
     * @return 是否有效
     */
    boolean isValidAgreementType(Integer agreementType);
}
