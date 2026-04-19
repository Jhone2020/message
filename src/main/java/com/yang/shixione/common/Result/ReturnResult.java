package com.yang.shixione.common.Result;

import lombok.Data;

/**
 * 全局统一返回结果类
 * 所有接口返回数据都封装成这个格式，前端处理更统一
 */
@Data
public class ReturnResult<T> {
    /**
     * 响应状态码：200成功，500系统异常，400参数错误，401未登录，403无权限
     */
    private Integer code;

    /**
     * 响应消息：成功/失败的提示文本
     */
    private String msg;

    /**
     * 响应数据：泛型支持任意数据类型（列表、对象、数字等）
     */
    private T data;

    // ================ 静态快捷方法（不用手动new，直接调用） ================
    /**
     * 成功返回（带数据）
     */
    public static <T> ReturnResult<T> success(T data) {
        ReturnResult<T> result = new ReturnResult<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功返回（不带数据，比如删除、修改接口）
     */
    public static <T> ReturnResult<T> success() {
        return success(null);
    }

    /**
     * 失败返回（自定义错误消息）
     */
    public static <T> ReturnResult<T> fail(String msg) {
        ReturnResult<T> result = new ReturnResult<>();
        result.setCode(500);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    /**
     * 失败返回（自定义状态码+错误消息，比如参数错误用400）
     */
    public static <T> ReturnResult<T> fail(Integer code, String msg) {
        ReturnResult<T> result = new ReturnResult<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    // 可选：常用业务错误快捷方法（面试加分）
    /**
     * 参数错误返回（固定400码）
     */
    public static <T> ReturnResult<T> paramError(String msg) {
        return fail(400, msg);
    }

    /**
     * 未登录返回（固定401码）
     */
    public static <T> ReturnResult<T> unAuth() {
        return fail(401, "请先登录");
    }
}
