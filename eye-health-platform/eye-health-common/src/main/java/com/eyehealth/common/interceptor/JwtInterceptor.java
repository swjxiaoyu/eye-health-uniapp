package com.eyehealth.common.interceptor;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT拦截器
 * 自动解析token并设置用户信息到ThreadLocal
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取Authorization头
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // 移除"Bearer "前缀
            
            // 验证token
            if (jwtUtil.validateToken(token)) {
                // 从token中获取用户信息
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                
                if (userId != null) {
                    // 将用户信息设置到ThreadLocal中
                    UserContext.setUser(userId, username);
                    
                    // 同时设置到请求属性中（保持向后兼容）
                    request.setAttribute("userId", userId);
                    
                    // 设置到响应头中
                    response.setHeader("X-User-Id", userId.toString());
                }
            }
        }
        
        return true; // 继续执行
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清理ThreadLocal，避免内存泄漏
        UserContext.clear();
    }
}
