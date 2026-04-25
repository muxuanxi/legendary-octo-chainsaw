package com.lab.reservation.controller;

import com.lab.reservation.utils.ResponseResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 * 
 * @author System
 */
@RestController
public class HealthController extends BaseController {

    /**
     * 根路径欢迎页面
     */
    @GetMapping("/")
    public ResponseResult<Map<String, Object>> index() {
        Map<String, Object> data = new HashMap<>();
        data.put("name", "Laboratory Reservation System");
        data.put("version", "1.0.0");
        data.put("status", "UP");
        data.put("timestamp", System.currentTimeMillis());
        data.put("docs", "/swagger-ui.html");
        return success("欢迎使用实验室预约管理系统", data);
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/api/health")
    public ResponseResult<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", System.currentTimeMillis());
        return success("系统运行正常", data);
    }
}

