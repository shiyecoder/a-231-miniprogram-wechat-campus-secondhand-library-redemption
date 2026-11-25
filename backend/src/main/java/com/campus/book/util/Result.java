package com.campus.book.util;

import lombok.Data;

/**
 * 统一返回结果封装
 */
@Data
public class Result<T> {
    private Integer code;    // 状态码 200成功 500失败
    private String message;  // 提示信息
    private T data;          // 返回数据

    /** 成功返回（无数据） */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 成功返回（带数据） */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /** 成功返回（带消息和数据） */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /** 失败返回 */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /** 失败返回（自定义状态码） */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
