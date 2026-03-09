package com.companion.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 协议签署响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgreementSignResponse {

    /**
     * 签署记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 协议类型
     */
    private Integer agreementType;

    /**
     * 协议类型名称
     */
    private String agreementTypeName;

    /**
     * 签署时间
     */
    private LocalDateTime signTime;

    /**
     * 签署时的IP地址
     */
    private String ipAddress;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 签署是否成功
     */
    private Boolean success;

    /**
     * 提示消息
     */
    private String message;
}
