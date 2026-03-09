package com.companion.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单号（唯一）
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 购买者ID
     */
    @TableField("buyer_id")
    private Long buyerId;

    /**
     * 陪玩者ID
     */
    @TableField("provider_id")
    private Long providerId;

    /**
     * 服务类型（1-陪玩，2-陪吃，3-陪购，4-其他）
     */
    @TableField("service_type")
    private Integer serviceType;

    /**
     * 服务日期
     */
    @TableField("service_date")
    private String serviceDate;

    /**
     * 开始时间（HH:mm格式）
     */
    @TableField("start_time")
    private String startTime;

    /**
     * 结束时间（HH:mm格式）
     */
    @TableField("end_time")
    private String endTime;

    /**
     * 服务地点POI（JSON格式）
     */
    @TableField("location_poi")
    private String locationPoi;

    /**
     * 服务地点坐标列表（JSON格式）
     */
    @TableField("service_locations")
    private String serviceLocations;

    /**
     * 订单金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 提供者押金金额
     */
    @TableField("deposit_amount")
    private BigDecimal depositAmount;

    /**
     * 平台手续费
     */
    @TableField("platform_fee")
    private BigDecimal platformFee;

    /**
     * 订单状态（0-待接单，1-待服务，2-服务中，3-待评价，4-已完成，5-已取消，6-投诉中）
     */
    @TableField("status")
    private Integer status;

    /**
     * 支付状态（0-未支付，1-已支付，2-已退款）
     */
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /**
     * 取消原因
     */
    @TableField("cancel_reason")
    private String cancelReason;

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
