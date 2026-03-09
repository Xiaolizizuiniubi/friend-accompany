package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单轨迹实体（电子围栏位置追踪）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_track")
public class OrderTrack implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 轨迹ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 纬度
     */
    @TableField("latitude")
    private Double latitude;

    /**
     * 经度
     */
    @TableField("longitude")
    private Double longitude;

    /**
     * 位置描述
     */
    @TableField("location_desc")
    private String locationDesc;

    /**
     * 是否在围栏内（1-是，0-否）
     */
    @TableField("is_in_fence")
    private Integer isInFence;

    /**
     * 记录类型（1-订单开始，2-巡检点，3-异常告警，4-订单结束）
     */
    @TableField("record_type")
    private Integer recordType;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 删除标志（0-正常，1-删除）
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
