package com.companion.common.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务异常
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class BizException extends RuntimeException {

    private Integer code;
    private String message;

    public BizException(String message) {
        this.code = 400;
        this.message = message;
    }

    public BizException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
