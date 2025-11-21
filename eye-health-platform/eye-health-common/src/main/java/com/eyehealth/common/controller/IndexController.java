package com.eyehealth.common.controller;

import com.eyehealth.common.vo.ResultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 根路径控制器
 * 处理根路径访问，返回API信息
 */
@RestController
@RequestMapping("/")
public class IndexController {
    
    /**
     * 根路径访问
     * 返回API服务信息
     */
    @GetMapping
    public ResultVO<Map<String, Object>> index() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "Eye Health Platform API");
        info.put("version", "1.0.0");
        info.put("description", "全球去中心化眼健康平台 API 服务");
        info.put("apiBase", "/api");
        info.put("endpoints", Map.of(
            "user", "/api/user/**",
            "goods", "/api/goods/**",
            "order", "/api/order/**",
            "health", "/api/health/**",
            "ai", "/api/ai/**"
        ));
        return ResultVO.success("Eye Health Platform API 服务运行正常", info);
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResultVO<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("message", "服务运行正常");
        return ResultVO.success(status);
    }
}




