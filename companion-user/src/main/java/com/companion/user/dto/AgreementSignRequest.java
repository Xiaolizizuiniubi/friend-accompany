package com.companion.user.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 签署协议请求DTO
 */
@Data
public class AgreementSignRequest {

    /**
     * 协议类型（1-陪玩协议,2-押金规则,3-隐私政策）
     */
    @NotNull(message = "协议类型不能为空")
    private Integer agreementType;
}
