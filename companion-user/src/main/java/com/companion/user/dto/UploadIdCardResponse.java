package com.companion.user.dto;

import lombok.Data;

/**
 * 身份证照片上传响应DTO
 */
@Data
public class UploadIdCardResponse {

    private Boolean success;

    private String message;

    private String frontImageUrl;

    private String backImageUrl;
}
