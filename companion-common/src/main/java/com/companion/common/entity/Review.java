package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("review")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评价ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 评价者ID
     */
    @TableField("from_user_id")
    private Long fromUserId;

    /**
     * 被评价者ID
     */
    @TableField("to_user_id")
    private Long toUserId;

    /**
     * 评分（1-5分）
     */
    @TableField("score")
    private Integer score;

    /**
     * 评价内容
     */
    @TableField("content")
    private String content;

    /**
     * 标签（JSON数组）
     */
    @TableField("tags")
    private String tags;

    /**
     * 审核状态（0-待审核，1-通过，2-驳回）
     */
    @TableField("audit_status")
    private Integer auditStatus;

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

    /**
     * 删除标志（0-正常，1-删除）
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
