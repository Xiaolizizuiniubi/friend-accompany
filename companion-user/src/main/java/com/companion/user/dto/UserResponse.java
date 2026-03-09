package com.companion.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private Integer gender;
    private Integer age;
    private Integer role;
    private Integer realNameStatus;
    private String bio;
    private Integer status;
    private BigDecimal depositAmount;
    private BigDecimal balance;
    private LocalDateTime createTime;
}
