package com.companion.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结果类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class R<T> {

    /**
     * 返回码
     */
    private Integer code;

    /**
     * 返回消息
     */
    private String message;

    /**
     * 返回数据
     */
    private T data;

    /**
     * 成功返回
     */
    public static <T> R<T> success(T data) {
        return R.<T>builder()
                .code(200)
                .message("success")
                .data(data)
                .build();
    }

    /**
     * 成功返回，无数据
     */
    public static <T> R<T> success() {
        return R.<T>builder()
                .code(200)
                .message("success")
                .build();
    }

    /**
     * 成功返回，自定义消息
     */
    public static <T> R<T> success( String message,T data) {
        return R.<T>builder()
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

        /**
     * 成功返回，自定义消息
     */
    public static <T> R<T> success( String message) {
        return R.<T>builder()
                .code(200)
                .message(message)
                .data(null)
                .build();
    }

    /**
     * 失败返回
     */
    public static <T> R<T> fail(Integer code, String message) {
        return R.<T>builder()
                .code(code)
                .message(message)
                .build();
    }

    /**
     * 失败返回，默认错误码400
     */
    public static <T> R<T> fail(String message) {
        return R.<T>builder()
                .code(400)
                .message(message)
                .build();
    }

    /**
     * 错误返回
     */
    public static <T> R<T> error(String message) {
        return R.<T>builder()
                .code(500)
                .message(message)
                .build();
    }

    /**
     * 未授权
     */
    public static <T> R<T> unauthorized(String message) {
        return R.<T>builder()
                .code(401)
                .message(message)
                .build();
    }

    /**
     * 禁止访问
     */
    public static <T> R<T> forbidden(String message) {
        return R.<T>builder()
                .code(403)
                .message(message)
                .build();
    }

    /**
     * 检查是否成功
     */
    public boolean isSuccess() {
        return this.code != null && this.code == 200;
    }
}
