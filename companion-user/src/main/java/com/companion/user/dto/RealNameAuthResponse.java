package com.companion.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 实名认证响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealNameAuthResponse {

    /**
     * 认证ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号（已脱敏，仅显示前4后4）
     */
    private String idCard;

    /**
     * 人脸认证照片URL
     */
    private String faceImageUrl;

    /**
     * 身份证正面照片URL
     */
    private String frontImageUrl;

    /**
     * 身份证反面照片URL
     */
    private String backImageUrl;

    /**
     * 认证状态（0-待审核,1-通过,2-驳回）
     */
    private Integer authStatus;

    /**
     * 认证状态描述
     */
    private String authStatusDesc;

    /**
     * 驳回原因
     */
    private String rejectReason;

    /**
     * 认证通过时间
     */
    private LocalDateTime authTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
