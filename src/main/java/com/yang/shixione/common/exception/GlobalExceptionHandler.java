package com.yang.shixione.common.exception;


import com.yang.shixione.common.Result.ReturnResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 拦截所有Controller层的异常，统一返回ReturnResult格式
 */
@Slf4j
// 关键注解：拦截所有@RestController的异常
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理自定义业务异常（优先级最高）
    @ExceptionHandler(MsgBusinessException.class)
    public ReturnResult<?> handleBusinessException(MsgBusinessException e) {
        log.error("业务异常：{}", e.getMessage(), e);
        // 返回自定义的错误码和消息
        return ReturnResult.fail(e.getCode(), e.getMessage());
    }

    // 2. 处理系统异常（比如空指针、数据库报错等）
    @ExceptionHandler(Exception.class)
    public ReturnResult<?> handleSystemException(Exception e) {
        log.error("系统异常：", e); // 打印完整异常栈，方便调试
        // 系统异常统一返回500，不暴露具体错误（安全）
        return ReturnResult.fail("服务器内部错误，请稍后重试");
    }

    // 可选：处理参数校验异常（比如@RequestParam必填但没传）
    @ExceptionHandler(IllegalArgumentException.class)
    public ReturnResult<?> handleParamException(IllegalArgumentException e) {
        log.error("参数异常：{}", e.getMessage(), e);
        return ReturnResult.paramError(e.getMessage());
    }
}
