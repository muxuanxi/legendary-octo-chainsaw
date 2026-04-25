package com.lab.reservation.controller;

import com.lab.reservation.utils.ResponseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 基础控制器类
 * 
 * @author System
 */
public abstract class BaseController {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 返回成功响应
     */
    protected <T> ResponseResult<T> success() {
        return ResponseResult.success();
    }

    /**
     * 返回成功响应（带数据）
     */
    protected <T> ResponseResult<T> success(T data) {
        return ResponseResult.success(data);
    }

    /**
     * 返回成功响应（带消息和数据）
     */
    protected <T> ResponseResult<T> success(String message, T data) {
        return ResponseResult.success(message, data);
    }

    /**
     * 返回失败响应
     */
    protected <T> ResponseResult<T> error(String message) {
        return ResponseResult.error(message);
    }

    /**
     * 返回失败响应（带错误码）
     */
    protected <T> ResponseResult<T> error(Integer code, String message) {
        return ResponseResult.error(code, message);
    }
}

