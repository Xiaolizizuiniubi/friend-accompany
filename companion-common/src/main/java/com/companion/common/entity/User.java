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
 * 用户实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("users")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码（加密后）
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 头像URL
     */
    @TableField("avatar_url")
    private String avatarUrl;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 性别（1-男，2-女）
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 年龄
     */
    @TableField("age")
    private Integer age;

    /**
     * 身份证号（用户服务内部存储）
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 实名认证状态（0-未认证，1-已认证，2-认证中）
     */
    @TableField("real_name_status")
    private Integer realNameStatus;

    /**
     * 角色（0-购买者，1-提供者）
     */
    @TableField("role")
    private Integer role;

    /**
     * 个人简介
     */
    @TableField("bio")
    private String bio;

    /**
     * 用户状态（1-活跃，0-非活跃，2-封禁）
     */
    @TableField("status")
    private Integer status;

    /**
     * 押金金额（仅提供者有）
     */
    @TableField("deposit_amount")
    private BigDecimal depositAmount;

    /**
     * 账户余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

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
