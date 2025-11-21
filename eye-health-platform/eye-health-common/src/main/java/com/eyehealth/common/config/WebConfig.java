package com.eyehealth.common.config;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 配置CORS和JWT拦截器
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 配置CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .exposedHeaders("Cache-Control", "Content-Language", "Content-Length", "Last-Event-ID", "X-Accel-Buffering")
                .allowCredentials(false)
                .maxAge(3600);
    }
    
    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new JwtInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/",  // 根路径
                        "/health",  // 健康检查
                        "/user/login",
                        "/user/register",
                        "/auth/**",
                        "/banner/list",
                        "/goods/**",
                        "/health/**",
                        "/upload/**",
                        "/ai/chat-stream",
                        "/actuator/**"
                );
    }
    
    /**
     * JWT拦截器
     */
    private class JwtInterceptor implements HandlerInterceptor {
        
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
            // OPTIONS请求直接放行
            if ("OPTIONS".equals(request.getMethod())) {
                return true;
            }
            
            // 获取Token
            String token = getTokenFromRequest(request);
            
            if (!StringUtils.hasText(token)) {
                // 没有Token，可能是公开接口，放行
                return true;
            }
            
            // 验证Token
            if (!jwtUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
            
            // 从Token中获取用户ID并设置到上下文
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                UserContext.setUserId(userId);
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
            
            return true;
        }
        
        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
            // 请求完成后清除上下文
            UserContext.clear();
        }
        
        /**
         * 从请求中获取Token
         */
        private String getTokenFromRequest(HttpServletRequest request) {
            String bearerToken = request.getHeader("Authorization");
            if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
            return null;
        }
    }
}



