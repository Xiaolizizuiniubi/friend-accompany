package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 投诉实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("complaint")
public class Complaint implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 投诉ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 投诉者ID
     */
    @TableField("from_user_id")
    private Long fromUserId;

    /**
     * 被投诉者ID
     */
    @TableField("to_user_id")
    private Long toUserId;

    /**
     * 投诉原因（JSON数组）
     */
    @TableField("reason")
    private String reason;

    /**
     * 凭证图片（JSON数组，图片URL列表）
     */
    @TableField("images")
    private String images;

    /**
     * 投诉状态（0-待处理，1-已处理）
     */
    @TableField("status")
    private Integer status;

    /**
     * 处理结果（1-支持投诉方，2-支持被投诉方，3-两方调解）
     */
    @TableField("result")
    private Integer result;

    /**
     * 处理备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 处理员ID
     */
    @TableField("handler_id")
    private Long handlerId;

    /**
     * 处理时间
     */
    @TableField("handle_time")
    private LocalDateTime handleTime;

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

    /**
     * 删除标志（0-正常，1-删除）
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
