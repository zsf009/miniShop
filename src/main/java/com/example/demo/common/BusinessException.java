package com.example.demo.common;

/**
 * 业务异常。
 * 在 Service 层抛出，由全局异常处理器统一捕获并返回给前端。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
