package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 协议签署记录实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("agreement_sign")
public class AgreementSign implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 签署记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 协议类型（1-陪玩协议,2-押金规则,3-隐私政策）
     */
    @TableField("agreement_type")
    private Integer agreementType;

    /**
     * 签署时间
     */
    @TableField("sign_time")
    private LocalDateTime signTime;

    /**
     * 签署时的IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理信息（设备/浏览器）
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
