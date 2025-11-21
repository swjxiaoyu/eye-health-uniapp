package com.eyehealth.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {
    
    @Value("${app.api.key:demo-api-key}")
    private String apiKey;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 跳过健康检查端点
        if (request.getRequestURI().startsWith("/actuator") || 
            request.getRequestURI().startsWith("/swagger") ||
            request.getRequestURI().startsWith("/v3/api-docs")) {
            return true;
        }
        
        String providedKey = request.getHeader("X-API-Key");
        if (providedKey == null || !providedKey.equals(apiKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            try {
                response.getWriter().write("{\"error\": \"Invalid API Key\"}");
            } catch (Exception e) {
                // ignore
            }
            return false;
        }
        
        return true;
    }
}


