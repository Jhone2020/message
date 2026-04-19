package com.yang.shixione.common.exception;


/**
 * 自定义业务异常
 * 用于处理业务逻辑中的错误（比如消息发送失败、无权限等）
 */
public class MsgBusinessException extends RuntimeException {

    // 异常码（可选，和ReturnResult的code对应）
    private Integer code;

    // 构造方法1：只传错误消息
    public MsgBusinessException(String message) {
        super(message);
        this.code = 500; // 默认业务异常码500
    }

    // 构造方法2：传错误码+错误消息（比如参数错误传400）
    public MsgBusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    // getter/setter
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
