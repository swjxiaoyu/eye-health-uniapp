package com.eyehealth.admin.interceptor;

import com.eyehealth.admin.entity.AdminUser;
import com.eyehealth.admin.mapper.AdminUserMapper;
import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * 后台管理专用拦截器
 * 只拦截 /api/admin/** 路径，验证管理员身份
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AdminUserMapper adminUserMapper;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        
        // 排除登录、注册和钱包登录接口
        if (path.equals("/api/admin/auth/login") || path.startsWith("/api/admin/auth/login") ||
            path.equals("/api/admin/auth/register") || path.startsWith("/api/admin/auth/register") ||
            path.equals("/api/admin/auth/wallet-login") || path.startsWith("/api/admin/auth/wallet-login")) {
            return true;
        }
        
        // 只拦截 /api/admin/** 路径
        if (!path.startsWith("/api/admin/")) {
            return true;
        }
        
        // 获取Authorization头
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendErrorResponse(response, 401, "未登录或token无效");
            return false;
        }
        
        String token = authHeader.substring(7);
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            sendErrorResponse(response, 401, "token已过期或无效");
            return false;
        }
        
        // 从token中获取用户ID
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        if (userId == null) {
            sendErrorResponse(response, 401, "无法从token中获取用户信息");
            return false;
        }
        
        // 验证是否是管理员用户
        AdminUser admin = adminUserMapper.selectById(userId);
        
        if (admin == null) {
            sendErrorResponse(response, 403, "非管理员用户，无权访问");
            return false;
        }
        
        // 检查管理员状态
        if (admin.getStatus() == null || admin.getStatus() == 0) {
            sendErrorResponse(response, 403, "管理员账户已被禁用");
            return false;
        }
        
        // 设置到ThreadLocal（用于Controller中获取当前用户）
        UserContext.setUser(userId, admin.getUsername());
        
        // 设置到请求属性中（保持向后兼容）
        request.setAttribute("userId", userId);
        request.setAttribute("adminUser", admin);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清理ThreadLocal，避免内存泄漏
        UserContext.clear();
    }
    
    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", status);
        result.put("message", message);
        result.put("data", null);
        result.put("timestamp", System.currentTimeMillis());
        
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(result));
    }
}

