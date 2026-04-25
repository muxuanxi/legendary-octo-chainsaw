package com.lab.reservation.utils;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 
 * @author System
 */
public class ResponseResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private T data;
    private Integer code;

    public ResponseResult() {
    }

    public ResponseResult(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ResponseResult<T> success() {
        return new ResponseResult<>(true, "操作成功", null);
    }

    public static <T> ResponseResult<T> success(T data) {
        return new ResponseResult<>(true, "操作成功", data);
    }

    public static <T> ResponseResult<T> success(String message, T data) {
        return new ResponseResult<>(true, message, data);
    }

    public static <T> ResponseResult<T> error(String message) {
        return new ResponseResult<>(false, message, null);
    }

    public static <T> ResponseResult<T> error(Integer code, String message) {
        ResponseResult<T> result = new ResponseResult<>(false, message, null);
        result.setCode(code);
        return result;
    }

    public static <T> ResponseResult<T> error(String code, String message) {
        ResponseResult<T> result = new ResponseResult<>(false, message, null);
        if (code != null) {
            try {
                result.setCode(Integer.parseInt(code));
            } catch (NumberFormatException e) {
                // 如果不是数字，忽略
            }
        }
        return result;
    }

    public static <T> ResponseResult<T> error(String code, String message, T data) {
        ResponseResult<T> result = new ResponseResult<>(false, message, data);
        if (code != null) {
            try {
                result.setCode(Integer.parseInt(code));
            } catch (NumberFormatException e) {
                // 如果不是数字，忽略
            }
        }
        return result;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}

