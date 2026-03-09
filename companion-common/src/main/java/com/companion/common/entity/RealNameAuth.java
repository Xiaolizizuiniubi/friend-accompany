package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实名认证实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("real_name_auth")
public class RealNameAuth implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 认证记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 身份证号（加密存储）
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 人脸认证照片URL
     */
    @TableField("face_image_url")
    private String faceImageUrl;

    /**
     * 认证状态（0-待审核,1-通过,2-驳回）
     */
    @TableField("auth_status")
    private Integer authStatus;

    /**
     * 认证通过时间
     */
    @TableField("auth_time")
    private LocalDateTime authTime;

    /**
     * 驳回原因
     */
    @TableField("reject_reason")
    private String rejectReason;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
