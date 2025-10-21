package com.library.exception;

/**
 * 错误请求异常
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
