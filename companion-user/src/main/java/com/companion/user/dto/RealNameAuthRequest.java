package com.companion.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 实名认证请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RealNameAuthRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @NotBlank(message = "身份证正面照片URL不能为空")
    private String frontImageUrl;

    @NotBlank(message = "身份证反面照片URL不能为空")
    private String backImageUrl;
}
