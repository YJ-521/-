package com.example.secondhand.exception;

import com.example.secondhand.dto.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一处理所有Controller中抛出的异常，返回友好的错误信息
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntimeException(RuntimeException e) {
        // 业务异常，直接返回异常消息给前端
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        return Result.error("参数错误：" + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        // 未预期的异常，记录日志并返回通用错误信息
        System.err.println("系统异常：" + e.getMessage());
        e.printStackTrace();
        return Result.error("服务器内部错误，请稍后重试");
    }
}
