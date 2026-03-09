package com.companion.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议内容响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgreementContentResponse {

    /**
     * 协议类型
     */
    private Integer agreementType;

    /**
     * 协议类型名称
     */
    private String agreementTypeName;

    /**
     * 协议内容（HTML格式）
     */
    private String content;

    /**
     * 用户是否已签署
     */
    private Boolean signed;
}
